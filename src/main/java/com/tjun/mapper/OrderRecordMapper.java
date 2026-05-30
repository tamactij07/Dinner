package com.tjun.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tjun.model.OrderRecord;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderRecordMapper extends BaseMapper<OrderRecord> {
}
