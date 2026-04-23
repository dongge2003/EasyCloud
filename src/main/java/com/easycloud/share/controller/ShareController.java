package com.easycloud.share.controller;


import com.easycloud.common.result.Result;
import com.easycloud.share.model.dto.GetSharFileDto;
import com.easycloud.share.model.dto.ShareFilesDto;
import com.easycloud.share.model.vo.FileListShareVo;
import com.easycloud.share.model.vo.ShareDataVo;
import com.easycloud.share.model.vo.ShareFileVo;
import com.easycloud.share.service.ShareService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/share")
@RequiredArgsConstructor
@Tag(name = "分享接口")
public class ShareController {
    private final ShareService shareService;

    @PostMapping("/files")
    public Result<ShareFileVo> shareFiles(@RequestBody ShareFilesDto shareFilesDto) {
        log.info("分享文件 {}", shareFilesDto);

        ShareFileVo shareFileVo = shareService.shareFiles(shareFilesDto);

        return Result.success(shareFileVo);
    }

    @GetMapping("/list")
    public Result<List<FileListShareVo>> getShareFileList() {
        log.info("获取分享文件列表");

        List<FileListShareVo> list = shareService.getShareFileList();

        return Result.success(list);
    }



    @GetMapping("/checkPassword")
    public Result<Boolean> checkPassword(@RequestParam String shareCode) {
        log.info("检查密码,链接是 {}", shareCode);

        return shareService.checkPassword(shareCode);

    }

    @PostMapping("/get")
    public Result<ShareDataVo> get(@RequestBody GetSharFileDto getSharFileDto) {
        log.info("获取分享文件,链接是 {}", getSharFileDto);

        ShareDataVo res = shareService.getShareData(getSharFileDto);

        return Result.success(res);
    }


}
