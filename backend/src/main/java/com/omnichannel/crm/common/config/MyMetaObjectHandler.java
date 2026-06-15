package com.omnichannel.crm.common.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.omnichannel.crm.common.util.SecurityUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
public class MyMetaObjectHandler implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, LocalDateTime.now());
        this.strictInsertFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
        this.strictInsertFill(metaObject, "deleted", Integer.class, 0);
        Long userId = SecurityUtil.getCurrentUserId();
        this.strictInsertFill(metaObject, "createBy", Long.class, userId != null ? userId : 0L);
        this.strictInsertFill(metaObject, "updateBy", Long.class, userId != null ? userId : 0L);
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
        Long userId = SecurityUtil.getCurrentUserId();
        this.strictUpdateFill(metaObject, "updateBy", Long.class, userId != null ? userId : 0L);
    }
}
