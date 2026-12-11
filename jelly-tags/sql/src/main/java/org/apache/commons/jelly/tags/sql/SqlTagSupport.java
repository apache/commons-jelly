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

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.jsp.jstl.sql.SQLExecutionTag;
import javax.sql.DataSource;

import org.apache.commons.jelly.JellyTagException;
import org.apache.commons.jelly.TagSupport;
import org.apache.commons.jelly.tags.Resources;

/**
 * <p>Abstract classs for any SQL related tag in JSTL.

 */

public abstract class SqlTagSupport extends TagSupport implements SQLExecutionTag {

    /**
     * The context variable name used to expose the result.
     */
    protected String var;
    /**
     * The scope of the exported result variable.
     */
    protected String scope = "page";

    /*
     * The following properties take expression values, so the
     * setter methods are implemented by the expression type
     * specific subclasses.
     */
    /**
     * The configured data source or data source name.
     */
    protected Object rawDataSource;
    /**
     * Whether a data source was explicitly configured.
     */
    protected boolean dataSourceSpecified;
    /**
     * The SQL statement to execute.
     */
    protected String sql;

    /*
     * Instance variables that are not for attributes
     */
    private List parameters;
    /**
     * Whether this statement belongs to an enclosing transaction.
     */
    protected boolean isPartOfTransaction;

    /**
     * Constructs a new {@code SqlTagSupport} instance.
     */
    public SqlTagSupport() {
		super.setEscapeText(false);
    }

    /**
     * Called by nested parameter elements to add PreparedStatement
     * parameter values.
     */
    @Override
    public void addSQLParameter(final Object o) {
        if (parameters == null) {
            parameters = new ArrayList();
        }
        parameters.add(o);
    }

    /**
     * Clears the SQL statement parameters.
     */
    protected void clearParameters() {
        parameters = null;
    }

    /**
     * Gets the connection.
     *
     * @return the connection.
     * @throws JellyTagException if the requested connection cannot be obtained.
     * @throws SQLException if the database operation fails.
     */
    protected Connection getConnection() throws JellyTagException, SQLException {
        // Fix: Add all other mechanisms
        Connection conn = null;
        isPartOfTransaction = false;

        final TransactionTag parent =
            (TransactionTag) findAncestorWithClass(TransactionTag.class);
        if (parent != null) {
            if (dataSourceSpecified) {
                throw new JellyTagException(Resources.getMessage("ERROR_NESTED_DATASOURCE"));
            }
            conn = parent.getSharedConnection();
            isPartOfTransaction = true;
        }
        else {
            if (rawDataSource == null && dataSourceSpecified) {
                throw new JellyTagException(Resources.getMessage("SQL_DATASOURCE_NULL"));
            }
            final DataSource dataSource = DataSourceUtil.getDataSource(rawDataSource, context);
            try {
                conn = dataSource.getConnection();
            }
            catch (final Exception ex) {
                throw new JellyTagException(
                    Resources.getMessage("DATASOURCE_INVALID", ex.getMessage()));
            }
        }

        return conn;
    }

    /**
     * Tests whether any SQL parameters have been supplied.
     *
     * @return true if there are SQL parameters
     */
    protected boolean hasParameters() {
        return parameters != null && parameters.size() > 0;
    }

    /**
     * Sets the SQL DataSource. DataSource can be
     * a String or a DataSource object.
     *
     * @param dataSource the SQL DataSource.
     */
    public void setDataSource(final Object dataSource) {
        this.rawDataSource = dataSource;
        this.dataSourceSpecified = true;
    }

    /**
     * Sets the parameters.
     *
     * @param ps the parameters.
     * @throws SQLException if the database operation fails.
     */
    protected void setParameters(final PreparedStatement ps)
        throws SQLException {
        if (parameters != null) {
            for (int i = 0; i < parameters.size(); i++) {
                // The first parameter has index 1
                ps.setObject(i + 1, parameters.get(i));
            }
        }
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
     * Sets the SQL statement to use for the
     * query. The statement may contain parameter markers
     * (question marks, ?). If so, the parameter values must
     * be set using nested value elements.
     *
     * @param sql the SQL statement to use for the query.
     */
    public void setSql(final String sql) {
        this.sql = sql;
    }

    /**
     * Sets the name of the variable to hold the
     * result.
     *
     * @param var the name of the variable to hold the result.
     */
    public void setVar(final String var) {
        this.var = var;
    }
}
