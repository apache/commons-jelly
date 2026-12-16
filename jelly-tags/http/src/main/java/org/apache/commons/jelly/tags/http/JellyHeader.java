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
package org.apache.commons.jelly.tags.http;

import org.apache.http.Header;
import org.apache.http.HeaderElement;

/**
 * A header that keeps the Commons HttpClient 3 {@code getValues()} accessor
 * (used by scripts as {@code header.values}) on top of the HttpClient 4 API.
 */
public class JellyHeader implements Header {

    private final Header _header;

    /**
     * @param header The header to wrap
     */
    public JellyHeader(final Header header) {
        _header = header;
    }

    /**
     * Wraps every header in the array.
     *
     * @param headers The headers to wrap
     * @return The wrapped headers
     */
    static Header[] wrap(final Header[] headers) {
        final Header[] result = new Header[headers.length];
        for (int i = 0; i < headers.length; i++) {
            result[i] = new JellyHeader(headers[i]);
        }
        return result;
    }

    @Override
    public HeaderElement[] getElements() throws org.apache.http.ParseException {
        return _header.getElements();
    }

    /** @return The parsed header elements, same as {@link #getElements()} */
    public HeaderElement[] getValues() {
        return _header.getElements();
    }

    @Override
    public String getName() {
        return _header.getName();
    }

    @Override
    public String getValue() {
        return _header.getValue();
    }

    @Override
    public String toString() {
        return _header.toString();
    }
}
