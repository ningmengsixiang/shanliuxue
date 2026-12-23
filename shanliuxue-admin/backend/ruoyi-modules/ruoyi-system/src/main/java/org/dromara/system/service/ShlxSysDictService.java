package org.dromara.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.constant.CacheNames;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.log.context.AuditLogContext;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.system.domain.SysDictData;
import org.dromara.system.domain.SysDictType;
import org.dromara.system.domain.bo.ShlxDictItemCreateBo;
import org.dromara.system.domain.bo.ShlxDictItemUpdateBo;
import org.dromara.system.domain.bo.ShlxDictTypeCreateBo;
import org.dromara.system.domain.bo.ShlxDictTypeUpdateBo;
import org.dromara.system.domain.vo.ShlxDictItemVo;
import org.dromara.system.domain.vo.ShlxDictTypeVo;
import org.dromara.system.mapper.SysDictDataMapper;
import org.dromara.system.mapper.SysDictTypeMapper;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 闪留学数据字典服务（REQ-ADM-076 / SC-087）。
 *
 * <p>复用模板 sys_dict_type / sys_dict_data 表及其 Mapper；不修改 /system/dict 模板接口。
 * 对外字段见 API-001-FIELDS-002 §2.18 / §2.19 / §5.1-5.7。</p>
 *
 * <p>兼容口径：DDL 新增 status 列对存量行是 NULL，读取时按 enabled 处理，新建时显式写入；
 * 存量 update_time 为 NULL 时 updatedAt 回退 createTime（见 I1-03 报告）。</p>
 */
@Service
@RequiredArgsConstructor
public class ShlxSysDictService {

    public static final String STATUS_ENABLED = "enabled";
    public static final String STATUS_DISABLED = "disabled";

    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;

    private final SysDictTypeMapper dictTypeMapper;
    private final SysDictDataMapper dictDataMapper;
    private final ObjectMapper objectMapper;
    private final CacheManager cacheManager;

    // ------------------------------------------------------------------ 字典类型

    /**
     * GET /shlx/sys/dicts：keyword 对 code/name 模糊；status 过滤（enabled 同时含存量 NULL）。
     * 分页参数按 API-001 的 page/pageSize/sortBy/sortOrder（不是模板 PageQuery 的 pageNum/orderByColumn/isAsc）。
     */
    public TableDataInfo<ShlxDictTypeVo> listDicts(String keyword, String status, Integer page, Integer pageSize,
                                                    String sortBy, String sortOrder) {
        int pageNum = page == null ? 1 : page;
        if (pageNum < 1) {
            throw new ServiceException("page 必须 >= 1", 40001);
        }
        int size = pageSize == null ? DEFAULT_PAGE_SIZE : pageSize;
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new ServiceException("pageSize 必须在 1-100 之间", 40001);
        }

        LambdaQueryWrapper<SysDictType> lqw = Wrappers.lambdaQuery();
        if (StringUtils.isNotBlank(keyword)) {
            lqw.and(w -> w.like(SysDictType::getDictType, keyword)
                .or().like(SysDictType::getDictName, keyword));
        }
        applyStatusFilter(lqw, status);
        applySort(lqw, sortBy, sortOrder);

