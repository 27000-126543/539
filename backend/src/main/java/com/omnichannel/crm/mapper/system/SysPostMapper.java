package com.omnichannel.crm.mapper.system;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.omnichannel.crm.entity.system.SysPost;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SysPostMapper extends BaseMapper<SysPost> {

    IPage<SysPost> selectPostPage(IPage<SysPost> page, @Param("query") SysPost query);
}
