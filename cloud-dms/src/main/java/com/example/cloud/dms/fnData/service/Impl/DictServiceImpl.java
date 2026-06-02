package com.example.cloud.dms.fnData.service.Impl;

import com.example.cloud.dms.fnData.service.DictService;
import com.example.cloud.dms.fnData.dto.DictDTO;
import com.example.cloud.dms.fnData.mapper.DictMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class DictServiceImpl implements DictService {

    private static final String DICT_CACHE_KEY_PREFIX = "dms:dict:";

    @Autowired
    private DictMapper dictMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    public List<DictDTO> getDictByType(String dictType) {
        String redisKey = DICT_CACHE_KEY_PREFIX + dictType;

        // 1. 先查 Redis
        Object cache = redisTemplate.opsForValue().get(redisKey);
        log.info("[DictServiceImpl.getDictByType] 查询缓存，key = {}", redisKey);
        if (cache != null) {
            return (List<DictDTO>) cache;
        }

        // 2. Redis 没有，再查数据库
        List<DictDTO> dictList = dictMapper.selectByDictType(dictType);
        log.info("[DictServiceImpl.selectByDictType] 查询数据库，key = {}", dictList);
        // 3. 写入 Redis，设置过期时间
        if (dictList != null && !dictList.isEmpty()) {
            log.info("写入缓存");
            redisTemplate.opsForValue().set(
                    redisKey,
                    dictList,
                    30,
                    TimeUnit.MINUTES
            );
        }

        // 4. 返回数据
        return dictList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDict(DictDTO dto) {

        // 更新数据库
        dictMapper.updateDict(dto);
        log.info("[DictServiceImpl.updateDict] 更新数据库，key = {}", dto);

        // 删除缓存
        String redisKey =
                DICT_CACHE_KEY_PREFIX + dto.getDictType();

        redisTemplate.delete(redisKey);
        log.info("[DictServiceImpl.updateDict] 删除缓存，key = {}", redisKey);
    }

    @Transactional(rollbackFor = Exception.class)
    public void addDict(DictDTO dto) {
        // 1. 新增数据库
        dictMapper.insertDict(dto);

        // 2. 删除对应字典缓存
        String redisKey = "dms:dict:" + dto.getDictType();
        redisTemplate.delete(redisKey);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteDict(Long id) {
        // 1. 先查出 dictType
        DictDTO old = dictMapper.selectById(id);

        // 2. 删除数据库，或逻辑删除
        dictMapper.deleteById(id);

        // 3. 删除对应缓存
        String redisKey = "dms:dict:" + old.getDictType();
        redisTemplate.delete(redisKey);
    }
}
