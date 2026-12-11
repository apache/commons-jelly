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
package org.apache.commons.jelly.tags.core;

import org.apache.commons.jelly.JellyTagException;
import org.apache.commons.jelly.MissingAttributeException;
import org.apache.commons.jelly.TagSupport;
import org.apache.commons.jelly.XMLOutput;
import org.apache.commons.jelly.expression.Expression;

/**
 * Executes the child &lt;case&gt; tag whose value equals my on attribute.
 * Executes a child &lt;default&gt; tag when present and no &lt;case&gt; tag has
 * yet matched.
 *
 * @see CaseTag
 * @see DefaultTag
 */
public class SwitchTag extends TagSupport {

    // Attributes
    //-------------------------------------------------------------------------
    private boolean someCaseMatched = false;

    // Tag interface
    //-------------------------------------------------------------------------

    private boolean fallingThru = false;

    private boolean defaultEncountered = false;

    private Expression on = null;

    private Object value = null;

    /**
     * Constructs a new {@code SwitchTag} instance.
     */
    public SwitchTag() {
    }

    /**
     * Records that a case has matched the switch value.
     */
    protected void caseMatched() {
        this.someCaseMatched = true;
    }

    /**
     * Records that a default branch has been encountered.
     */
    protected void defaultEncountered() {
        this.defaultEncountered = true;
    }

    @Override
    public void doTag(final XMLOutput output) throws MissingAttributeException, JellyTagException {
        this.defaultEncountered = false;
        this.someCaseMatched = false;
        this.fallingThru = false;

        if (on == null) {
            throw new MissingAttributeException("on");
        }
        value = on.evaluate(context);
        invokeBody(output);
    }

    /**
     * Gets the value.
     *
     * @return the value.
     */
    protected Object getValue() {
        return value;
    }

    /**
     * Tests whether a default branch has been encountered.
     *
     * @return {@code true} if a default branch has been encountered; {@code false} otherwise.
     */
    protected boolean hasDefaultBeenEncountered() {
        return defaultEncountered;
    }
    // Protected properties
    //-------------------------------------------------------------------------
    /**
     * Tests whether a case has matched the switch value.
     *
     * @return {@code true} if a case has matched the switch value; {@code false} otherwise.
     */
    protected boolean hasSomeCaseMatched() {
        return this.someCaseMatched;
    }
    /**
     * Tests whether execution is falling through to the next case.
     *
     * @return {@code true} if execution is falling through to the next case; {@code false} otherwise.
     */
    protected boolean isFallingThru() {
        return this.fallingThru;
    }
    /**
     * Sets the falling thru.
     *
     * @param fallingThru the falling thru.
     */
    protected void setFallingThru(final boolean fallingThru) {
        this.fallingThru = fallingThru;
    }

    /**
     * Sets the value to switch on.
     * Note that the {@link Expression} is evaluated only once, when the
     * &lt;switch&gt; tag is evaluated.
     * @param on The value to switch on
     */
    public void setOn(final Expression on) {
        this.on = on;
    }

}
