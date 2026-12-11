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

package org.apache.commons.jelly;

/**
 * <p>{@code JellyException} is the root of all Jelly exceptions.</p>
 */
public class MissingAttributeException extends JellyTagException {

    /**
     * The name of the required attribute that was not supplied.
     */
    private final String missingAttribute;

    // ### we may wish to implement a localized message for this error

    /**
     * Constructs a new {@code MissingAttributeException} instance.
     *
     * @param missingAttribute the missing attribute.
     */
    public MissingAttributeException(final String missingAttribute) {
        super( "You must define an attribute called '" + missingAttribute + "' for this tag." );
        this.missingAttribute = missingAttribute;
    }

    /**
     * Gets the name of the required attribute that was not supplied.
     *
     * @return the name of the required attribute that was not supplied.
     */
    public String getMissingAttribute() {
        return missingAttribute;
    }
}
