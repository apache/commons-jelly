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
package org.apache.commons.jelly.tags.jmx;

import javax.management.MalformedObjectNameException;
import javax.management.ObjectName;

import org.apache.commons.beanutils2.ConversionException;
import org.apache.commons.beanutils2.Converter;

/**
 * A Converter that turns Strings into JMX ObjectName objects
 */
public class ObjectNameConverter implements Converter {

    /**
     * Constructs a new {@code ObjectNameConverter} instance.
     */
    public ObjectNameConverter() {
    }


    private static final ObjectNameConverter instance =
        new ObjectNameConverter();

    /**
     * Gets the shared command-line parser instance.
     *
     * @return the shared command-line parser instance.
     */
    public static ObjectNameConverter getInstance() {
        return instance;
    }

    //-------------------------------------------------------------------------
    @Override
    public Object convert(final Class type, final Object value) {
        try {
            if (value == null) {
                return new ObjectName("");
            }
            return new ObjectName(value.toString());
        }
        catch (final MalformedObjectNameException e) {
            throw new ConversionException(
                "Could not convert: "
                    + value
                    + " into ObjectName. Reason: "
                    + e,
                e);
        }
    }
}