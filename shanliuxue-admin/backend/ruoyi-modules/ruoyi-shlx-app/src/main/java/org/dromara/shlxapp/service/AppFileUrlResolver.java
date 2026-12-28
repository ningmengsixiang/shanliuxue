package org.dromara.shlxapp.service;

import lombok.RequiredArgsConstructor;
import org.dromara.shlxapp.support.AppView;
import org.dromara.system.service.ShlxFileStorage;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * App 业务响应里的文件 URL 解析：把 *FileId 解析为可访问 URL。
 *
 * <p>规则：slx_file 不存在或尚未上传完成（sha256 为空）→ null；私有文件恒返回短时签名 URL；
 * 公开文件返回 {@code /app/files/{id}/content} 直读 URL；调用方可要求一律签名（preferSigned）。</p>
 */
@Component
@RequiredArgsConstructor
public class AppFileUrlResolver {

    private static final String TENANT = "000000";

    private final JdbcTemplate jdbc;
    private final ShlxFileStorage storage;

    public String url(Object fileIdRaw, boolean preferSigned) {
        Long fileId = AppView.longVal(fileIdRaw);
        if (fileId == null) {
            return null;
        }
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select id, is_private, sha256 from slx_file where tenant_id = ? and id = ? limit 1", TENANT, fileId);
        if (rows.isEmpty()) {
            return null;
        }
        Map<String, Object> row = rows.get(0);
        if (row.get("sha256") == null || String.valueOf(row.get("sha256")).isBlank()) {
            return null;
        }
        Integer priv = AppView.intVal(row.get("is_private"));
        boolean isPrivate = priv != null && priv == 1;
        if (isPrivate || preferSigned) {
            return storage.signedUrl("/app/files", fileId, storage.previewExpireSeconds(), null);
        }
        return storage.publicUrl("/app/files", fileId);
    }
}