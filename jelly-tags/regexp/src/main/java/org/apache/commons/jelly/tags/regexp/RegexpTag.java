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
package org.apache.commons.jelly.tags.regexp;

import org.apache.commons.jelly.JellyTagException;
import org.apache.commons.jelly.MissingAttributeException;
import org.apache.commons.jelly.TagSupport;
import org.apache.commons.jelly.XMLOutput;
import org.apache.oro.text.regex.MalformedPatternException;
import org.apache.oro.text.regex.Pattern;
import org.apache.oro.text.regex.Perl5Compiler;
import org.apache.oro.text.regex.Perl5Matcher;

/**
 * Base class for tags using the Oro Regexp library.
 */
public abstract class RegexpTag extends TagSupport {

    /**
     * Constructs a new {@code RegexpTag} instance.
     */
    public RegexpTag() {
    }

    private final Perl5Matcher patternMatcher = new Perl5Matcher();
    private Pattern pattern;
    private String var;
    private String text;
    private String scope;

    @Override
    public void doTag(final XMLOutput output) throws MissingAttributeException, JellyTagException {
        // Check required properties
        if (getText() == null || getText().isEmpty()) {
            throw new MissingAttributeException("text must be provided");
        }

        if (pattern == null) {
            throw new MissingAttributeException("expr must be provided");
        }

        if (var == null || var.isEmpty()) {
            throw new MissingAttributeException("var must be provided");
        }

        // Evaluate pattern against text string
        final boolean result = getResult();
        final String resultString = result ? "true" : "false";

        if (var != null) {
            if (scope != null) {
                context.setVariable(var, scope, resultString);
            } else {
                context.setVariable(var, resultString);
            }
        }
    }

    /**
     * Gets the pattern.
     *
     * @return the pattern.
     */
    protected final Pattern getPattern() {
        return pattern;
    }

    /**
     * Gets the pattern matcher.
     *
     * @return the pattern matcher.
     */
    protected final Perl5Matcher getPatternMatcher() {
        return patternMatcher;
    }

    /**
     * Gets the result.
     *
     * @return the result of the regular expression test.
     */
    protected abstract boolean getResult();

    /**
     * Gets the text.
     *
     * @return the text.
     */
    protected final String getText() {
        return text;
    }

    /**
     * Sets the expr.
     *
     * @param expr the expr.
     * @throws MalformedPatternException if malformed pattern fails.
     */
    public final void setExpr(final String expr) throws MalformedPatternException {
        final Perl5Compiler patternCompiler = new Perl5Compiler();
        pattern = patternCompiler.compile(expr);
    }

    /**
     * Sets the variable scope for this variable. For example setting this value to 'parent' will
     * set this value in the parent scope. When Jelly is run from inside a Servlet environment
     * then other scopes will be available such as 'request', 'session' or 'application'.
     *
     * Other applications may implement their own custom scopes.
     *
     * @param scope the variable scope for this variable.
     */
    public final void setScope(final String scope) {
        this.scope = scope;
    }

    /**
     * Sets the text.
     *
     * @param text the text.
     */
    public final void setText(final String text) {
        this.text = text;
    }

    // Sets the variable name to define for this expression
    /**
     * Sets the var.
     *
     * @param var the var.
     */
    public final void setVar(final String var) {
        this.var = var;
    }
}
