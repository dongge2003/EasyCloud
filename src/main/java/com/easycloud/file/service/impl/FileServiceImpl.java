package com.easycloud.file.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.easycloud.common.context.UserContext;
import com.easycloud.common.result.BusinessException;
import com.easycloud.common.result.ReturnCode;
import com.easycloud.common.utils.FileUtils;
import com.easycloud.file.mapper.FileInfoMapper;
import com.easycloud.file.model.dto.CreateFolderDto;
import com.easycloud.file.model.dto.RenameFileDto;
import com.easycloud.file.model.dto.UnzipDto;
import com.easycloud.file.model.entity.FileInfoPo;
import com.easycloud.file.model.vo.BreadcrumbVo;
import com.easycloud.file.model.vo.FIleListDeleteVo;
import com.easycloud.file.model.vo.FileListVo;
import com.easycloud.file.service.FileService;
import com.easycloud.share.mapper.ShareItemMapper;
import com.easycloud.share.mapper.ShareMapper;
import com.easycloud.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static com.easycloud.common.constant.RedisKeys.FILE_LIST_KEY_PREFIX;


@Slf4j
@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {
    private final FileInfoMapper fileInfoMapper;
    private final StringRedisTemplate redisTemplate;


    @Value("${storage.recycle_time}")
    private Long RECYCLE_TIME;



    @Override
    public List<FileListVo> getFileList(Long parentId) {


        Long userId = UserContext.getUserId();
        List<FileListVo> list = new ArrayList<>();

        String key = FILE_LIST_KEY_PREFIX + userId + ":" + parentId;

        String json = redisTemplate.opsForValue().get(key);
        if (json != null) {
            List<FileListVo> cacheList = JSON.parseArray(json, FileListVo.class);
            return cacheList;
        }

        // 获取用户文件列表
        List<FileInfoPo> fileInfoPos = fileInfoMapper.selectList(new QueryWrapper<FileInfoPo>()
                .eq("user_id", userId)
                .eq("parent_id", parentId));


        if (fileInfoPos.isEmpty()) {
            return list;
        }

        for (FileInfoPo po : fileInfoPos) {
            FileListVo vo = new FileListVo();
            BeanUtils.copyProperties(po, vo); // 注意顺序：源对象在前，目标对象在后
            list.add(vo);
        }

        //添加到redis
        String jsonString = JSON.toJSONString(list);
        redisTemplate.opsForValue().set(key,jsonString);

        return list;
    }


    @Override
    public List<BreadcrumbVo> getBreadcrumb(Long parentId) {
        Long userId = UserContext.getUserId();
        List<BreadcrumbVo> list = new ArrayList<>();

        // 根目录
        BreadcrumbVo root = new BreadcrumbVo();
        root.setId(0L);
        root.setName("所有空间");
        list.add(root);

        // 当前文件夹是根目录
        if (parentId == 0) return list;

        // 从当前文件夹向上查父级
        List<BreadcrumbVo> tempList = new ArrayList<>();
        Long currentId = parentId;
        while (currentId != null && currentId != 0) {
            FileInfoPo uf = fileInfoMapper.selectOne(new QueryWrapper<FileInfoPo>()
                    .eq("id", currentId)
                    .eq("user_id", userId));

            if (uf == null) break; // 找不到就退出
            BreadcrumbVo vo = new BreadcrumbVo();
            vo.setId(uf.getId());
            vo.setName(uf.getFileName());
            tempList.add(vo);
            currentId = uf.getParentId(); // 上一级
        }

        // 翻转顺序，从根目录到当前文件夹
        Collections.reverse(tempList);
        list.addAll(tempList);

        return list;
    }

    @Override
    @Transactional
    public Long createFolder(CreateFolderDto createFolderDto) {
        Long userId = UserContext.getUserId();
        Long parentId = createFolderDto.getParentId();
        String folderName = createFolderDto.getFolderName();

        deleteRedisCache(userId);

        //检查同级是否有同名文件夹
        FileInfoPo exit = fileInfoMapper.selectOne(new QueryWrapper<FileInfoPo>()
                .eq("user_id", userId)
                .eq("parent_id", parentId)
                .eq("file_name", folderName)
                .eq("is_folder", (byte) 1));

        if (!(exit == null)) {
            throw new BusinessException("不能在目录下创建相同文件夹");
        }

        // 构造 UserFilePo
        FileInfoPo fileInfoPo = new FileInfoPo();
        fileInfoPo.setUserId(userId);
        fileInfoPo.setParentId(parentId);
        fileInfoPo.setFileName(folderName);
        fileInfoPo.setIsFolder(1L);
        fileInfoPo.setDeleteFlag((byte) 0);
        fileInfoPo.setUpdatedAt(LocalDateTime.now());

        fileInfoMapper.insert(fileInfoPo);

        // 返回新建文件夹ID
        return fileInfoPo.getId();
    }

    @Override
    public void renameFile(RenameFileDto renameFileDto) {
        Long userId = UserContext.getUserId();
        Long id = renameFileDto.getId();
        String newName = renameFileDto.getNewName();

        deleteRedisCache(userId);

        FileInfoPo fileInfoPo = fileInfoMapper.selectOne(new QueryWrapper<FileInfoPo>()
                .eq("id", id));

        if (fileInfoPo == null) {
            throw new RuntimeException("文件不存在");
        }
        if (fileInfoPo.getIsFolder() == 1) {
            throw new BusinessException(ReturnCode.RC2001);
        }

        //同级目录下已存在同名文件
        FileInfoPo exit = fileInfoMapper.selectOne(new QueryWrapper<FileInfoPo>()
                .eq("user_id", userId)
                .eq("parent_id", fileInfoPo.getParentId())
                .eq("file_name", newName));

        if (!(exit == null)) {
            throw new BusinessException("存在同名的文件");
        }


        fileInfoPo.setFileName(newName);

        // 更新数据库
        fileInfoMapper.updateById(fileInfoPo);
    }

    @Override
    public void deleteFile(Long id) {
        Long userId = UserContext.getUserId();
        deleteRedisCache(userId);

        FileInfoPo fileInfoPo = fileInfoMapper.selectOne(new QueryWrapper<FileInfoPo>()
                .eq("id", id));

        fileInfoPo.setDeleteFlag((byte) 1);
        fileInfoPo.setUpdatedAt(LocalDateTime.now());
        fileInfoPo.setDeleteTime(LocalDateTime.now().plusDays(RECYCLE_TIME));

        fileInfoMapper.updateById(fileInfoPo);
    }

    @Override
    public List<FileListVo> searchFile(String keywords) {
        Long userId = UserContext.getUserId();
        List<FileListVo> list = new ArrayList<>();
        if(keywords == null && keywords.isEmpty()){
            return list;
        }

        List<FileInfoPo> fileInfoPos = fileInfoMapper.selectList(new QueryWrapper<FileInfoPo>()
                .eq("user_id", userId)
                .like("file_name", keywords));

        if (fileInfoPos.isEmpty()) {
            return list;
        }

        for (FileInfoPo fileInfoPo : fileInfoPos) {
            FileListVo vo = new FileListVo();
            BeanUtils.copyProperties(fileInfoPo, vo);
            list.add(vo);
        }

        return list;
    }



    @Override
    public void restoreFile(Long id) {
        Long userId = UserContext.getUserId();
        deleteRedisCache(userId);

        FileInfoPo fileInfoPo = fileInfoMapper.selectOne(new QueryWrapper<FileInfoPo>()
                .eq("id", id));
        fileInfoPo.setDeleteFlag((byte) 0);
        fileInfoPo.setUpdatedAt(LocalDateTime.now());
        fileInfoMapper.updateById(fileInfoPo);
    }

    //todo 解压文件夹
    @Override
    public void unzipFile(UnzipDto unzipDto) throws Exception {

    }

    @Override
    public List<FileListVo> getFileListByType(String type) {
        Long userId = UserContext.getUserId();
        List<FileListVo> list = new ArrayList<>();

        // 获取用户文件列表
        List<FileInfoPo> fileInfoPos = fileInfoMapper.selectList(new QueryWrapper<FileInfoPo>()
                .eq("user_id", userId)
                .eq("category", type));

        if (fileInfoPos.isEmpty()) {
            return list;
        }

        for (FileInfoPo fileInfoPo : fileInfoPos) {
            FileListVo vo = new FileListVo();
            BeanUtils.copyProperties(fileInfoPo, vo);
            list.add(vo);
        }

        return list;
    }

    @Override
    public List<FIleListDeleteVo> getAllDeletedFiles() {
        Long userId = UserContext.getUserId();

        List<FileInfoPo> fileInfoPos = fileInfoMapper.selectList(new QueryWrapper<FileInfoPo>()
                .eq("user_id", userId)
                .eq("delete_flag", 1));

        List<FIleListDeleteVo> list = new ArrayList<>();


        for (FileInfoPo fileInfoPo : fileInfoPos) {
            FIleListDeleteVo vo = new FIleListDeleteVo();
            BeanUtils.copyProperties(fileInfoPo, vo);
            Long parentId = fileInfoPo.getParentId();
            if(parentId == 0L){
                vo.setParentPath("所用空间");
                vo.setParentId(0L);
            } else {
                FileInfoPo parentFileInfoPo = fileInfoMapper.selectOne(new QueryWrapper<FileInfoPo>().eq("id", parentId));
                vo.setParentId(parentFileInfoPo.getId());
                vo.setParentPath(parentFileInfoPo.getFilePath());
                vo.setParentPath(parentFileInfoPo.getFileName());
            }
            vo.setFileSize(fileInfoPo.getFileSize());
            vo.setDeleteTime(fileInfoPo.getDeleteTime());
            vo.setUpdatedTime(fileInfoPo.getUpdatedAt());

            list.add(vo);
        }

        BeanUtils.copyProperties(fileInfoPos, list);


        return list;
    }

    private void deleteRedisCache(Long userId){
        // 匹配该用户所有 cache:file:list:1:*
        String pattern = FILE_LIST_KEY_PREFIX + userId + ":*";
        Set<String> keys = redisTemplate.keys(pattern);
        System.out.println(keys);
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }


}
