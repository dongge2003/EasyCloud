package com.easycloud.common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "filetype")
public class FileCategoryProperties {
   private String[] image;
   private String[] video;
   private String[] document;
   private String[] compressed;
   private String[] audio;
   private String[] other;
}
