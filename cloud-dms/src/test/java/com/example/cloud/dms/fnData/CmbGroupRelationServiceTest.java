package com.example.cloud.dms.fnData;

import com.example.cloud.common.exception.BusinessException;
import com.example.cloud.dms.fnData.dto.CmbGroupRelationAddDTO;
import com.example.cloud.dms.fnData.mapper.CmbGroupRelationMapper;
import com.example.cloud.dms.fnData.service.CmbGroupRelationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class CmbGroupRelationServiceTest {

    @Autowired
    private CmbGroupRelationService relationService;

    @Autowired
    private CmbGroupRelationMapper relationMapper;

    private static final String CMBNO = "CMB_TEST1";

    @BeforeEach
    void beforeEach() {
        // 清理关系数据
        relationMapper.deleteRelationsByCmbno(CMBNO);

        // 插入测试真实组合。
        // 注意：必须有这条组合数据，select ... for update 才能锁住 dms_combination_info 中的行。
        //relationMapper.insertTestCombinationIgnore(CMBNO, "测试真实组合001");
    }

    @Test
    void addCmbToGroup_shouldSuccess_whenNoDateOverlap() {
        CmbGroupRelationAddDTO dto = new CmbGroupRelationAddDTO();
        dto.setNodeId("GROUP_A");
        dto.setCmbno(CMBNO);
        dto.setStartDate(LocalDate.of(2020, 1, 1));
        dto.setEndDate(LocalDate.of(2023, 1, 1));
        dto.setOperator("test-user");

        relationService.addCmbToGroup(dto);

        int count = relationMapper.countRelationsByCmbno(CMBNO);
        assertEquals(1, count);
    }

    @Test
    void addCmbToGroup_shouldFail_whenDateOverlap() {
        CmbGroupRelationAddDTO first = new CmbGroupRelationAddDTO();
        first.setNodeId("GROUP_A");
        first.setCmbno(CMBNO);
        first.setStartDate(LocalDate.of(2020, 1, 1));
        first.setEndDate(LocalDate.of(2023, 1, 1));
        first.setOperator("test-user");

        relationService.addCmbToGroup(first);

        CmbGroupRelationAddDTO second = new CmbGroupRelationAddDTO();
        second.setNodeId("GROUP_B");
        second.setCmbno(CMBNO);
        second.setStartDate(LocalDate.of(2022, 1, 1));
        second.setEndDate(LocalDate.of(2024, 1, 1));
        second.setOperator("test-user");

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> relationService.addCmbToGroup(second)
        );

        assertTrue(exception.getMessage().contains("不能重复添加"));

        int count = relationMapper.countRelationsByCmbno(CMBNO);
        assertEquals(1, count);
    }

    @Test
    void addCmbToGroup_shouldSuccess_whenDateNotOverlap() {
        CmbGroupRelationAddDTO first = new CmbGroupRelationAddDTO();
        first.setNodeId("GROUP_A");
        first.setCmbno(CMBNO);
        first.setStartDate(LocalDate.of(2020, 1, 1));
        first.setEndDate(LocalDate.of(2023, 1, 1));
        first.setOperator("test-user");

        relationService.addCmbToGroup(first);

        CmbGroupRelationAddDTO second = new CmbGroupRelationAddDTO();
        second.setNodeId("GROUP_B");
        second.setCmbno(CMBNO);
        second.setStartDate(LocalDate.of(2023, 1, 2));
        second.setEndDate(LocalDate.of(2024, 1, 1));
        second.setOperator("test-user");

        relationService.addCmbToGroup(second);

        int count = relationMapper.countRelationsByCmbno(CMBNO);
        assertEquals(2, count);
    }

    @Test
    void addCmbToGroup_concurrentOverlap_shouldOnlyOneSuccess() throws Exception {
        int threadCount = 2;

        ExecutorService executorService = Executors.newFixedThreadPool(threadCount);

        CountDownLatch readyLatch = new CountDownLatch(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);

        List<Callable<Boolean>> tasks = new ArrayList<>();

        tasks.add(() -> {
            readyLatch.countDown();
            startLatch.await();

            CmbGroupRelationAddDTO dto = new CmbGroupRelationAddDTO();
            dto.setNodeId("GROUP_A");
            dto.setCmbno(CMBNO);
            dto.setStartDate(LocalDate.of(2020, 1, 1));
            dto.setEndDate(LocalDate.of(2023, 1, 1));
            dto.setOperator("user-a");

            try {
                relationService.addCmbToGroup(dto);
                return true;
            } catch (BusinessException e) {
                return false;
            }
        });

        tasks.add(() -> {
            readyLatch.countDown();
            startLatch.await();

            CmbGroupRelationAddDTO dto = new CmbGroupRelationAddDTO();
            dto.setNodeId("GROUP_B");
            dto.setCmbno(CMBNO);
            dto.setStartDate(LocalDate.of(2022, 1, 1));
            dto.setEndDate(LocalDate.of(2024, 1, 1));
            dto.setOperator("user-b");

            try {
                relationService.addCmbToGroup(dto);
                return true;
            } catch (BusinessException e) {
                return false;
            }
        });

        // 等两个线程都准备好
        assertTrue(readyLatch.await(5, TimeUnit.SECONDS));

        // 同时放行，模拟并发请求
        startLatch.countDown();

        List<Future<Boolean>> futures = executorService.invokeAll(tasks);

        executorService.shutdown();
        assertTrue(executorService.awaitTermination(10, TimeUnit.SECONDS));

        long successCount = 0;
        long failCount = 0;

        for (Future<Boolean> future : futures) {
            if (future.get()) {
                successCount++;
            } else {
                failCount++;
            }
        }

        assertEquals(1, successCount);
        assertEquals(1, failCount);

        int dbCount = relationMapper.countRelationsByCmbno(CMBNO);
        assertEquals(1, dbCount);
    }
}
