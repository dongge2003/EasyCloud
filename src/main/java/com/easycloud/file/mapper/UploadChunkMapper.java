package com.easycloud.file.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easycloud.file.model.entity.UploadChunkPo;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 文件分片记录表 Mapper 接口
 * </p>
 *
 * @author author
 * @since 2026-04-15
 */
@Mapper
public interface UploadChunkMapper extends BaseMapper<UploadChunkPo> {


}
