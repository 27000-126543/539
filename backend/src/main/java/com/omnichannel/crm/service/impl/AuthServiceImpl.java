package com.omnichannel.crm.service.impl;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.google.code.kaptcha.Producer;
import com.omnichannel.crm.common.exception.BusinessException;
import com.omnichannel.crm.common.result.ResultCode;
import com.omnichannel.crm.common.util.SecurityUtil;
import com.omnichannel.crm.dto.system.LoginDTO;
import com.omnichannel.crm.dto.system.RefreshTokenDTO;
import com.omnichannel.crm.entity.system.SysDept;
import com.omnichannel.crm.entity.system.SysUser;
import com.omnichannel.crm.mapper.system.SysDeptMapper;
import com.omnichannel.crm.security.JwtTokenProvider;
import com.omnichannel.crm.security.LoginUser;
import com.omnichannel.crm.service.AuthService;
import com.omnichannel.crm.service.system.SysMenuService;
import com.omnichannel.crm.service.system.SysRoleService;
import com.omnichannel.crm.service.system.SysUserService;
import com.omnichannel.crm.vo.system.CaptchaVO;
import com.omnichannel.crm.vo.system.LoginVO;
import com.omnichannel.crm.vo.system.RouterVO;
import com.omnichannel.crm.vo.system.UserInfoVO;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserService sysUserService;
    private final SysRoleService sysRoleService;
    private final SysMenuService sysMenuService;
    private final SysDeptMapper sysDeptMapper;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final RedisTemplate<String, Object> redisTemplate;

    @Resource
    private Producer captchaProducer;

    @Value("${jwt.expiration}")
    private Long expiration;

    @Value("${login.captcha-enabled:true}")
    private Boolean captchaEnabled;

    private static final String CAPTCHA_CACHE_PREFIX = "sys:captcha:";
    private static final long CAPTCHA_EXPIRE = 300;
    private static final String TOKEN_BLACKLIST_PREFIX = "sys:token:blacklist:";

    @Override
    public LoginVO login(LoginDTO dto) {
        if (captchaEnabled) {
            validateCaptcha(dto.getUuid(), dto.getCode());
        }

        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(dto.getUsername(), dto.getPassword())
            );
        } catch (Exception e) {
            log.error("用户登录失败: {}", dto.getUsername(), e);
            throw new BusinessException(ResultCode.LOGIN_ERROR);
        }

        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        if (loginUser.getStatus() != null && loginUser.getStatus() == 0) {
            throw new BusinessException(ResultCode.USER_DISABLED);
        }

        SecurityContextHolder.getContext().setAuthentication(authentication);

        updateLoginInfo(loginUser.getUserId());

        String accessToken = jwtTokenProvider.generateToken(loginUser.getUserId(), loginUser.getUsername());
        String refreshToken = jwtTokenProvider.generateRefreshToken(loginUser.getUserId(), loginUser.getUsername());

        return LoginVO.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(expiration)
                .build();
    }

    @Override
    public void logout() {
        LoginUser loginUser = SecurityUtil.getLoginUser();
        if (loginUser != null) {
            String token = getCurrentToken();
            if (StrUtil.isNotBlank(token)) {
                Long expireTime = jwtTokenProvider.parseToken(token).getExpiration().getTime() - System.currentTimeMillis();
                if (expireTime > 0) {
                    redisTemplate.opsForValue().set(TOKEN_BLACKLIST_PREFIX + token, 1, expireTime, TimeUnit.MILLISECONDS);
                }
            }
        }
        SecurityContextHolder.clearContext();
    }

    @Override
    public UserInfoVO getInfo() {
        LoginUser loginUser = SecurityUtil.getLoginUserOrThrow();

        SysUser user = sysUserService.getById(loginUser.getUserId());
        String deptName = null;
        if (user != null && user.getDeptId() != null) {
            SysDept dept = sysDeptMapper.selectById(user.getDeptId());
            if (dept != null) {
                deptName = dept.getDeptName();
            }
        }

        Set<String> roles = sysRoleService.getRoleKeysByUserId(loginUser.getUserId());
        Set<String> permissions = sysMenuService.getPermsByUserId(loginUser.getUserId());

        return UserInfoVO.builder()
                .userId(loginUser.getUserId())
                .username(loginUser.getUsername())
                .nickname(loginUser.getNickname())
                .avatar(loginUser.getAvatar())
                .mobile(loginUser.getMobile())
                .email(loginUser.getEmail())
                .deptId(loginUser.getDeptId())
                .deptName(deptName)
                .status(loginUser.getStatus())
                .roles(roles)
                .permissions(permissions)
                .build();
    }

    @Override
    public List<RouterVO> getRouters() {
        LoginUser loginUser = SecurityUtil.getLoginUserOrThrow();
        return sysMenuService.buildRouters(loginUser.getUserId());
    }

    @Override
    public LoginVO refreshToken(RefreshTokenDTO dto) {
        if (!jwtTokenProvider.validateToken(dto.getRefreshToken())) {
            throw new BusinessException(ResultCode.TOKEN_INVALID);
        }

        Long userId = jwtTokenProvider.getUserIdFromToken(dto.getRefreshToken());
        String username = jwtTokenProvider.getUsernameFromToken(dto.getRefreshToken());

        if (userId == null || StrUtil.isBlank(username)) {
            throw new BusinessException(ResultCode.TOKEN_INVALID);
        }

        String accessToken = jwtTokenProvider.generateToken(userId, username);
        String refreshToken = jwtTokenProvider.generateRefreshToken(userId, username);

        return LoginVO.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(expiration)
                .build();
    }

    @Override
    public CaptchaVO captcha() {
        String uuid = IdUtil.simpleUUID();
        String code = captchaProducer.createText();

        BufferedImage image = captchaProducer.createImage(code);
        String base64Img;
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", outputStream);
            base64Img = "data:image/png;base64," + Base64.encode(outputStream.toByteArray());
        } catch (IOException e) {
            throw new BusinessException("验证码生成失败");
        }

        redisTemplate.opsForValue().set(CAPTCHA_CACHE_PREFIX + uuid, code, CAPTCHA_EXPIRE, TimeUnit.SECONDS);

        return CaptchaVO.builder()
                .uuid(uuid)
                .img(base64Img)
                .enabled(captchaEnabled)
                .build();
    }

    private void validateCaptcha(String uuid, String code) {
        if (StrUtil.isBlank(uuid) || StrUtil.isBlank(code)) {
            throw new BusinessException(ResultCode.CAPTCHA_ERROR);
        }
        String cacheKey = CAPTCHA_CACHE_PREFIX + uuid;
        Object cachedCode = redisTemplate.opsForValue().get(cacheKey);
        redisTemplate.delete(cacheKey);
        if (cachedCode == null || !code.equalsIgnoreCase(cachedCode.toString())) {
            throw new BusinessException(ResultCode.CAPTCHA_ERROR);
        }
    }

    private void updateLoginInfo(Long userId) {
        try {
            SysUser user = sysUserService.getById(userId);
            if (user != null) {
                user.setLoginIp(getClientIp());
                user.setLoginTime(java.time.LocalDateTime.now());
                sysUserService.updateById(user);
            }
        } catch (Exception e) {
            log.warn("更新登录信息失败", e);
        }
    }

    private String getClientIp() {
        try {
            org.springframework.web.context.request.RequestAttributes attributes =
                    org.springframework.web.context.request.RequestContextHolder.getRequestAttributes();
            if (attributes instanceof org.springframework.web.context.request.ServletRequestAttributes) {
                jakarta.servlet.http.HttpServletRequest request =
                        ((org.springframework.web.context.request.ServletRequestAttributes) attributes).getRequest();
                String ip = request.getHeader("X-Forwarded-For");
                if (StrUtil.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
                    ip = request.getHeader("Proxy-Client-IP");
                }
                if (StrUtil.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
                    ip = request.getHeader("WL-Proxy-Client-IP");
                }
                if (StrUtil.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
                    ip = request.getHeader("HTTP_CLIENT_IP");
                }
                if (StrUtil.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
                    ip = request.getHeader("HTTP_X_FORWARDED_FOR");
                }
                if (StrUtil.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
                    ip = request.getRemoteAddr();
                }
                if (StrUtil.isNotBlank(ip) && ip.contains(",")) {
                    ip = ip.split(",")[0];
                }
                return ip;
            }
        } catch (Exception e) {
            log.warn("获取客户端IP失败", e);
        }
        return "127.0.0.1";
    }

    private String getCurrentToken() {
        try {
            org.springframework.web.context.request.RequestAttributes attributes =
                    org.springframework.web.context.request.RequestContextHolder.getRequestAttributes();
            if (attributes instanceof org.springframework.web.context.request.ServletRequestAttributes) {
                jakarta.servlet.http.HttpServletRequest request =
                        ((org.springframework.web.context.request.ServletRequestAttributes) attributes).getRequest();
                String header = request.getHeader("Authorization");
                if (StrUtil.isNotBlank(header) && header.startsWith("Bearer ")) {
                    return header.substring(7);
                }
            }
        } catch (Exception e) {
            log.warn("获取当前Token失败", e);
        }
        return null;
    }
}
