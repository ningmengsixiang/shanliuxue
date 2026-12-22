package org.dromara.test;

import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.tenant.helper.TenantHelper;
import org.dromara.system.domain.bo.ShlxDictItemCreateBo;
import org.dromara.system.domain.bo.ShlxDictItemUpdateBo;
import org.dromara.system.domain.bo.ShlxDictTypeCreateBo;
import org.dromara.system.domain.bo.ShlxDictTypeUpdateBo;
import org.dromara.system.domain.bo.SysDictDataBo;
import org.dromara.system.domain.bo.SysDictTypeBo;
import org.dromara.system.domain.vo.ShlxDictItemVo;
import org.dromara.system.domain.vo.ShlxDictTypeVo;
import org.dromara.system.domain.vo.SysDictDataVo;
import org.dromara.system.domain.vo.SysDictTypeVo;
import org.dromara.system.service.ISysDictDataService;
import org.dromara.system.service.ISysDictTypeService;
import org.dromara.system.service.ShlxSysDictService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * I1-03 / REQ-ADM-076 / SC-087 数据字典真实 DB 集成测试。
 * 覆盖：list keyword/status（null 忽略）、code 唯一/校验、code 不可改、
 * 同 dict itemKey 唯一、停用后按 id/详情仍可读、items 按 sort 排序。
 */
@Tag("dev")
@SpringBootTest
class ShlxSysDictIntegrationTest {

    @Autowired
    private ShlxSysDictService dictService;

    @Autowired
    private ISysDictTypeService templateDictTypeService;

    @Autowired
    private ISysDictDataService templateDictDataService;

    @Autowired
    private JdbcTemplate jdbc;

    @AfterEach
    void clearTenant() {
        TenantHelper.clearDynamic();
    }

    @Test
    void templateDictServicesStillReadAfterColumnExtend() {
        TenantHelper.setDynamic("000000");
        List<SysDictTypeVo> types = templateDictTypeService.selectDictTypeList(new SysDictTypeBo());
        assertTrue(types.size() >= 10);
        assertTrue(types.stream().anyMatch(v -> "sys_user_sex".equals(v.getDictType())));
        List<SysDictDataVo> data = templateDictDataService.selectDictDataList(new SysDictDataBo());
        assertTrue(data.size() >= 34);
        assertTrue(data.stream().anyMatch(v -> "sys_user_sex".equals(v.getDictType())
            && "0".equals(v.getDictValue()) && "男".equals(v.getDictLabel())));
        assertTrue(templateDictTypeService.selectDictDataByType("sys_user_sex").size() >= 3);
    }

    private static String newCode(String tag) {
        return "i1_03_" + tag + "_" + (System.nanoTime() % 1_000_000_000L);
    }

    private static ShlxDictTypeCreateBo typeCreate(String code, String name, String status) {
        return typeCreate(code, name, status, null);
    }

    private static ShlxDictTypeCreateBo typeCreate(String code, String name, String status, String remark) {
        ShlxDictTypeCreateBo bo = new ShlxDictTypeCreateBo();
        bo.setCode(code);
        bo.setName(name);
        bo.setStatus(status);
        bo.setRemark(remark);
        return bo;
    }

    private static ShlxDictItemCreateBo itemCreate(String dictId, String itemKey, String itemValue,
                                                    Integer sort, String status, Map<String, Object> extJson) {
        ShlxDictItemCreateBo bo = new ShlxDictItemCreateBo();
        bo.setDictId(dictId);
        bo.setItemKey(itemKey);
        bo.setItemValue(itemValue);
        bo.setSort(sort);
        bo.setStatus(status);
        bo.setExtJson(extJson);
        return bo;
    }

    private static ShlxDictItemUpdateBo itemUpdate(String itemKey, String itemValue, Integer sort, String status) {
        ShlxDictItemUpdateBo bo = new ShlxDictItemUpdateBo();
        bo.setItemKey(itemKey);
        bo.setItemValue(itemValue);
        bo.setSort(sort);
        bo.setStatus(status);
        return bo;
    }

