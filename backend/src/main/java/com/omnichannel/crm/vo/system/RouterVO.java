package com.omnichannel.crm.vo.system;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class RouterVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String name;

    private String path;

    private String component;

    private String redirect;

    private Boolean alwaysShow;

    private RouterMetaVO meta;

    private List<RouterVO> children;
}
