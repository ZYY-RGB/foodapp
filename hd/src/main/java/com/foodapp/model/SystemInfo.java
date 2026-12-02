package com.foodapp.model;

import lombok.Data;
import java.util.Date;

/**
 * 系统信息实体类
 */
@Data
public class SystemInfo {
    private String version;
    private String serverName;
    private Long totalMemory;
    private Long usedMemory;
    private Long freeMemory;
    private Integer cpuUsage;
    private String osName;
    private String osVersion;
    private String javaVersion;
    private Date startTime;
    private Long uptime;
    private Integer activeThreads;
    private String databaseVersion;
    private Long diskTotal;
    private Long diskUsed;
    private Long diskFree;
}
