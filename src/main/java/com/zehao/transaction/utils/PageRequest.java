package com.zehao.transaction.utils;

import com.zehao.transaction.query.ExtendParams;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;


@Data
@AllArgsConstructor
public class PageRequest {

    @NotNull(message = "missing: page")
    @Min(value = 1, message = "page must greater than or equal to 1")
    private Integer page;

    @NotNull(message = "missing: size")
    @Min(value = 1, message = "size must greater than or equal to 1")
    private Integer size;

    private ExtendParams extendParams;
}
