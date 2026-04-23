package com.easycloud.file.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easycloud.file.model.entity.FileInfoPo;
import org.apache.ibatis.annotations.*;

@Mapper
public interface FileInfoMapper extends BaseMapper<FileInfoPo> {

    @Select("SELECT 1")
    public Integer connectionCheck();

}
