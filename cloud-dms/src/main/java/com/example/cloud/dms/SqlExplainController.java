package com.example.cloud.dms;

import com.example.cloud.common.exception.BusinessException;
import com.example.cloud.common.web.ResponseInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/sql")
public class SqlExplainController {

    private final JdbcTemplate jdbcTemplate;

    @GetMapping("/explain")
    public ResponseInfo explain(@RequestParam("sql") String sql) {
        String trimmedSql = sql == null ? "" : sql.trim();
        if (!trimmedSql.toLowerCase().startsWith("select ")) {
            throw new BusinessException("EXPLAIN 只允许 SELECT 语句");
        }

        List<Map<String, Object>> rows = jdbcTemplate.queryForList("EXPLAIN " + trimmedSql);
        return ResponseInfo.success(rows);
    }
}
