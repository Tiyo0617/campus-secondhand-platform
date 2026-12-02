package com.example.secondhand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.secondhand.entity.FenLB;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select; // 引入这个

@Mapper
public interface FenLBMapper extends BaseMapper<FenLB> {
    
    // 手写一条简单的 SQL，绕过 MyBatis-Plus 的自动映射
    @Select("SELECT * FROM FenLB LIMIT 1")
    FenLB getFirstOne();
}