# 签名服务
[![PRs Welcome](https://img.shields.io/badge/PRs-welcome-brightgreen.svg?style=flat-square)](https://webasedoc.readthedocs.io/zh_CN/latest/docs/WeBASE/CONTRIBUTING.html)
[![CodeFactor](https://www.codefactor.io/repository/github/webankblockchain/webase-sign/badge)](https://www.codefactor.io/repository/github/webankblockchain/webase-sign)
[![Code Lines](https://tokei.rs/b1/github/WeBankBlockchain/WeBASE-Sign?category=code)](https://github.com/WeBankBlockchain/WeBASE-Sign)
[![license](http://img.shields.io/badge/license-Apache%20v2-blue.svg)](http://www.apache.org/licenses/)
[![GitHub (pre-)release](https://img.shields.io/github/release/WeBankBlockchain/WeBASE-Sign/all.svg)](https://github.com/WeBankBlockchain/WeBASE-Sign/releases)

## 简介
本工程为签名服务子系统。功能：管理公私钥、对数据进行签名。 详细介绍请查看[WeBASE-Sign在线文档](https://webasedoc.readthedocs.io/zh_CN/latest/docs/WeBASE-Sign/index.html)

## 数据库配置

在 `conf/application.yml` 的 `spring.datasource` 下配置数据库。省略 `db-type` 时默认使用 MySQL，设为 `dm` 时使用达梦 DM8。MyBatis 根据实际 JDBC 连接选择 SQL。达梦启动日志中应出现 `MyBatis databaseId=dm`，表初始化成功后会出现 `tb_user ready, databaseId=dm`。以下是签名服务的达梦配置示例。

```yaml
spring:
  datasource:
    db-type: dm
    url: jdbc:dm://127.0.0.1:5236
    username: WEBASE_SIGN
    password: ${WEBASE_DB_PWD}
```

旧版配置升级到 Spring Boot 2.7 时，签名服务默认使用 `ant_path_matcher` 以兼容 Springfox 2.8。若已显式配置 `spring.mvc.pathmatch.matching-strategy`，请将其设为 `ant_path_matcher`。访问前缀优先使用 `server.servlet.context-path`，其次使用旧版 `server.context-path`，均未配置时默认为 `/WeBASE-Sign`。可用 `curl -fsS http://127.0.0.1:5004/WeBASE-Sign/version` 检查默认地址。

升级前备份 `conf`。更新配套的 `apps`、`lib`。签名服务从 JAR 内的 `mybatis/UserDao.xml` 加载 SQL。旧版 `conf/mapper/UserDao.xml` 和 `mybatis.mapper-locations` 不再生效，无需手工同步 XML。保留原有的 `constant.aesKey` 和 `constant.aesPattern`。移除旧的 `database` 配置段、`spring.datasource.driver-class-name` 和 `mybatis.configuration.database-id`。也可保留模板默认值，通过以下环境变量配置普通部署和 Docker。直接填写 `url` 时，连接地址、端口和库名以该 URL 为准。

| 环境变量 | 用途 |
| --- | --- |
| WEBASE_DB_TYPE | `mysql` 或 `dm`，默认 `mysql` |
| WEBASE_DB_IP | 数据库地址，默认 127.0.0.1 |
| WEBASE_DB_PORT | MySQL 默认 3306，达梦默认 5236 |
| WEBASE_DB_UNAME、WEBASE_DB_PWD | 数据库用户名和密码 |
| WEBASE_DB_NAME | 仅 MySQL 使用，默认 webasesign |

达梦使用签名服务专用用户的默认模式，开启 MySQL 兼容模式（`COMPATIBLE_MODE=4`），保留字符串大小写。首次启动需有建表权限。签名服务与节点管理服务各自有一张结构不同的 `tb_user`，请使用独立模式。

启动后，用签名服务的达梦用户执行以下只读检查。返回 `OK` 表示当前模式包含签名表所需的 11 个字段。

```sql
SELECT CASE WHEN COUNT(*) = 11 THEN 'OK' ELSE 'CHECK TB_USER' END AS check_result
FROM user_tab_columns
WHERE table_name = 'TB_USER'
  AND column_name IN ('USER_ID', 'SIGN_USER_ID', 'APP_ID', 'ADDRESS', 'PUBLIC_KEY',
                      'PRIVATE_KEY', 'DESCRIPTION', 'ENCRYPT_TYPE', 'GMT_CREATE',
                      'GMT_MODIFY', 'STATUS');
```

切换数据库不会迁移原有签名用户。已有数据时，请先备份并迁移签名库，保持原有加密配置。上线前在目标环境用测试账户验证创建、分页查询、签名、停用及重启后状态，确认原有账户仍可正常签名。

## 贡献说明
请阅读我们的贡献文档，了解如何贡献代码，并提交你的贡献。

希望在您的参与下，WeBASE会越来越好！

## 社区
联系我们：webase@webank.com
