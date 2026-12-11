/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.commons.jelly.tags.sql;

import org.apache.commons.jelly.JellyTagException;
import org.apache.commons.jelly.TagSupport;
import org.apache.commons.jelly.XMLOutput;

/**
 * <p>Tag handler for &lt;Driver&gt; in JSTL, used to create
 * a simple DataSource for prototyping.</p>
 */
public class DriverTag extends TagSupport {

    /**
     * Constructs a new {@code DriverTag} instance.
     */
    public DriverTag() {
    }

    private static final String DRIVER_CLASS_NAME =
        "javax.servlet.jsp.jstl.sql.driver";
    private static final String JDBC_URL = "javax.servlet.jsp.jstl.sql.jdbcURL";
    private static final String USER_NAME = "javax.servlet.jsp.jstl.sql.userName";
    private static final String PASSWORD = "javax.servlet.jsp.jstl.sql.password";

    private String driverClassName;
    private String jdbcURL;
    private String scope = "page";
    private String userName;
    private String var;

    @Override
    public void doTag(final XMLOutput output) throws JellyTagException {
        final DataSourceWrapper ds = new DataSourceWrapper();
        try {
            ds.setDriverClassName(getDriverClassName());
        }
        catch (final Exception e) {
            throw new JellyTagException("Invalid driver class name: " + e.getMessage());
        }
        ds.setJdbcURL(getJdbcURL());
        ds.setUserName(getUserName());
        ds.setPassword(getPassword());
        context.setVariable(var, ds);
    }

    private String getDriverClassName() {
        if (driverClassName != null) {
            return driverClassName;
        }
        return getInitParameter(DRIVER_CLASS_NAME);
    }

    /**
     * Gets the init parameter.
     *
     * @param key the key.
     * @return the init parameter.
     */
    protected String getInitParameter(final String key) {
        return "";
    }

    private String getJdbcURL() {
        if (jdbcURL != null) {
            return jdbcURL;
        }
        return getInitParameter(JDBC_URL);
    }

    private String getPassword() {
        return getInitParameter(PASSWORD);
    }

    private String getUserName() {
        if (userName != null) {
            return userName;
        }
        return getInitParameter(USER_NAME);
    }

    /**
     * Sets the driver.
     *
     * @param driverClassName the driver.
     */
    public void setDriver(final String driverClassName) {
        this.driverClassName = driverClassName;
    }

    /**
     * Sets the JDBC URL.
     *
     * @param jdbcURL the JDBC URL.
     */
    public void setJdbcURL(final String jdbcURL) {
        this.jdbcURL = jdbcURL;
    }

    /**
     * Sets the scope of the variable to hold the
     * result.
     *
     * @param scopeName the scope of the variable to hold the result.
     */
    public void setScope(final String scopeName) {
        this.scope = scopeName;
    }

    /**
     * Sets the user name.
     *
     * @param userName the user name.
     */
    public void setUserName(final String userName) {
        this.userName = userName;
    }

    /**
     * Sets the var.
     *
     * @param var the var.
     */
    public void setVar(final String var) {
        this.var = var;
    }
}
