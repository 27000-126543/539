package com.omnichannel.crm.service.system.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.omnichannel.crm.common.exception.BusinessException;
import com.omnichannel.crm.common.result.PageResult;
import com.omnichannel.crm.common.result.ResultCode;
import com.omnichannel.crm.dto.system.SysDictDataDTO;
import com.omnichannel.crm.dto.system.SysDictDataQueryDTO;
import com.omnichannel.crm.entity.system.SysDictData;
import com.omnichannel.crm.mapper.system.SysDictDataMapper;
import com.omnichannel.crm.service.system.SysDictDataService;
import com.omnichannel.crm.vo.system.SysDictDataVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SysDictDataServiceImpl extends ServiceImpl<SysDictDataMapper, SysDictData> implements SysDictDataService {

    private final RedisTemplate<String, Object> redisTemplate;

    private static final String DICT_CACHE_PREFIX = "sys:dict:";
    private static final long DICT_CACHE_EXPIRE = 3600;

    @Override
    public PageResult<SysDictDataVO> page(SysDictDataQueryDTO dto) {
        LambdaQueryWrapper<SysDictData> wrapper = buildQueryWrapper(dto);
        IPage<SysDictData> page = baseMapper.selectPage(dto.toPage(), wrapper);
        return PageResult.of(page.convert(this::convertToVO));
    }

    private LambdaQueryWrapper<SysDictData> buildQueryWrapper(SysDictDataQueryDTO dto) {
        LambdaQueryWrapper<SysDictData> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(dto.getDictType()), SysDictData::getDictType, dto.getDictType())
                .like(StrUtil.isNotBlank(dto.getDictLabel()), SysDictData::getDictLabel, dto.getDictLabel())
                .eq(dto.getStatus() != null, SysDictData::getStatus, dto.getStatus())
                .orderByAsc(SysDictData::getDictType, SysDictData::getOrderNum);
        return wrapper;
    }

    @Override
    public SysDictDataVO get(Long id) {
        SysDictData dictData = getById(id);
        if (dictData == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        return convertToVO(dictData);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(SysDictDataDTO dto) {
        SysDictData dictData = BeanUtil.copyProperties(dto, SysDictData.class);
        dictData.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        dictData.setIsDefault(dto.getIsDefault() != null ? dto.getIsDefault() : 0);
        save(dictData);
        redisTemplate.delete(DICT_CACHE_PREFIX + dto.getDictType());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(SysDictDataDTO dto) {
        SysDictData exist = getById(dto.getId());
        if (exist == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        String oldDictType = exist.getDictType();
        SysDictData dictData = BeanUtil.copyProperties(dto, SysDictData.class);
        updateById(dictData);
        redisTemplate.delete(DICT_CACHE_PREFIX + oldDictType);
        if (!oldDictType.equals(dto.getDictType())) {
            redisTemplate.delete(DICT_CACHE_PREFIX + dto.getDictType());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(List<Long> ids) {
        for (Long id : ids) {
            SysDictData dictData = getById(id);
            if (dictData != null) {
                redisTemplate.delete(DICT_CACHE_PREFIX + dictData.getDictType());
            }
        }
        removeByIds(ids);
    }

    @Override
    public List<SysDictDataVO> listByDictType(String dictType) {
        String cacheKey = DICT_CACHE_PREFIX + dictType;
        Object cache = redisTemplate.opsForValue().get(cacheKey);
        if (cache != null) {
            return (List<SysDictDataVO>) cache;
        }

        List<SysDictData> list = list(new LambdaQueryWrapper<SysDictData>()
                .eq(SysDictData::getDictType, dictType)
                .eq(SysDictData::getStatus, 1)
                .orderByAsc(SysDictData::getOrderNum));
        List<SysDictDataVO> voList = list.stream().map(this::convertToVO).collect(Collectors.toList());

        redisTemplate.opsForValue().set(cacheKey, voList, DICT_CACHE_EXPIRE, TimeUnit.SECONDS);
        return voList;
    }

    private SysDictDataVO convertToVO(SysDictData dictData) {
        return BeanUtil.copyProperties(dictData, SysDictDataVO.class);
    }
}