    private void cleanup(String... codes) {
        for (String code : codes) {
            try {
                jdbc.update("delete from sys_dict_data where dict_type = ?", code);
                jdbc.update("delete from sys_dict_type where dict_type = ?", code);
            } catch (Exception ignored) {
            }
        }
    }

    @Test
    void listFindsByKeywordAndStatusAndIgnoresNullFilters() {
        TenantHelper.setDynamic("000000");
        String code = newCode("list");
        String name = "I1-03 筛选字典 " + code;
        try {
            ShlxDictTypeVo created = dictService.createDict(typeCreate(code, name, null));
            assertEquals("enabled", created.getStatus());
            assertTrue(created.getDictId().matches("[0-9]+"), "dictId 必须为数字字符串");
            assertNotNull(created.getCreatedAt());
            assertNotNull(created.getUpdatedAt());
            OffsetDateTime.parse(created.getCreatedAt());
            OffsetDateTime.parse(created.getUpdatedAt());

            TableDataInfo<ShlxDictTypeVo> byKeyword = dictService.listDicts(code, null, 1, 20, null, null);
            assertEquals(1, byKeyword.getTotal());
            assertEquals(code, byKeyword.getRows().get(0).getCode());
            assertEquals(0, byKeyword.getRows().get(0).getItemCount());

            assertTrue(dictService.listDicts("I1-03 筛选字典", null, 1, 20, null, null).getRows()
                .stream().anyMatch(v -> code.equals(v.getCode())));
            assertThrows(ServiceException.class, () -> dictService.listDicts(code, "bogus", 1, 20, null, null));
            assertThrows(ServiceException.class, () -> dictService.listDicts(code, null, 1, 20, "bogus", null));

            // keyword/status 为 null 时忽略过滤；存量 status=NULL 行按 enabled 读取。
            TableDataInfo<ShlxDictTypeVo> all = dictService.listDicts(null, null, 1, 100, null, null);
            assertTrue(all.getTotal() >= 11);
            assertTrue(all.getRows().stream()
                .anyMatch(v -> "sys_user_sex".equals(v.getCode()) && "enabled".equals(v.getStatus())));

            // 已停用：status 过滤排除，但按 id / 详情仍可读。
            ShlxDictTypeUpdateBo ub = new ShlxDictTypeUpdateBo();
            ub.setName(name);
            ub.setStatus("disabled");
            ShlxDictTypeVo disabled = dictService.updateDict(Long.valueOf(created.getDictId()), ub);
            assertEquals("disabled", disabled.getStatus());
            assertEquals(0, dictService.listDicts(code, "enabled", 1, 20, null, null).getTotal());
            TableDataInfo<ShlxDictTypeVo> onlyDisabled = dictService.listDicts(code, "disabled", 1, 20, null, null);
            assertEquals(1, onlyDisabled.getTotal());
            assertEquals("disabled", onlyDisabled.getRows().get(0).getStatus());

            ShlxDictTypeVo detail = dictService.getDict(Long.valueOf(created.getDictId()));
            assertEquals("disabled", detail.getStatus());
            assertEquals(code, detail.getCode());
            assertNotNull(detail.getItems());
            assertEquals(0, detail.getItems().size());
        } finally {
            cleanup(code);
        }
    }

