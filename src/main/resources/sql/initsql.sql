/*
 Navicat Premium Dump SQL

 Source Server         : 本机
 Source Server Type    : MySQL
 Source Server Version : 80044 (8.0.44)
 Source Host           : localhost:3306
 Source Schema         : easycloud

 Target Server Type    : MySQL
 Target Server Version : 80044 (8.0.44)
 File Encoding         : 65001

 Date: 23/04/2026 19:56:54
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for file_info
-- ----------------------------
DROP TABLE IF EXISTS `file_info`;
CREATE TABLE `file_info`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '所属用户 ID',
  `parent_id` bigint NOT NULL DEFAULT 0 COMMENT '父文件夹 ID, 0 表示根目录',
  `file_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '文件名 (含后缀)',
  `is_folder` tinyint NOT NULL COMMENT '是否为文件夹',
  `file_suffix` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '文件后缀，用于分类',
  `file_size` bigint NULL DEFAULT 0 COMMENT '文件大小 (字节)',
  `category` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '类型',
  `file_md5` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '文件内容 MD5 (文件夹为 null)',
  `file_path` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '物理存储路径/对象存储 Key (文件夹为 null)',
  `delete_flag` tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0正常, 1回收站, 2彻底删除',
  `delete_time` datetime NULL DEFAULT NULL COMMENT '进入回收站时间',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_parent`(`user_id` ASC, `parent_id` ASC, `delete_flag` ASC) USING BTREE,
  INDEX `idx_user_md5`(`user_id` ASC, `file_md5` ASC) USING BTREE,
  INDEX `idx_global_md5`(`file_md5` ASC, `delete_flag` ASC) USING BTREE,
  INDEX `idx_delete_time`(`delete_flag` ASC, `delete_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 62 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '文件元数据表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for file_type
-- ----------------------------
DROP TABLE IF EXISTS `file_type`;
CREATE TABLE `file_type`  (
  `suffix` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '文件后缀',
  `type` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '文件类型'
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for share
-- ----------------------------
DROP TABLE IF EXISTS `share`;
CREATE TABLE `share`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '分享发起者',
  `share_token` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '唯一分享标识（短链）',
  `share_group_id` bigint NULL DEFAULT NULL COMMENT '多文件分享的分组ID（主记录的 id）',
  `share_type` tinyint NULL DEFAULT NULL COMMENT '0公开分享 1密码分享',
  `share_password` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '四位访问密码（密码分享时有值）',
  `expire_time` datetime NULL DEFAULT NULL COMMENT '过期时间（null 表示永久有效）',
  `is_valid` tinyint NULL DEFAULT NULL COMMENT '是否有效 (1:有效, 0:用户取消/过期)',
  `created_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE,
  INDEX `idx_url`(`share_token` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 27 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '文件分享表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for share_item
-- ----------------------------
DROP TABLE IF EXISTS `share_item`;
CREATE TABLE `share_item`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `share_group_id` bigint NOT NULL COMMENT '关联的分享主表 ID',
  `file_id` bigint NOT NULL COMMENT '被分享的文件/文件夹 ID (关联 file_info.id)',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_share_group`(`share_group_id` ASC) USING BTREE,
  INDEX `idx_file_id`(`file_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '分享明细表 (分享包含的具体文件列表)' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for upload_chunk
-- ----------------------------
DROP TABLE IF EXISTS `upload_chunk`;
CREATE TABLE `upload_chunk`  (
  `upload_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'fileChunkInfoId\r\nupload_id',
  `part_number` int NOT NULL COMMENT '分片索引 (0, 1, 2...)',
  `etag` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '分片的ETag（类似签名）',
  `chunk_size` bigint NOT NULL COMMENT '分片大小',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '0上传中, 1完成',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE INDEX `uk_md5_index`(`upload_id` ASC, `part_number` ASC) USING BTREE,
  INDEX `idx_md5`(`upload_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '文件分片记录表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for upload_info
-- ----------------------------
DROP TABLE IF EXISTS `upload_info`;
CREATE TABLE `upload_info`  (
  `upload_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '上传id',
  `user_id` bigint NOT NULL COMMENT '用户id',
  `parent_id` bigint NULL DEFAULT NULL COMMENT '父文件夹id',
  `file_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '文件名',
  `file_md5` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `file_size` bigint NULL DEFAULT NULL,
  `is_chunk` tinyint NULL DEFAULT NULL,
  `total_chunks` int NULL DEFAULT NULL,
  `chunk_size` int NULL DEFAULT NULL,
  `object_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 's3协议,即:上传路径',
  `status` tinyint NULL DEFAULT NULL,
  PRIMARY KEY (`upload_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户名',
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '邮箱',
  `avatar` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '头像url',
  `role` tinyint NULL DEFAULT 0 COMMENT '0普通用户 1管理员',
  `space_total` bigint NULL DEFAULT 10737418240 COMMENT '总空间，默认10GB',
  `space_used` bigint NULL DEFAULT 0 COMMENT '已使用空间',
  `status` tinyint NULL DEFAULT 0 COMMENT '0正常 1禁用',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `last_login_time` datetime NULL DEFAULT NULL COMMENT '最后登录时间',
  `last_login_ip` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '最后登录ip',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

SET FOREIGN_KEY_CHECKS = 1;



-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, 'admin', '123456', 'xxxxxxxxx@163.com', NULL, 0, 10737418240, 596601, 1, '2026-03-04 23:13:49', '2026-04-17 23:53:25', '2026-04-17 22:15:02', '127.0.0.1');

SET FOREIGN_KEY_CHECKS = 1;
