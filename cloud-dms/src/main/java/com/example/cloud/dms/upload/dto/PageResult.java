package com.example.cloud.dms.upload.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 通用分页返回对象。
 *
 * @param <T> 当前页数据类型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> {

    /**
     * 当前页码，从 1 开始。
     */
    private Integer pageNum;

    /**
     * 每页条数。
     */
    private Integer pageSize;

    /**
     * 总记录数。
     */
    private Long total;

    /**
     * 总页数。
     */
    private Long totalPages;

    /**
     * 当前页数据。
     */
    private List<T> records;
}
