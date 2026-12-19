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

import java.io.IOException;

import org.apache.http.ConnectionClosedException;
import org.apache.http.Header;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.util.EntityUtils;

/**
 * The executed request and its fully read response, exposed to scripts with
 * the same accessors the Commons HttpClient 3 method objects offered.
 */
public class HttpResult {

    private final HttpUriRequest _request;
    private final HttpResponse _response;
    private final String _body;

    /**
     * Reads the response body and captures the request/response pair.
     *
     * @param request The executed request
     * @param response The response; its entity is consumed
     * @throws IOException when reading the response body fails
     */
    public HttpResult(final HttpUriRequest request, final HttpResponse response) throws IOException {
        _request = request;
        _response = response;
        _body = readBody(response);
    }

    private static String readBody(final HttpResponse response) throws IOException {
        if (response.getEntity() == null) {
            return null;
        }
        try {
            return EntityUtils.toString(response.getEntity());
        } catch (final ConnectionClosedException e) {
            // HttpClient 4.0 tolerated a chunk-encoded body cut short, as the 3.x lenient mode did;
            // 4.5 throws. Strict mode rejects a missing chunked body earlier, in LegacyHttpClient.
            return "";
        }
    }

    /** @return The executed request */
    public HttpUriRequest getRequest() {
        return _request;
    }

    /** @return The response */
    public HttpResponse getResponse() {
        return _response;
    }

    /** @return The query string of the request, or null */
    public String getQueryString() {
        return _request.getURI().getRawQuery();
    }

    /** @return The request headers */
    public Header[] getRequestHeaders() {
        return JellyHeader.wrap(_request.getAllHeaders());
    }

    /** @return The response body as a string, or null if there was none */
    public String getResponseBodyAsString() {
        return _body;
    }

    /**
     * @param name The header name
     * @return The first response header with that name, or null
     */
    public Header getResponseHeader(final String name) {
        final Header header = _response.getFirstHeader(name);
        return header == null ? null : new JellyHeader(header);
    }

    /** @return The response headers */
    public Header[] getResponseHeaders() {
        return JellyHeader.wrap(_response.getAllHeaders());
    }

    /** @return The HTTP status code */
    public int getStatusCode() {
        return _response.getStatusLine().getStatusCode();
    }

    /** @return The HTTP status reason phrase */
    public String getStatusText() {
        return _response.getStatusLine().getReasonPhrase();
    }

    @Override
    public String toString() {
        return _response.getStatusLine().toString();
    }
}
