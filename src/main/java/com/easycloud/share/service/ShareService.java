package com.easycloud.share.service;


import com.easycloud.common.result.Result;
import com.easycloud.share.model.dto.GetSharFileDto;
import com.easycloud.share.model.dto.ShareFilesDto;
import com.easycloud.share.model.vo.FileListShareVo;
import com.easycloud.share.model.vo.ShareDataVo;
import com.easycloud.share.model.vo.ShareFileVo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface ShareService {


    ShareDataVo getShareData(GetSharFileDto getSharFileDto);

    ShareFileVo shareFiles(ShareFilesDto shareFilesDto);

    List<FileListShareVo> getShareFileList();

    Result<Boolean> checkPassword(String shareCode);
}
