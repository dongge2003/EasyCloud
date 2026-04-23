package com.easycloud.file.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FileListVo {
    //        {
//            "id": 95,
//                "fileName":"111",
//                "isFolder":1,
//                "parentId":0,
//                "filePath":"",
//                "fileSize":0,
//                "category":null,
//                "deleteFlag":0,
//                "updatedTime":"2026-03-04 23:46:08"
//        }
//    {
//        "id": 94,
//            "fileName": "PixPin_2026-01-17_18-48-28.png",
//            "isFolder": 0,
//            "parentId": 0,
//            "filePath": "56/567d3abbe2ef6f8ec4f26fa2301b5b19.png",
//            "fileSize": 1047666,
//            "category": "image",
//            "deleteFlag": 1,
//            "updatedTime": "2026-03-04 23:46:07"
//    },


    private Long id;
    private String fileName;
    private Long isFolder;
    private Long parentId;
    private String filePath;
    private Long fileSize;
    private String category;
    private Byte deleteFlag;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedTime;

}
