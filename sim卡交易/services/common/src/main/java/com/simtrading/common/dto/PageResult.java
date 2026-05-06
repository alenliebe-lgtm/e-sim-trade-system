package com.simtrading.common.dto;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.List;

@Data
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class PageResult<T> {

    private long total;
    private int page;
    private int size;
    private List<T> items;

    public static <T> PageResult<T> of(Page<?> page, List<T> items) {
        return new PageResult<>(page.getTotalElements(), page.getNumber() + 1, page.getSize(), items);
    }

    public static <T> PageResult<T> of(long total, int page, int size, List<T> items) {
        return new PageResult<>(total, page, size, items);
    }
}
