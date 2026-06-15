package com.omnichannel.crm.common.dto;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.Data;

import java.io.Serializable;

@Data
public class PageQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long current = 1L;
    private Long pageSize = 10L;
    private String orderBy;
    private String orderDirection;

    public <T> IPage<T> toPage() {
        return new Page<>(current != null ? current : 1L, pageSize != null ? pageSize : 10L);
    }

    public <T> IPage<T> toPage(Class<T> clazz) {
        return toPage();
    }
}
