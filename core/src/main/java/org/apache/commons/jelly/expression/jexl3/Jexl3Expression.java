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

package org.apache.commons.jelly.expression.jexl3;

import java.lang.reflect.InvocationTargetException;

import org.apache.commons.jelly.JellyContext;
import org.apache.commons.jelly.expression.ExpressionSupport;
import org.apache.commons.jexl3.JexlContext;
import org.apache.commons.jexl3.JexlException;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

final class JellyJexl3Context implements JexlContext {

    private final JellyContext context;

    JellyJexl3Context(final JellyContext context) {
        this.context = context;
    }

    @Override
    public Object get(final String name) {
        return context.getVariable(name);
    }

    @Override
    public boolean has(final String name) {
        return context.getVariable(name) != null;
    }

    @Override
    public void set(final String name, final Object value) {
        context.setVariable(name, value);
    }
}

/**
 * Represents a <a href="https://commons.apache.org/jexl/">Jexl 3</a>
 * expression which fully supports the Expression Language in JSTL and JSP
 * along with some extra features like object method invocation.
 */

public class Jexl3Expression extends ExpressionSupport {

    /** The Log to which logging calls will be made. */
    private static final Log log = LogFactory.getLog(Jexl3Expression.class);

    /** The Jexl expression object */
    private final org.apache.commons.jexl3.JexlExpression expression;

    /**
     * Constructs a new {@code Jexl3Expression} instance.
     *
     * @param expression the expression to evaluate.
     */
    public Jexl3Expression(final org.apache.commons.jexl3.JexlExpression expression) {
        this.expression = expression;
    }

    @Override
    public Object evaluate(final JellyContext context) {
        try {
            final JexlContext jexlContext = new JellyJexl3Context( context );
            if (log.isDebugEnabled()) {
                log.debug("Evaluating EL: " + expression.getSourceText());
            }
            final Object value = expression.evaluate(jexlContext);

            if (log.isDebugEnabled()) {
                log.debug("value of expression: " + value);
            }

            return value;
        }
        catch (final Exception e) {
        	if (context.isSuppressExpressionExceptions()) {
	            log.warn("Caught exception evaluating: " + expression + ". Reason: " + e, e);
	            return null;
        	}
            if (e instanceof JexlException) {
                // Unwrap the cause of a failed method call or property access, like JEXL 2 did.
                Throwable cause = e.getCause() != null ? e.getCause() : e;
                if (cause instanceof InvocationTargetException && cause.getCause() != null) {
                    cause = cause.getCause();
                }
                throw new IllegalStateException(e.getMessage(), cause);
            }
            if (e instanceof RuntimeException) {
                throw (RuntimeException)e;
            }
            if (e instanceof IllegalStateException) {
                throw (IllegalStateException )e;
            }
            throw (IllegalStateException)new IllegalStateException (e.getMessage(), e);
        }
    }

    // Expression interface
    //-------------------------------------------------------------------------
    @Override
    public String getExpressionText() {
        return "${" + expression.getSourceText() + "}";
    }

    @Override
    public String toString() {
        return super.toString() + "[" + expression.getSourceText() + "]";
    }
}