    @Test
    void createEnforcesCodeUniquenessAndValidationAndUpdateRejectsCodeChange() {
        TenantHelper.setDynamic("000000");
        String code = newCode("uniq");
        try {
            assertThrows(ServiceException.class, () -> dictService.createDict(typeCreate("", "x", null)));
            assertThrows(ServiceException.class, () -> dictService.createDict(typeCreate(code, "x", "bogus")));
            assertThrows(ServiceException.class,
                () -> dictService.createDict(typeCreate("a".repeat(51), "x", null)));
            assertThrows(ServiceException.class,
                () -> dictService.createDict(typeCreate(code, "x", null, "r".repeat(256))));

            ShlxDictTypeVo created = dictService.createDict(typeCreate(code, "原名称", "enabled", "原备注"));
            ServiceException duplicate = assertThrows(ServiceException.class,
                () -> dictService.createDict(typeCreate(code, "重复", null)));
            assertTrue(duplicate.getMessage().contains("已存在"), duplicate.getMessage());
            assertEquals(1, jdbc.queryForObject(
                "select count(*) from sys_dict_type where tenant_id='000000' and dict_type=?", Integer.class, code));

            Long id = Long.valueOf(created.getDictId());
            ShlxDictTypeUpdateBo changeCode = new ShlxDictTypeUpdateBo();
            changeCode.setName("改名");
            changeCode.setCode(code + "_other");
            assertThrows(ServiceException.class, () -> dictService.updateDict(id, changeCode));
            assertEquals(code, jdbc.queryForObject(
                "select dict_type from sys_dict_type where dict_id=?", String.class, id));
            assertEquals("原名称", jdbc.queryForObject(
                "select dict_name from sys_dict_type where dict_id=?", String.class, id));

            changeCode.setCode(code);
            ShlxDictTypeVo updated = dictService.updateDict(id, changeCode);
            assertEquals("改名", updated.getName());
            assertEquals(code, updated.getCode());
            OffsetDateTime.parse(updated.getCreatedAt());
            OffsetDateTime.parse(updated.getUpdatedAt());
            assertTrue(updated.getUpdatedAt().contains("T"), "updatedAt 应为 ISO 8601");
        } finally {
            cleanup(code);
        }
    }

    @Test
    void itemKeyIsUniquePerDictAndDetailItemsAreSortedBySort() {
        TenantHelper.setDynamic("000000");
        String code1 = newCode("sorta");
        String code2 = newCode("sortb");
        try {
            ShlxDictTypeVo dict1 = dictService.createDict(typeCreate(code1, "排序字典A", null));
            ShlxDictTypeVo dict2 = dictService.createDict(typeCreate(code2, "排序字典B", null));

            // 故意以不按 sort 的次序创建
            ShlxDictItemVo i3 = dictService.createItem(itemCreate(dict1.getDictId(), "k3", "值3", 30, null, null));
            ShlxDictItemVo i1 = dictService.createItem(itemCreate(dict1.getDictId(), "k1", "值1", 10, null, null));
            dictService.createItem(itemCreate(dict1.getDictId(), "k2", "值2", 20, null, null));

            // 同 dict 内 itemKey 唯一
            assertThrows(ServiceException.class, () -> dictService.createItem(
                itemCreate(dict1.getDictId(), "k1", "重复", 5, null, null)));
            // 不同 dict 可以使用相同 itemKey
            ShlxDictItemVo other = dictService.createItem(
                itemCreate(dict2.getDictId(), "k1", "另一个字典", 0, null, null));
            assertEquals("k1", other.getItemKey());

            ShlxDictTypeVo detail = dictService.getDict(Long.valueOf(dict1.getDictId()));
            assertEquals(3, detail.getItemCount());
            TableDataInfo<ShlxDictTypeVo> listed = dictService.listDicts(code1, null, 1, 20, null, null);
            assertEquals(1, listed.getTotal());
            assertEquals(3, listed.getRows().get(0).getItemCount());
            assertEquals(List.of("k1", "k2", "k3"),
                detail.getItems().stream().map(ShlxDictItemVo::getItemKey).toList());
            assertEquals(10, detail.getItems().get(0).getSort());
            assertEquals(30, detail.getItems().get(2).getSort());

            ShlxDictItemVo first = detail.getItems().get(0);
            assertEquals(i1.getDictItemId(), first.getDictItemId());
            assertEquals(dict1.getDictId(), first.getDictId());
            assertEquals(code1, first.getDictCode());
            assertEquals("排序字典A", first.getDictName());
            assertEquals("值1", first.getItemValue());
            assertEquals("enabled", first.getStatus());
            assertNotNull(i3.getDictItemId());

            // update: dictId 不允许改
            ShlxDictItemUpdateBo changeDict = itemUpdate("k1", "值1改", 5, null);
            changeDict.setDictId(dict2.getDictId());
            assertThrows(ServiceException.class,
                () -> dictService.updateItem(Long.valueOf(i1.getDictItemId()), changeDict));
            assertEquals(code1, jdbc.queryForObject(
                "select dict_type from sys_dict_data where dict_code=?", String.class,
                Long.valueOf(i1.getDictItemId())));

            // update: 改成同 dict 已存在的 itemKey 被拒绝
            changeDict.setDictId(dict1.getDictId());
            changeDict.setItemKey("k2");
            assertThrows(ServiceException.class,
                () -> dictService.updateItem(Long.valueOf(i1.getDictItemId()), changeDict));

            // 合法更新 sort 后重新按 sort 排序
            ShlxDictItemUpdateBo valid = itemUpdate("k1", "值1改", 5, null);
            ShlxDictItemVo updated = dictService.updateItem(Long.valueOf(i1.getDictItemId()), valid);
            assertEquals(5, updated.getSort());
            assertEquals("值1改", updated.getItemValue());
            assertEquals(List.of("k1", "k2", "k3"),
                dictService.getDict(Long.valueOf(dict1.getDictId())).getItems().stream()
                    .map(ShlxDictItemVo::getItemKey).toList());
        } finally {
            cleanup(code1, code2);
        }
    }

