package com.omnichannel.crm.mapper.system;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.omnichannel.crm.entity.system.SysDictType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SysDictTypeMapper extends BaseMapper<SysDictType> {

    IPage<SysDictType> selectDictTypePage(IPage<SysDictType> page, @Param("query") SysDictType query);
}
