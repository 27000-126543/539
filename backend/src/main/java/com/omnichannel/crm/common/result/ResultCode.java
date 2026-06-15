package com.omnichannel.crm.common.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    ERROR(500, "操作失败"),

    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或Token已过期"),
    FORBIDDEN(403, "无访问权限"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不允许"),

    LOGIN_ERROR(1001, "用户名或密码错误"),
    USER_DISABLED(1002, "账号已被禁用"),
    CAPTCHA_ERROR(1003, "验证码错误"),
    TOKEN_EXPIRED(1004, "Token已过期"),
    TOKEN_INVALID(1005, "Token无效"),
    OLD_PASSWORD_ERROR(1006, "原密码错误"),
    USERNAME_EXIST(1007, "用户名已存在"),
    MOBILE_EXIST(1008, "手机号已存在"),
    EMAIL_EXIST(1009, "邮箱已存在"),

    DATA_PERMISSION_DENIED(2001, "数据权限不足"),
    DATA_NOT_EXIST(2002, "数据不存在"),
    DATA_ALREADY_EXIST(2003, "数据已存在"),

    WORKFLOW_ERROR(3001, "流程异常"),
    WORKFLOW_NODE_NOT_FOUND(3002, "审批节点不存在"),
    WORKFLOW_ALREADY_APPROVED(3003, "该节点已审批"),
    WORKFLOW_NOT_YOUR_TURN(3004, "当前轮不到您审批"),

    CUSTOMER_NOT_FOUND(4001, "客户不存在"),
    ORDER_NOT_FOUND(4002, "工单不存在"),
    CHANNEL_ERROR(4003, "渠道接入异常"),
    MESSAGE_SEND_FAILED(4004, "消息发送失败"),

    UPLOAD_FAILED(5001, "文件上传失败"),
    EXPORT_FAILED(5002, "导出失败"),
    IMPORT_FAILED(5003, "导入失败"),
    FILE_TOO_LARGE(5004, "文件过大");

    private final Integer code;
    private final String message;
}
