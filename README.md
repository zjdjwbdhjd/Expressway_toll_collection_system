# 高速公路收费管理系统

[![Java](https://img.shields.io/badge/Java-17+-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7.18-green.svg)](https://spring.io/projects/spring-boot)
[![MySQL](https://img.shields.io/badge/MySQL-8.0+-blue.svg)](https://www.mysql.com/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

一个基于Spring Boot的高速公路收费管理系统，提供完整的用户管理、车辆管理、收费记录、违法记录和申诉处理功能。

## 📋 目录

- [项目概述](#项目概述)
- [功能特性](#功能特性)
- [技术栈](#技术栈)
- [系统架构](#系统架构)
- [快速开始](#快速开始)
- [使用说明](#使用说明)
- [API文档](#api文档)
- [部署指南](#部署指南)
- [贡献指南](#贡献指南)
- [许可证](#许可证)

## 🎯 项目概述

高速公路收费管理系统是一个现代化的Web应用程序，旨在提升高速公路收费管理的效率和用户体验。系统采用前后端分离的设计理念，提供直观的用户界面和强大的后台管理功能。

### 主要目标

- **提高收费效率**：通过在线支付和自动化记录管理，减少人工干预
- **增强用户体验**：提供用户友好的界面和便捷的操作流程
- **加强数据管理**：通过集中化的数据管理，确保信息的准确性和及时性
- **支持决策分析**：通过实时监控和数据分析功能，帮助管理者做出更明智的决策

## ✨ 功能特性

### 👥 用户管理
- **用户注册与登录**：支持用户注册、登录和密码管理
- **角色权限控制**：支持普通用户和管理员两种角色
- **账户状态管理**：支持账户正常/冻结状态切换
- **个人信息管理**：用户可以管理个人基本信息和账户余额

### 🚗 车辆管理
- **车辆信息管理**：支持添加、编辑、删除车辆信息
- **多车型支持**：支持小型车、中型车、大型车、货车等车型
- **车辆状态管理**：支持车辆正常/禁用状态切换
- **车牌号管理**：支持车牌号的唯一性验证

### 🛣️ 通行记录管理
- **通行记录查询**：用户可以查看详细的通行记录
- **费用计算**：自动计算通行费用
- **在线支付**：支持多种支付方式
- **记录导出**：支持Excel格式的通行记录导出

### ⚖️ 违法记录管理
- **违法记录查询**：支持多种条件的违法记录查询
- **违法类型管理**：支持超速、超载、故意遮挡号牌等多种违法类型
- **罚款管理**：支持罚款金额计算和支付
- **申诉处理**：支持违法申诉的提交和处理

### 🏢 收费站管理
- **收费站信息管理**：支持收费站的增删改查操作
- **费率管理**：支持不同收费站的费率设置
- **状态监控**：支持收费站正常/维护中/关闭状态管理
- **地理位置管理**：支持收费站地理位置信息管理

### 📊 监控与统计
- **实时监控**：提供车流量和速度的实时监控
- **数据统计**：支持多维度数据统计和分析
- **报表生成**：支持各种统计报表的生成和导出
- **预警系统**：支持异常情况的预警和通知

### 🔐 申诉处理
- **申诉提交**：用户可以对违法记录进行申诉
- **证据上传**：支持申诉证据材料的上传
- **申诉审核**：管理员可以审核申诉并做出处理决定
- **申诉跟踪**：用户可以跟踪申诉的处理进度

## 🛠️ 技术栈

### 后端技术
- **Spring Boot 2.7.18** - 主框架
- **MyBatis-Plus 3.5.3** - ORM框架
- **MySQL 8.0+** - 数据库
- **Spring Security** - 安全框架
- **Apache POI 5.2.3** - Excel处理

### 前端技术
- **Thymeleaf** - 模板引擎
- **Bootstrap** - UI框架
- **jQuery** - JavaScript库
- **Chart.js** - 图表库

### 开发工具
- **Maven** - 构建工具
- **Java 17+** - 开发语言
- **IntelliJ IDEA** - 推荐IDE

## 🏗️ 系统架构

```
高速公路收费管理系统
├── 表现层 (Controller)
│   ├── 用户控制器
│   ├── 车辆控制器
│   ├── 通行记录控制器
│   ├── 违法记录控制器
│   ├── 收费站控制器
│   └── 监控控制器
├── 业务层 (Service)
│   ├── 用户服务
│   ├── 车辆服务
│   ├── 通行记录服务
│   ├── 违法记录服务
│   ├── 申诉服务
│   └── 监控服务
├── 数据访问层 (Mapper)
│   ├── 用户数据访问
│   ├── 车辆数据访问
│   ├── 通行记录数据访问
│   ├── 违法记录数据访问
│   └── 收费站数据访问
└── 数据库层 (MySQL)
    ├── 用户表
    ├── 车辆表
    ├── 通行记录表
    ├── 违法记录表
    ├── 申诉表
    └── 收费站表
```

## 🚀 快速开始

### 环境要求

- **Java**: JDK 17 或更高版本
- **MySQL**: 8.0 或更高版本
- **Maven**: 3.6+ 或使用项目自带的Maven Wrapper

### 安装步骤

1. **克隆项目**
   ```bash
   git clone https://github.com/zjdjwbdhjd/Expressway_toll_collection_system.git
   cd Expressway_toll_collection_system
   ```

2. **配置数据库**
   - 创建MySQL数据库
   - 修改 `src/main/resources/application.yml` 中的数据库连接信息
   ```yaml
   spring:
     datasource:
       url: jdbc:mysql://localhost:3306/highway?useUnicode=true&characterEncoding=utf8&serverTimezone=GMT%2B8&allowPublicKeyRetrieval=true&useSSL=false&createDatabaseIfNotExist=true
       username: root
       password: your-password
   ```

3. **运行项目**
   ```bash
   # 使用Maven Wrapper
   ./mvnw spring-boot:run
   
   # 或使用Maven
   mvn spring-boot:run
   ```

4. **访问应用**
   - 打开浏览器访问: `http://localhost:8080`
   - 默认管理员账户: `admin` / `admin123`

### 数据库初始化

项目会自动创建数据库表结构和初始数据，包括：
- 用户表 (users)
- 车辆表 (vehicles)
- 通行记录表 (passage_records)
- 违法记录表 (violations)
- 申诉表 (violation_appeals)
- 收费站表 (toll_stations)

## 📖 使用说明

### 管理员功能

1. **登录系统**
   - 访问 `http://localhost:8080/admin/login`
   - 使用管理员账户登录

2. **用户管理**
   - 查看所有用户信息
   - 管理用户状态（正常/冻结）
   - 重置用户密码

3. **车辆管理**
   - 查看所有车辆信息
   - 添加/编辑车辆信息
   - 管理车辆状态

4. **收费站管理**
   - 管理收费站信息
   - 设置收费标准
   - 监控收费站状态

5. **违法记录管理**
   - 查看所有违法记录
   - 处理用户申诉
   - 生成统计报表

6. **实时监控**
   - 查看实时车流量
   - 监控收费站状态
   - 查看系统统计信息

### 普通用户功能

1. **注册登录**
   - 注册新账户
   - 登录系统

2. **车辆管理**
   - 添加个人车辆
   - 管理车辆信息
   - 查看车辆状态

3. **通行记录**
   - 查看通行记录
   - 支付通行费用
   - 导出记录报表

4. **违法记录**
   - 查看违法记录
   - 支付罚款
   - 提交申诉

5. **账户管理**
   - 查看账户余额
   - 充值账户
   - 修改个人信息

## 📚 API文档

### 用户相关API

#### 用户登录
```
POST /login
Content-Type: application/x-www-form-urlencoded

username=admin&password=admin123
```

#### 用户注册
```
POST /register
Content-Type: application/x-www-form-urlencoded

username=newuser&password=123456&confirmPassword=123456
```

### 车辆相关API

#### 获取用户车辆列表
```
GET /user/vehicles
```

#### 添加车辆
```
POST /user/vehicles
Content-Type: application/x-www-form-urlencoded

plateNumber=京A12345&type=小型车
```

### 通行记录API

#### 获取通行记录
```
GET /user/records
```

#### 支付通行费用
```
POST /user/records/pay
Content-Type: application/x-www-form-urlencoded

recordId=1
```

### 违法记录API

#### 获取违法记录
```
GET /user/violations
```

#### 提交申诉
```
POST /user/violations/appeal
Content-Type: multipart/form-data

violationId=1&appealReason=申诉理由&files=证据文件
```

## 🚀 部署指南

### 开发环境部署

1. **使用IDE运行**
   - 在IntelliJ IDEA中打开项目
   - 配置运行环境
   - 直接运行 `AdemoApplication.java`

2. **使用Maven运行**
   ```bash
   mvn spring-boot:run
   ```

### 生产环境部署

1. **打包应用**
   ```bash
   mvn clean package
   ```

2. **运行JAR文件**
   ```bash
   java -jar target/ademo-0.0.1-SNAPSHOT.jar
   ```

3. **使用Docker部署** (可选)
   ```dockerfile
   FROM openjdk:17-jdk-slim
   COPY target/ademo-0.0.1-SNAPSHOT.jar app.jar
   EXPOSE 8080
   ENTRYPOINT ["java","-jar","/app.jar"]
   ```

### 配置说明

主要配置文件：`src/main/resources/application.yml`

```yaml
server:
  port: 8080

spring:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3306/highway?useUnicode=true&characterEncoding=utf8&serverTimezone=GMT%2B8&allowPublicKeyRetrieval=true&useSSL=false&createDatabaseIfNotExist=true
    username: root
    password: root
  
  sql:
    init:
      mode: always
      schema-locations: classpath:db/schema.sql
      data-locations: classpath:db/data.sql

mybatis-plus:
  mapper-locations: classpath:mapper/*.xml
  type-aliases-package: alien.learn.ademo.entity
```

## 🤝 贡献指南

我们欢迎所有形式的贡献！

### 贡献方式

1. **Fork 项目**
2. **创建特性分支** (`git checkout -b feature/AmazingFeature`)
3. **提交更改** (`git commit -m 'Add some AmazingFeature'`)
4. **推送到分支** (`git push origin feature/AmazingFeature`)
5. **创建 Pull Request**

### 开发规范

- 遵循Java编码规范
- 添加适当的注释和文档
- 确保代码通过所有测试
- 提交信息要清晰明了

### 问题反馈

如果你发现了bug或有功能建议，请通过以下方式反馈：

1. 在GitHub Issues中创建新issue
2. 详细描述问题或建议
3. 提供复现步骤（如果是bug）

### 相关资源

- 📖 **项目博客**: [高速公路收费管理系统开发笔记](https://blog.csdn.net/m0_74882984/article/details/144874156?spm=1001.2014.3001.5502) - 详细的项目开发过程和功能介绍
- 📚 **CSDN主页**: [https://blog.csdn.net/m0_74882984?type=blog](https://blog.csdn.net/m0_74882984?type=blog) - 更多技术文章和分享

## 📄 许可证

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情。

## 📞 联系方式

- **项目维护者**: zjdjwbdhjd
- **邮箱**: [2763194547@qq.com](mailto:2763194547@qq.com)
- **项目地址**: [https://github.com/zjdjwbdhjd/Expressway_toll_collection_system](https://github.com/zjdjwbdhjd/Expressway_toll_collection_system)
- **CSDN主页**: [https://blog.csdn.net/m0_74882984?type=blog](https://blog.csdn.net/m0_74882984?type=blog)
- **项目博客**: [高速公路收费管理系统开发笔记](https://blog.csdn.net/m0_74882984/article/details/144874156?spm=1001.2014.3001.5502)

## 🙏 致谢

感谢所有为这个项目做出贡献的开发者和用户！

---

如果这个项目对你有帮助，请给我们一个 ⭐️ Star！ 