    @Test
    void disabledItemRemainsReadableAndExtJsonRoundTrips() {
        TenantHelper.setDynamic("000000");
        String code = newCode("status");
        try {
            ShlxDictTypeVo dict = dictService.createDict(typeCreate(code, "停用可读字典", null));
            Map<String, Object> ext = new LinkedHashMap<>();
            ext.put("color", "blue");
            ext.put("level", 2);
            ShlxDictItemVo item = dictService.createItem(
                itemCreate(dict.getDictId(), "st_key", "停用项", 1, null, ext));
            assertEquals("enabled", item.getStatus());
            assertTrue(item.getExtJson() instanceof Map<?, ?>);
            assertEquals("blue", ((Map<?, ?>) item.getExtJson()).get("color"));

            ShlxDictItemUpdateBo ub = itemUpdate("st_key", "停用项", null, "disabled");
            ShlxDictItemVo disabled = dictService.updateItem(Long.valueOf(item.getDictItemId()), ub);
            assertEquals("disabled", disabled.getStatus());
            // 更新未传 extJson 时保留原值
            assertEquals("blue", ((Map<?, ?>) disabled.getExtJson()).get("color"));

            // 直接按 id 读仍可读
            assertEquals("disabled", dictService.getItem(Long.valueOf(item.getDictItemId())).getStatus());
            // 字典详情仍返回全部项（不按 status 过滤 items）
            ShlxDictTypeVo detail = dictService.getDict(Long.valueOf(dict.getDictId()));
            assertTrue(detail.getItems().stream().anyMatch(
                v -> item.getDictItemId().equals(v.getDictItemId()) && "disabled".equals(v.getStatus())));
            // 新选项不得再提供停用项；已有业务数据的标签仍可读取
            List<SysDictDataVo> templateRows = templateDictTypeService.selectDictDataByType(code);
            assertTrue(templateRows == null || templateRows.stream().noneMatch(v -> "st_key".equals(v.getDictValue())));
            assertEquals("停用项", templateDictDataService.selectDictLabel(code, "st_key"));

            // 停用字典类型：status 过滤排除，但按 id 详情可读
            ShlxDictTypeUpdateBo typeUb = new ShlxDictTypeUpdateBo();
            typeUb.setName("停用可读字典");
            typeUb.setStatus("disabled");
            dictService.updateDict(Long.valueOf(dict.getDictId()), typeUb);
            assertEquals(0, dictService.listDicts(code, "enabled", 1, 20, null, null).getTotal());
            assertEquals(1, dictService.listDicts(code, "disabled", 1, 20, null, null).getTotal());
            ShlxDictTypeVo afterDisable = dictService.getDict(Long.valueOf(dict.getDictId()));
            assertEquals("disabled", afterDisable.getStatus());
            assertFalse(afterDisable.getItems().isEmpty());
        } finally {
            cleanup(code);
        }
    }
}