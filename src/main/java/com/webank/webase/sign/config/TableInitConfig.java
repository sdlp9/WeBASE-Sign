/*
 * Copyright 2014-2021 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except
 * in compliance with the License. You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the License
 * is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express
 * or implied. See the License for the specific language governing permissions and limitations under
 * the License.
 */

package com.webank.webase.sign.config;

import com.webank.webase.sign.api.dao.UserDao;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.session.SqlSessionFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

@Data
@Slf4j
@Configuration
public class TableInitConfig implements InitializingBean {

    @Autowired
    private UserDao userDao;

    @Autowired
    private SqlSessionFactory sqlSessionFactory;

    @Override
    public void afterPropertiesSet() {
        String databaseId = sqlSessionFactory.getConfiguration().getDatabaseId();
        if ("dm".equals(databaseId)) {
            userDao.createTbUserDm();
        } else if ("mysql".equals(databaseId)) {
            userDao.createTbUserMysql();
        } else {
            throw new IllegalStateException("Unsupported databaseId=" + databaseId);
        }
        log.info("tb_user ready, databaseId={}", databaseId);
    }
}
