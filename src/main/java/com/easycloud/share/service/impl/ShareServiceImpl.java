package com.easycloud.share.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.easycloud.common.context.UserContext;
import com.easycloud.common.result.BusinessException;
import com.easycloud.common.result.Result;
import com.easycloud.common.result.ReturnCode;
import com.easycloud.common.utils.ShareTokenGenerator;
import com.easycloud.file.mapper.FileInfoMapper;
import com.easycloud.file.model.entity.FileInfoPo;
import com.easycloud.share.mapper.ShareItemMapper;
import com.easycloud.share.mapper.ShareMapper;
import com.easycloud.share.model.dto.GetSharFileDto;
import com.easycloud.share.model.dto.ShareFilesDto;
import com.easycloud.share.model.entity.ShareItemPo;
import com.easycloud.share.model.entity.SharePo;
import com.easycloud.share.model.vo.FileListShareVo;
import com.easycloud.share.model.vo.ShareDataVo;
import com.easycloud.share.model.vo.ShareFileVo;
import com.easycloud.share.service.ShareService;

import com.easycloud.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ShareServiceImpl implements ShareService {
    private final ShareMapper shareMapper;
    private final ShareItemMapper shareItemMapper;
    private final FileInfoMapper fileInfoMapper;
    private final UserMapper userMapper;

    @Value("${share.base_url}")
    private String BaseURL;


    @Override
    @Transactional
    public ShareFileVo shareFiles(ShareFilesDto shareFilesDto) {
        Long userId = UserContext.getUserId();

        //创建分享组
        SharePo sharePo = new SharePo();
        String token = ShareTokenGenerator.generateToken();

        sharePo.setUserId(userId)
                .setShareToken(token)
                .setSharePassword(shareFilesDto.getSharePassword() == null || shareFilesDto.getSharePassword().isEmpty() ? null : shareFilesDto.getSharePassword())
                .setExpireTime(shareFilesDto.getExpireTime() == null ? null : shareFilesDto.getExpireTime())
                .setShareType(shareFilesDto.getShareType() == null ? null : shareFilesDto.getShareType())
                .setIsValid(1)
                .setCreatedTime(LocalDateTime.now())
                .setUpdatedTime(LocalDateTime.now());

        shareMapper.insert(sharePo);

        Long groupId = sharePo.getId();

        sharePo.setShareGroupId(groupId);
        shareMapper.updateById(sharePo);

        List<Long> fileIdList = shareFilesDto.getFileIdList();
        List<ShareItemPo> shareItemPoList = new ArrayList<>();

        for (Long fileInfoId : fileIdList) {
            ShareItemPo shareItemPo = new ShareItemPo();
            shareItemPo.setShareGroupId(groupId)
                    .setFileId(fileInfoId);
            shareItemPoList.add(shareItemPo);
        }

        shareItemMapper.insert(shareItemPoList);

        //返回完整短链
        return new ShareFileVo(BaseURL + "/shareParse/" + token);
    }

    @Override
    public List<FileListShareVo> getShareFileList() {
        Long userId = UserContext.getUserId();


        List<SharePo> sharePoList = shareMapper.selectList(new QueryWrapper<SharePo>()
                .eq("user_id", userId)
                .eq("is_valid", 1));
        List<FileListShareVo> list = new ArrayList<>();

        for (SharePo sharePo : sharePoList) {
            Long shareGroupId = sharePo.getShareGroupId();
            List<ShareItemPo> shareItemPoList = shareItemMapper.selectList(new QueryWrapper<ShareItemPo>()
                    .eq("share_group_id", shareGroupId));


            for (ShareItemPo shareItemPo : shareItemPoList) {
                Long fileId = shareItemPo.getFileId();
                FileInfoPo fileInfoPo = fileInfoMapper.selectById(fileId);
                FileListShareVo fileListShareVo =
                        FileListShareVo.builder().
                                fileSize(fileInfoPo.getFileSize())
                                .shareUrl(BaseURL + "/shareParse/" +  sharePo.getShareToken())
                                .fileName(fileInfoPo.getFileName())
                                .shareType((byte) (sharePo.getSharePassword() == null || sharePo.getSharePassword().isEmpty() ? 0 : 1))
                                .id(fileInfoPo.getId())
                                .sharePassword(sharePo.getSharePassword())
                                .createdTime(sharePo.getCreatedTime())
                                .expireTime(sharePo.getExpireTime())
                                .build();

                list.add(fileListShareVo);
            }
        }

        return list;
    }

    @Override
    public Result<Boolean> checkPassword(String shareCode) {
        SharePo sharePo = shareMapper.selectOne(new QueryWrapper<SharePo>().eq("share_token", shareCode));

        if(sharePo.getShareType() == 0){
            return Result.success(Boolean.FALSE);

        } else {
            return Result.success(Boolean.TRUE);
        }
    }


    @Override
    public ShareDataVo getShareData(GetSharFileDto getSharFileDto) {
        //从链接解析出分享信息
        String token = getSharFileDto.getShareCode();

        ShareDataVo res = new ShareDataVo();

        SharePo sharePo = shareMapper.selectOne(new QueryWrapper<SharePo>()
                .eq("share_token", token));

        String password = getSharFileDto.getPassword();

        //判断密码
        if(sharePo.getShareType() == 1 && !password.equals(sharePo.getSharePassword())){
            throw new BusinessException(ReturnCode.RC3000);
        }

        //设置基本数据
        res.setShareGroupId(sharePo.getShareGroupId());
        res.setSharer(userMapper.getById(sharePo.getUserId()).getUsername());
        res.setShareTime(sharePo.getCreatedTime());
        res.setExpireTime(sharePo.getExpireTime());

        //设置文件列表
        List<ShareDataVo.ShareDataFile> files = new ArrayList<>();
        Long shareGroupId = sharePo.getShareGroupId();
        List<ShareItemPo> shareItemPoList = shareItemMapper.selectList(new QueryWrapper<ShareItemPo>()
                .eq("share_group_id", shareGroupId));

        for (ShareItemPo shareItemPo : shareItemPoList) {
            Long fileId = shareItemPo.getFileId();
            List<FileInfoPo> fileInfoPos = fileInfoMapper.selectList(new QueryWrapper<FileInfoPo>().eq("id", fileId));
            for (FileInfoPo fileInfoPo : fileInfoPos) {
                ShareDataVo.ShareDataFile temp = new ShareDataVo.ShareDataFile();
                temp.setId(fileId);
                temp.setFileName(fileInfoPo.getFileName());
                temp.setFilePath(fileInfoPo.getFilePath());
                temp.setFileSize(fileInfoPo.getFileSize());
                temp.setCategory(fileInfoPo.getCategory());
                temp.setDeleteFlag(fileInfoPo.getDeleteFlag());
                temp.setUpdatedTime(fileInfoPo.getUpdatedAt());

                files.add(temp);
            }
        }

        res.setFiles(files);

        return res;
    }


}
