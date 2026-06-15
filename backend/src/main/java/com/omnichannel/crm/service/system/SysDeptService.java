package com.omnichannel.crm.service.system;

import com.baomidou.mybatisplus.extension.service.IService;
import com.omnichannel.crm.dto.system.SysDeptDTO;
import com.omnichannel.crm.dto.system.SysDeptQueryDTO;
import com.omnichannel.crm.entity.system.SysDept;
import com.omnichannel.crm.vo.system.SysDeptVO;

import java.util.List;

public interface SysDeptService extends IService<SysDept> {

    List<SysDeptVO> tree(SysDeptQueryDTO dto);

    SysDeptVO get(Long id);

    void add(SysDeptDTO dto);

    void update(SysDeptDTO dto);

    void delete(Long id);

    List<SysDeptVO> listAll();
}
