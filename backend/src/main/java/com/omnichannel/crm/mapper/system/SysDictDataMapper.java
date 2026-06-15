package com.omnichannel.crm.mapper.system;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.omnichannel.crm.entity.system.SysDictData;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysDictDataMapper extends BaseMapper<SysDictData> {

    IPage<SysDictData> selectDictDataPage(IPage<SysDictData> page, @Param("query") SysDictData query);

    List<SysDictData> selectDictDataByType(@Param("dictType") String dictType);
}
