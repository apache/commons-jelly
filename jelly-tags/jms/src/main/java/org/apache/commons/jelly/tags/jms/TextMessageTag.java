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
package org.apache.commons.jelly.tags.jms;

import javax.jms.JMSException;
import javax.jms.Message;

import org.apache.commons.jelly.JellyTagException;

/** Creates a JMS TextMessage
  */
public class TextMessageTag extends MessageTag {

    private String text;

    /**
     * Constructs a new {@code TextMessageTag} instance.
     */
    public TextMessageTag() {
    }

    // Properties
    //-------------------------------------------------------------------------

    // Implementation methods
    //-------------------------------------------------------------------------
    @Override
    protected Message createMessage() throws JellyTagException {
        final String value = text != null ? text : getBodyText();
        try {
            return getConnection().createTextMessage(value);
        } catch (final JMSException e) {
            throw new JellyTagException(e);
        }
    }

    /**
     * Sets the body of the message, a String. If this value is not set or
     * the value is null then the content of the tag will be used instead.
     *
     * @param text the body of the message, a String.
     */
    public void setText(final String text) {
        this.text = text;
    }
}