        Page<SysDictType> pageResult = dictTypeMapper.selectPage(new Page<>(pageNum, size), lqw);
        Map<String, Integer> counts = countItems(pageResult.getRecords());
        List<ShlxDictTypeVo> rows = pageResult.getRecords().stream()
            .map(t -> toTypeVo(t, counts.getOrDefault(t.getDictType(), 0)))
            .toList();
        return new TableDataInfo<>(rows, pageResult.getTotal());
    }

    /** GET /shlx/sys/dicts/{id}：DictTypeItem 全部字段 + items（全部字典项，sort 升序）。 */
    public ShlxDictTypeVo getDict(Long id) {
        SysDictType type = requireDict(id);
        List<SysDictData> items = dictDataMapper.selectList(Wrappers.<SysDictData>lambdaQuery()
            .eq(SysDictData::getDictType, type.getDictType())
            .orderByAsc(SysDictData::getDictSort)
            .orderByAsc(SysDictData::getDictCode));
        ShlxDictTypeVo vo = toTypeVo(type, items.size());
        vo.setItems(items.stream().map(d -> toItemVo(d, type)).toList());
        return vo;
    }

    /** POST /shlx/sys/dicts：code 租户内唯一，status 默认 enabled。 */
    @Transactional(rollbackFor = Exception.class)
    public ShlxDictTypeVo createDict(ShlxDictTypeCreateBo bo) {
        if (bo == null) {
            throw new ServiceException("请求体不能为空", 40001);
        }
        String code = requireText(bo.getCode(), "code", 50);
        String name = requireText(bo.getName(), "name", 100);
        checkStatus(bo.getStatus());
        checkLength(bo.getRemark(), "remark", 255);
        if (dictTypeMapper.exists(Wrappers.<SysDictType>lambdaQuery().eq(SysDictType::getDictType, code))) {
            throw new ServiceException("字典 code 已存在：" + code, 40002);
        }
        SysDictType entity = new SysDictType();
        entity.setDictType(code);
        entity.setDictName(name);
        entity.setStatus(StringUtils.isBlank(bo.getStatus()) ? STATUS_ENABLED : bo.getStatus());
        entity.setRemark(bo.getRemark());
        try {
            dictTypeMapper.insert(entity);
        } catch (DuplicateKeyException e) {
            throw new ServiceException("字典 code 已存在：" + code, 40002);
        }
        evictTypeCache(code);
        AuditLogContext.record("sys_dict_type", entity.getDictId(), null, dictTypeSnapshot(entity));
        return toTypeVo(entity, 0);
    }

    /** PUT /shlx/sys/dicts/{id}：code 不可改；可选字段为 null 时保留原值。 */
    @Transactional(rollbackFor = Exception.class)
    public ShlxDictTypeVo updateDict(Long id, ShlxDictTypeUpdateBo bo) {
        if (bo == null) {
            throw new ServiceException("请求体不能为空", 40001);
        }
        SysDictType existing = requireDict(id);
        Map<String, Object> beforeSnapshot = dictTypeSnapshot(existing);
        String name = requireText(bo.getName(), "name", 100);
        checkStatus(bo.getStatus());
        checkLength(bo.getRemark(), "remark", 255);
        if (bo.getCode() != null && !bo.getCode().equals(existing.getDictType())) {
            throw new ServiceException("字典 code 创建后不可修改", 40002);
        }
        SysDictType patch = new SysDictType();
        patch.setDictId(id);
        patch.setDictName(name);
        if (bo.getStatus() != null) {
            patch.setStatus(bo.getStatus());
        }
        if (bo.getRemark() != null) {
            patch.setRemark(bo.getRemark());
        }
        dictTypeMapper.updateById(patch);
        SysDictType after = requireDict(id);
        evictTypeCache(after.getDictType());
        AuditLogContext.record("sys_dict_type", id, beforeSnapshot, dictTypeSnapshot(after));
        return toTypeVo(after, countItemsForType(after.getDictType()));
    }

    // ------------------------------------------------------------------ 字典项

    /** GET /shlx/sys/dict-items/{id}：停用项仍可按 id 读取。 */
    public ShlxDictItemVo getItem(Long id) {
        if (id == null) {
            throw new ServiceException("dictItemId 不能为空", 40001);
        }
        SysDictData data = dictDataMapper.selectById(id);
        if (data == null) {
            throw new ServiceException("字典项不存在：" + id, 40401);
        }
        SysDictType type = findTypeByCode(data.getDictType());
        if (type == null) {
            throw new ServiceException("字典项所属字典类型不存在：" + data.getDictType(), 40401);
        }
        return toItemVo(data, type);
    }

    /** POST /shlx/sys/dict-items：同 dict（dict_type）内 itemKey（dict_value）唯一。 */
    @Transactional(rollbackFor = Exception.class)
    public ShlxDictItemVo createItem(ShlxDictItemCreateBo bo) {
        if (bo == null) {
            throw new ServiceException("请求体不能为空", 40001);
        }
        Long dictId = parseId(bo.getDictId(), "dictId");
        SysDictType type = requireDict(dictId);
        String itemKey = requireText(bo.getItemKey(), "itemKey", 50);
        String itemValue = requireText(bo.getItemValue(), "itemValue", 100);
        checkStatus(bo.getStatus());
        if (dictDataMapper.exists(Wrappers.<SysDictData>lambdaQuery()
            .eq(SysDictData::getDictType, type.getDictType())
            .eq(SysDictData::getDictValue, itemKey))) {
            throw new ServiceException("同字典内 itemKey 已存在：" + itemKey, 40002);
        }
        SysDictData data = new SysDictData();
        data.setDictType(type.getDictType());
        data.setDictValue(itemKey);
        data.setDictLabel(itemValue);
        data.setDictSort(bo.getSort() == null ? 0 : bo.getSort());
        data.setStatus(StringUtils.isBlank(bo.getStatus()) ? STATUS_ENABLED : bo.getStatus());
        data.setExtJson(writeExtJson(bo.getExtJson()));
        try {
            dictDataMapper.insert(data);
        } catch (DuplicateKeyException e) {
            throw new ServiceException("同字典内 itemKey 已存在：" + itemKey, 40002);
        }
        evictDictCache(type.getDictType());
        AuditLogContext.record("sys_dict_data", data.getDictCode(), null, dictItemSnapshot(data));
        return toItemVo(data, type);
    }

    /** PUT /shlx/sys/dict-items/{id}：dictId 不可改；可选字段为 null 时保留原值。 */
    @Transactional(rollbackFor = Exception.class)
    public ShlxDictItemVo updateItem(Long id, ShlxDictItemUpdateBo bo) {
        if (bo == null) {
            throw new ServiceException("请求体不能为空", 40001);
        }
        SysDictData existing = dictDataMapper.selectById(id);
        if (existing == null) {
            throw new ServiceException("字典项不存在：" + id, 40401);
        }
        SysDictType type = findTypeByCode(existing.getDictType());
        if (type == null) {
            throw new ServiceException("字典项所属字典类型不存在：" + existing.getDictType(), 40401);
        }
        Map<String, Object> beforeSnapshot = dictItemSnapshot(existing);
        if (bo.getDictId() != null) {
            Long claimed = parseId(bo.getDictId(), "dictId");
            if (!Objects.equals(claimed, type.getDictId())) {
                throw new ServiceException("dictId 不允许修改", 40002);
            }
        }
        String itemKey = requireText(bo.getItemKey(), "itemKey", 50);
        String itemValue = requireText(bo.getItemValue(), "itemValue", 100);
        checkStatus(bo.getStatus());
        if (!itemKey.equals(existing.getDictValue()) && dictDataMapper.exists(Wrappers.<SysDictData>lambdaQuery()
            .eq(SysDictData::getDictType, existing.getDictType())
            .eq(SysDictData::getDictValue, itemKey)
            .ne(SysDictData::getDictCode, id))) {
            throw new ServiceException("同字典内 itemKey 已存在：" + itemKey, 40002);
        }
        SysDictData patch = new SysDictData();
        patch.setDictCode(id);
        patch.setDictValue(itemKey);
        patch.setDictLabel(itemValue);
        if (bo.getSort() != null) {
            patch.setDictSort(bo.getSort());
        }
        if (bo.getStatus() != null) {
            patch.setStatus(bo.getStatus());
        }
        if (bo.getExtJson() != null) {
            patch.setExtJson(writeExtJson(bo.getExtJson()));
        }
        try {
            dictDataMapper.updateById(patch);
        } catch (DuplicateKeyException e) {
            throw new ServiceException("同字典内 itemKey 已存在：" + itemKey, 40002);
        }
        SysDictData after = dictDataMapper.selectById(id);
        evictDictCache(existing.getDictType());
        AuditLogContext.record("sys_dict_data", id, beforeSnapshot, dictItemSnapshot(after));
        return toItemVo(after, type);
    }

    // ------------------------------------------------------------------ 查询辅助

    private void applyStatusFilter(LambdaQueryWrapper<SysDictType> lqw, String status) {
        if (StringUtils.isBlank(status)) {
            return;
        }
        if (STATUS_ENABLED.equals(status)) {
            // 存量记录新增列是 NULL，视作 enabled。
            lqw.and(w -> w.eq(SysDictType::getStatus, STATUS_ENABLED).or().isNull(SysDictType::getStatus));
        } else if (STATUS_DISABLED.equals(status)) {
            lqw.eq(SysDictType::getStatus, STATUS_DISABLED);
        } else {
            throw new ServiceException("status 只能为 enabled 或 disabled", 40001);
        }
    }

    private void applySort(LambdaQueryWrapper<SysDictType> lqw, String sortBy, String sortOrder) {
        if (StringUtils.isNotBlank(sortOrder)
            && !"asc".equalsIgnoreCase(sortOrder) && !"desc".equalsIgnoreCase(sortOrder)) {
            throw new ServiceException("sortOrder 只能为 asc 或 desc", 40001);
        }
        String field = StringUtils.isBlank(sortBy) ? "createdAt" : sortBy.trim();
        boolean asc = "asc".equalsIgnoreCase(sortOrder);
        switch (field) {
            case "createdAt", "created_at" -> lqw.orderBy(true, asc, SysDictType::getCreateTime);
            case "updatedAt", "updated_at" -> lqw.orderBy(true, asc, SysDictType::getUpdateTime);
            case "code", "dictType", "dict_type" -> lqw.orderBy(true, asc, SysDictType::getDictType);
            case "name", "dictName", "dict_name" -> lqw.orderBy(true, asc, SysDictType::getDictName);
            case "dictId", "dict_id" -> lqw.orderBy(true, asc, SysDictType::getDictId);
            default -> throw new ServiceException("不支持的 sortBy：" + sortBy, 40001);
        }
        lqw.orderByDesc(SysDictType::getDictId);
    }

    private Map<String, Integer> countItems(List<SysDictType> types) {
        if (types.isEmpty()) {
            return Map.of();
        }
        List<String> codes = types.stream().map(SysDictType::getDictType)
            .filter(StringUtils::isNotBlank).distinct().toList();
        if (codes.isEmpty()) {
            return Map.of();
        }
        List<SysDictData> items = dictDataMapper.selectList(Wrappers.<SysDictData>lambdaQuery()
            .select(SysDictData::getDictType)
            .in(SysDictData::getDictType, codes));
        Map<String, Integer> counts = new HashMap<>();
        for (SysDictData item : items) {
            counts.merge(item.getDictType(), 1, Integer::sum);
        }
        return counts;
    }

    private int countItemsForType(String dictType) {
        return Math.toIntExact(dictDataMapper.selectCount(
            Wrappers.<SysDictData>lambdaQuery().eq(SysDictData::getDictType, dictType)));
    }

    private SysDictType requireDict(Long id) {
        if (id == null) {
            throw new ServiceException("dictId 不能为空", 40001);
        }
        SysDictType type = dictTypeMapper.selectById(id);
        if (type == null) {
            throw new ServiceException("字典类型不存在：" + id, 40401);
        }
        return type;
    }

    private SysDictType findTypeByCode(String dictType) {
        if (StringUtils.isBlank(dictType)) {
            return null;
        }
        return dictTypeMapper.selectOne(Wrappers.<SysDictType>lambdaQuery()
            .eq(SysDictType::getDictType, dictType));
    }

    // ------------------------------------------------------------------ DTO 映射

    private ShlxDictTypeVo toTypeVo(SysDictType type, Integer itemCount) {
        ShlxDictTypeVo vo = new ShlxDictTypeVo();
        vo.setDictId(String.valueOf(type.getDictId()));
        vo.setCode(type.getDictType());
        vo.setName(type.getDictName());
        vo.setStatus(effectiveStatus(type.getStatus()));
        vo.setRemark(type.getRemark());
        vo.setItemCount(itemCount);
        vo.setCreatedAt(isoTimestamp(type.getCreateTime()));
        vo.setUpdatedAt(isoTimestamp(type.getUpdateTime() != null ? type.getUpdateTime() : type.getCreateTime()));
        return vo;
    }

    private ShlxDictItemVo toItemVo(SysDictData data, SysDictType type) {
        ShlxDictItemVo vo = new ShlxDictItemVo();
        vo.setDictItemId(String.valueOf(data.getDictCode()));
        vo.setDictId(String.valueOf(type.getDictId()));
        vo.setDictCode(type.getDictType());
        vo.setDictName(type.getDictName());
        vo.setItemKey(data.getDictValue());
        vo.setItemValue(data.getDictLabel());
        vo.setSort(data.getDictSort() == null ? 0 : data.getDictSort());
        vo.setStatus(effectiveStatus(data.getStatus()));
        vo.setExtJson(readExtJson(data.getExtJson()));
        vo.setCreatedAt(isoTimestamp(data.getCreateTime()));
        vo.setUpdatedAt(isoTimestamp(data.getUpdateTime() != null ? data.getUpdateTime() : data.getCreateTime()));
        return vo;
    }

    private String effectiveStatus(String status) {
        return StringUtils.isBlank(status) ? STATUS_ENABLED : status;
    }

    private String isoTimestamp(Date date) {
        if (date == null) {
            return null;
        }
        return date.toInstant().atZone(ZoneId.systemDefault()).toOffsetDateTime()
            .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
    }

    private String writeExtJson(Map<String, Object> extJson) {
        if (extJson == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(extJson);
        } catch (JsonProcessingException e) {
            throw new ServiceException("extJson 不是合法 JSON 对象", 40001);
        }
    }

    /** I1-05：字典类型审计快照。 */
    private Map<String, Object> dictTypeSnapshot(SysDictType d) {
        Map<String, Object> snapshot = new LinkedHashMap<>();
        if (d == null) {
            return snapshot;
        }
        snapshot.put("dictId", d.getDictId());
        snapshot.put("dictType", d.getDictType());
        snapshot.put("dictName", d.getDictName());
        snapshot.put("status", d.getStatus());
        snapshot.put("remark", d.getRemark());
        return snapshot;
    }

    /** I1-05：字典项审计快照（extJson 解析为对象，敏感键由 AuditLogContext 递归脱敏）。 */
    private Map<String, Object> dictItemSnapshot(SysDictData d) {
        Map<String, Object> snapshot = new LinkedHashMap<>();
        if (d == null) {
            return snapshot;
        }
        snapshot.put("dictCode", d.getDictCode());
        snapshot.put("dictType", d.getDictType());
        snapshot.put("dictValue", d.getDictValue());
        snapshot.put("dictLabel", d.getDictLabel());
        snapshot.put("dictSort", d.getDictSort());
        snapshot.put("status", d.getStatus());
        snapshot.put("extJson", readExtJson(d.getExtJson()));
        return snapshot;
    }

    private Object readExtJson(String raw) {
        if (StringUtils.isBlank(raw)) {
            return null;
        }
        try {
            return objectMapper.readValue(raw, Object.class);
        } catch (JsonProcessingException e) {
            throw new ServiceException("ext_json 不是合法 JSON", 50001);
        }
    }

    // ------------------------------------------------------------------ 校验与缓存

    private String requireText(String value, String field, int maxLength) {
        if (StringUtils.isBlank(value)) {
            throw new ServiceException(field + " 不能为空", 40001);
        }
        checkLength(value, field, maxLength);
        return value;
    }

    private void checkLength(String value, String field, int maxLength) {
        if (value != null && value.length() > maxLength) {
            throw new ServiceException(field + " 不能超过 " + maxLength + " 个字符", 40001);
        }
    }

    private void checkStatus(String status) {
        if (status != null && !STATUS_ENABLED.equals(status) && !STATUS_DISABLED.equals(status)) {
            throw new ServiceException("status 只能为 enabled 或 disabled", 40001);
        }
    }

    private Long parseId(String raw, String field) {
        if (StringUtils.isBlank(raw)) {
            throw new ServiceException(field + " 不能为空", 40001);
        }
        String value = raw.trim();
        if (!value.matches("\\d{1,19}")) {
            throw new ServiceException(field + " 必须为数字字符串", 40001);
        }
        try {
            return Long.valueOf(value);
        } catch (NumberFormatException e) {
            throw new ServiceException(field + " 必须为数字字符串", 40001);
        }
    }

    private void evictTypeCache(String dictType) {
        evict(CacheNames.SYS_DICT, dictType);
        evict(CacheNames.SYS_DICT_TYPE, dictType);
    }

    private void evictDictCache(String dictType) {
        evict(CacheNames.SYS_DICT, dictType);
    }

    private void evict(String cacheName, String key) {
        Cache cache = cacheManager.getCache(cacheName);
        if (cache != null) {
            cache.evict(key);
        }
    }
}
