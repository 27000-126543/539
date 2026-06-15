package com.omnichannel.crm.service.customer.impl;

import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.read.listener.PageReadListener;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.omnichannel.crm.common.exception.BusinessException;
import com.omnichannel.crm.common.result.PageResult;
import com.omnichannel.crm.common.result.ResultCode;
import com.omnichannel.crm.common.util.SecurityUtil;
import com.omnichannel.crm.dto.customer.*;
import com.omnichannel.crm.entity.customer.Customer;
import com.omnichannel.crm.entity.customer.CustomerInteraction;
import com.omnichannel.crm.entity.customer.CustomerTag;
import com.omnichannel.crm.mapper.customer.CustomerMapper;
import com.omnichannel.crm.security.LoginUser;
import com.omnichannel.crm.service.customer.*;
import com.omnichannel.crm.vo.customer.*;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl extends ServiceImpl<CustomerMapper, Customer> implements CustomerService {

    private final CustomerTagService customerTagService;
    private final CustomerTagRelService customerTagRelService;
    private final CustomerContactService customerContactService;
    private final CustomerInteractionService customerInteractionService;
    private final CustomerSentimentService customerSentimentService;
    private final CustomerPortraitService customerPortraitService;

    @Override
    public PageResult<CustomerVO> page(CustomerQueryDTO dto) {
        LoginUser loginUser = SecurityUtil.getLoginUserOrThrow();
        Integer dataScope = getDataScope(loginUser);

        IPage<Customer> page = baseMapper.selectPageWithDataPermission(
                dto.toPage(),
                dto.getMobile(),
                dto.getName(),
                dto.getLevel(),
                dto.getSource(),
                dto.getLifecycle(),
                dto.getTagIds(),
                loginUser.getUserId(),
                loginUser.getDeptId(),
                dataScope
        );

        List<CustomerVO> records = page.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(page.getTotal(), page.getSize(), page.getCurrent(), records);
    }

    @Override
    public CustomerVO detail(Long id) {
        Customer customer = getById(id);
        if (customer == null) {
            throw new BusinessException(ResultCode.CUSTOMER_NOT_FOUND);
        }
        return convertToVO(customer);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(CustomerSaveDTO dto) {
        if (StrUtil.isNotBlank(dto.getMobile())) {
            Long count = lambdaQuery().eq(Customer::getMobile, dto.getMobile()).count();
            if (count > 0) {
                throw new BusinessException(ResultCode.MOBILE_EXIST);
            }
        }

        Customer customer = new Customer();
        BeanUtils.copyProperties(dto, customer);
        customer.setCustomerNo(generateCustomerNo());

        if (customer.getLevel() == null) {
            customer.setLevel(1);
        }
        if (customer.getStatus() == null) {
            customer.setStatus(1);
        }
        if (StrUtil.isBlank(customer.getLifecycle())) {
            customer.setLifecycle("potential");
        }

        Long userId = SecurityUtil.getCurrentUserId();
        if (customer.getOwnerId() == null) {
            customer.setOwnerId(userId);
        }

        save(customer);

        if (dto.getBirthday() != null) {
            customer.setAge(calculateAge(dto.getBirthday()));
            updateById(customer);
        }

        customerTagService.evaluateAutoTags(customer);

        return customer.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(CustomerSaveDTO dto) {
        Customer customer = getById(dto.getId());
        if (customer == null) {
            throw new BusinessException(ResultCode.CUSTOMER_NOT_FOUND);
        }

        if (StrUtil.isNotBlank(dto.getMobile()) && !dto.getMobile().equals(customer.getMobile())) {
            Long count = lambdaQuery()
                    .eq(Customer::getMobile, dto.getMobile())
                    .ne(Customer::getId, dto.getId())
                    .count();
            if (count > 0) {
                throw new BusinessException(ResultCode.MOBILE_EXIST);
            }
        }

        BeanUtils.copyProperties(dto, customer);
        if (dto.getBirthday() != null) {
            customer.setAge(calculateAge(dto.getBirthday()));
        }
        updateById(customer);

        customerTagService.evaluateAutoTags(customer);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Customer customer = getById(id);
        if (customer == null) {
            throw new BusinessException(ResultCode.CUSTOMER_NOT_FOUND);
        }
        removeById(id);
        customerTagRelService.deleteByCustomerId(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDelete(List<Long> ids) {
        removeByIds(ids);
        ids.forEach(customerTagRelService::deleteByCustomerId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignOwner(CustomerAssignDTO dto) {
        List<Customer> customers = listByIds(dto.getCustomerIds());
        if (customers.isEmpty()) {
            throw new BusinessException(ResultCode.CUSTOMER_NOT_FOUND);
        }
        customers.forEach(c -> {
            c.setOwnerId(dto.getOwnerId());
            c.setOwnerName(dto.getOwnerName());
            c.setDeptId(dto.getDeptId());
            c.setDeptName(dto.getDeptName());
        });
        updateBatchById(customers);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchTags(CustomerBatchTagDTO dto) {
        if (dto.getOperationType() != null && dto.getOperationType() == 0) {
            customerTagRelService.batchUnbind(dto.getCustomerIds(), dto.getTagIds());
        } else {
            customerTagRelService.batchBind(dto.getCustomerIds(), dto.getTagIds());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateLevel(CustomerUpdateLevelDTO dto) {
        List<Customer> customers = listByIds(dto.getCustomerIds());
        if (customers.isEmpty()) {
            throw new BusinessException(ResultCode.CUSTOMER_NOT_FOUND);
        }
        customers.forEach(c -> {
            if (dto.getLevel() != null) {
                c.setLevel(dto.getLevel());
            }
            if (dto.getStatus() != null) {
                c.setStatus(dto.getStatus());
            }
            if (StrUtil.isNotBlank(dto.getLifecycle())) {
                c.setLifecycle(dto.getLifecycle());
            }
        });
        updateBatchById(customers);

        for (Customer customer : customers) {
            customerTagService.evaluateAutoTags(customer);
        }
    }

    @Override
    public CustomerDashboardVO dashboard() {
        LoginUser loginUser = SecurityUtil.getLoginUserOrThrow();
        Integer dataScope = getDataScope(loginUser);

        CustomerDashboardVO vo = new CustomerDashboardVO();

        List<Map<String, Object>> stats = baseMapper.selectDashboardStats(
                loginUser.getUserId(), loginUser.getDeptId(), dataScope);
        if (!stats.isEmpty()) {
            Map<String, Object> stat = stats.get(0);
            vo.setTotalCustomers(toLong(stat.get("total")));
            vo.setNewToday(toLong(stat.get("new_today")));
            vo.setNewThisWeek(toLong(stat.get("new_week")));
            vo.setNewThisMonth(toLong(stat.get("new_month")));
            vo.setActiveCustomers(toLong(stat.get("active")));
            vo.setChurnCustomers(toLong(stat.get("churn")));
            vo.setHighValueCustomers(toLong(stat.get("high_value")));
        }

        vo.setLevelDistribution(baseMapper.selectLevelDistribution(
                loginUser.getUserId(), loginUser.getDeptId(), dataScope));
        vo.setSourceDistribution(baseMapper.selectSourceDistribution(
                loginUser.getUserId(), loginUser.getDeptId(), dataScope));
        vo.setLifecycleDistribution(baseMapper.selectLifecycleDistribution(
                loginUser.getUserId(), loginUser.getDeptId(), dataScope));
        vo.setMonthlyTrend(baseMapper.selectMonthlyTrend(
                loginUser.getUserId(), loginUser.getDeptId(), dataScope, 6));

        return vo;
    }

    @Override
    public Customer360ViewVO get360View(Long customerId) {
        CustomerVO customer = detail(customerId);
        Customer360ViewVO view = new Customer360ViewVO();
        view.setCustomer(customer);

        view.setPortrait(customerPortraitService.getByCustomerId(customerId));
        view.setTags(customerTagService.listByCustomerId(customerId));
        view.setContacts(customerContactService.listByCustomerId(customerId));

        CustomerInteractionQueryDTO interactionQuery = new CustomerInteractionQueryDTO();
        interactionQuery.setCustomerId(customerId);
        interactionQuery.setPageSize(10L);
        view.setRecentInteractions(customerInteractionService.page(interactionQuery).getRecords());

        view.setRecentSentiments(customerSentimentService.listByCustomerId(customerId));

        Map<String, Object> consumptionStats = new HashMap<>();
        consumptionStats.put("totalAmount", customer.getTotalAmount() != null ? customer.getTotalAmount() : BigDecimal.ZERO);
        consumptionStats.put("orderCount", customer.getOrderCount() != null ? customer.getOrderCount() : 0);
        consumptionStats.put("lastOrderTime", customer.getLastOrderTime());
        consumptionStats.put("avgOrderAmount", customer.getOrderCount() != null && customer.getOrderCount() > 0
                ? customer.getTotalAmount().divide(BigDecimal.valueOf(customer.getOrderCount()), 2, BigDecimal.ROUND_HALF_UP)
                : BigDecimal.ZERO);
        view.setConsumptionStats(consumptionStats);

        view.setInteractionStats(buildInteractionStats(customerId));
        view.setSentimentStats(buildSentimentStats(customerId));

        return view;
    }

    @Override
    public List<CustomerExportVO> listForExport(CustomerQueryDTO dto) {
        LoginUser loginUser = SecurityUtil.getLoginUserOrThrow();
        Integer dataScope = getDataScope(loginUser);

        IPage<Customer> page = baseMapper.selectPageWithDataPermission(
                new Page<>(1, Integer.MAX_VALUE),
                dto.getMobile(),
                dto.getName(),
                dto.getLevel(),
                dto.getSource(),
                dto.getLifecycle(),
                dto.getTagIds(),
                loginUser.getUserId(),
                loginUser.getDeptId(),
                dataScope
        );

        return page.getRecords().stream()
                .map(this::convertToExportVO)
                .collect(Collectors.toList());
    }

    @Override
    public void exportExcel(CustomerQueryDTO dto, HttpServletResponse response) {
        try {
            List<CustomerExportVO> list = listForExport(dto);
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String fileName = URLEncoder.encode("客户数据_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")), StandardCharsets.UTF_8).replaceAll("\\+", "%20");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
            EasyExcel.write(response.getOutputStream(), CustomerExportVO.class)
                    .sheet("客户数据")
                    .doWrite(list);
        } catch (IOException e) {
            throw new BusinessException(ResultCode.EXPORT_FAILED);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void importExcel(MultipartFile file) {
        try {
            List<CustomerSaveDTO> dtoList = new ArrayList<>();
            EasyExcel.read(file.getInputStream(), CustomerImportDTO.class, new PageReadListener<CustomerImportDTO>(dataList -> {
                for (CustomerImportDTO importDTO : dataList) {
                    CustomerSaveDTO dto = new CustomerSaveDTO();
                    BeanUtils.copyProperties(importDTO, dto);
                    dtoList.add(dto);
                }
            })).sheet().doRead();

            for (CustomerSaveDTO dto : dtoList) {
                try {
                    create(dto);
                } catch (Exception ignored) {
                }
            }
        } catch (IOException e) {
            throw new BusinessException(ResultCode.IMPORT_FAILED);
        }
    }

    private CustomerVO convertToVO(Customer customer) {
        CustomerVO vo = new CustomerVO();
        BeanUtils.copyProperties(customer, vo);
        vo.setLevelName(getLevelName(customer.getLevel()));
        vo.setLifecycleName(getLifecycleName(customer.getLifecycle()));
        vo.setStatusName(getStatusName(customer.getStatus()));
        vo.setSourceName(getSourceName(customer.getSource()));
        vo.setTags(customerTagService.listByCustomerId(customer.getId()));
        return vo;
    }

    private CustomerExportVO convertToExportVO(Customer customer) {
        CustomerExportVO vo = new CustomerExportVO();
        BeanUtils.copyProperties(customer, vo);
        vo.setLevelName(getLevelName(customer.getLevel()));
        vo.setLifecycleName(getLifecycleName(customer.getLifecycle()));
        vo.setStatusName(getStatusName(customer.getStatus()));
        vo.setSourceName(getSourceName(customer.getSource()));
        return vo;
    }

    private String generateCustomerNo() {
        String prefix = "KH" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        LambdaQueryWrapper<Customer> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(Customer::getCustomerNo, prefix);
        Long count = count(wrapper);
        return prefix + String.format("%04d", count + 1);
    }

    private Integer calculateAge(LocalDate birthday) {
        return LocalDate.now().getYear() - birthday.getYear();
    }

    private Integer getDataScope(LoginUser loginUser) {
        if (loginUser.getRoles() != null && loginUser.getRoles().contains("admin")) {
            return 1;
        }
        if (SecurityUtil.hasPermission("customer:all")) {
            return 1;
        }
        if (SecurityUtil.hasPermission("customer:dept")) {
            return 2;
        }
        if (SecurityUtil.hasPermission("customer:deptAndChildren")) {
            return 3;
        }
        return 4;
    }

    private Long toLong(Object obj) {
        if (obj == null) return 0L;
        if (obj instanceof Long) return (Long) obj;
        if (obj instanceof Integer) return ((Integer) obj).longValue();
        return Long.parseLong(obj.toString());
    }

    private Map<String, Object> buildInteractionStats(Long customerId) {
        Map<String, Object> stats = new HashMap<>();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime monthAgo = now.minusMonths(1);
        stats.put("totalCount", lambdaQuery()
                .eq(CustomerInteraction::getCustomerId, customerId).count());
        stats.put("channels", customerInteractionService.channelStats(customerId, null, null));
        stats.put("recentMonth", customerInteractionService.timeStats(customerId, monthAgo, now, "day"));
        return stats;
    }

    private Map<String, Object> buildSentimentStats(Long customerId) {
        Map<String, Object> stats = new HashMap<>();
        CustomerSentimentQueryDTO dto = new CustomerSentimentQueryDTO();
        dto.setCustomerId(customerId);
        stats.put("distribution", customerSentimentService.sentimentDistribution(dto));
        stats.put("trend", customerSentimentService.sentimentTrend(dto));
        return stats;
    }

    private String getLevelName(Integer level) {
        if (level == null) return "";
        return switch (level) {
            case 1 -> "普通客户";
            case 2 -> "重要客户";
            case 3 -> "VIP客户";
            case 4 -> "SVIP客户";
            default -> "未知";
        };
    }

    private String getLifecycleName(String lifecycle) {
        if (StrUtil.isBlank(lifecycle)) return "";
        return switch (lifecycle) {
            case "potential" -> "潜在客户";
            case "new" -> "新客户";
            case "developing" -> "发展中客户";
            case "stable" -> "稳定客户";
            case "churn" -> "流失客户";
            default -> lifecycle;
        };
    }

    private String getStatusName(Integer status) {
        if (status == null) return "";
        return switch (status) {
            case 0 -> "禁用";
            case 1 -> "正常";
            case 2 -> "冻结";
            default -> "未知";
        };
    }

    private String getSourceName(String source) {
        if (StrUtil.isBlank(source)) return "";
        return switch (source) {
            case "online" -> "线上推广";
            case "offline" -> "线下门店";
            case "referral" -> "客户推荐";
            case "activity" -> "市场活动";
            case "telemarketing" -> "电话营销";
            case "other" -> "其他";
            default -> source;
        };
    }
}
