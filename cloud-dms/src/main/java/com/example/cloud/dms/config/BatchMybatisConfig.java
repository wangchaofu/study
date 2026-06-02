package com.example.cloud.dms.config;

import org.apache.ibatis.session.ExecutorType;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis Batch Executor 配置。
 *
 * <p>普通 Mapper 默认使用 SIMPLE 执行器，适合日常查询和单次写入。
 * 大批量导入时使用 BATCH 执行器，可以把多次相同 SQL 模板的 insert 缓存在 JDBC 批处理中，
 * 再通过 flushStatements() 成批发送给数据库。</p>
 *
 * <p>注意：flushStatements() 只是把批处理语句发送给数据库执行，不等于事务提交。
 * 当前上传接口外层仍由 Spring @Transactional 控制事务，方法全部成功才 commit，
 * 中途任意异常都会 rollback，从而满足强一致要求。</p>
 */
@Configuration
public class BatchMybatisConfig {

    /**
     * Batch 专用 SqlSessionTemplate。
     *
     * @param sqlSessionFactory 项目默认的 MyBatis SqlSessionFactory
     * @return 使用 ExecutorType.BATCH 的 SqlSessionTemplate
     */
    @Bean("batchSqlSessionTemplate")
    public SqlSessionTemplate batchSqlSessionTemplate(SqlSessionFactory sqlSessionFactory) {
        return new SqlSessionTemplate(sqlSessionFactory, ExecutorType.BATCH);
    }
}
