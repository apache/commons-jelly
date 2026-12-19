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

import java.net.MalformedURLException;
import java.util.AbstractMap.SimpleEntry;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpRequestBase;
import org.apache.http.entity.mime.MultipartEntity;
import org.apache.http.entity.mime.content.ContentBody;

/**
 * A Multipart MIME message post
 *
 * This tag should contain one or more &lt;part&gt; tags, to
 * specify the multiple parts of the message
 *
 * Example:
 * <pre>
 *   &lt;mppost uri="http://localhost?doit"&gt;
 *       &lt;part name="user" type="text/plain"&gt;Fred&lt;/part&gt;
 *       &lt;part name="data"  type="text/plain"&gt;This is the second part of the message&lt;/part&gt;
 *   &lt;/mppost&gt;
 *</pre>
 * @since ???
 */
public class MultipartPostTag extends PostTag {

    /** The post method */
    private HttpPost _postMethod;

    /** List of parts as name value pairs */
    private final List<Map.Entry<String, ContentBody>> _parts = new ArrayList<>();

    /** Creates a new instance of MppostTag */
    public MultipartPostTag() {
    }

    /**
     * Add a part to the message
     *
     * @param part The part
     */
    public void addPart(final String name, final ContentBody part) {
        _parts.add(new SimpleEntry<>(name, part));
    }

    /**
     * Gets a {@link HttpMethod method} to be used for multi-part post'ing
     *
     * @return A HttpUrlMethod implementation
     * @throws MalformedURLException when the {@link #getUri() URI} or
     * {@link #getPath() path} is invalid
     */
    @Override
    protected HttpRequestBase getHttpMethod() throws MalformedURLException {
        if (_postMethod == null) {
            _postMethod = new HttpPost(getResolvedUrl());
        }
        return _postMethod;
    }

    /**
     * Sets the current parameters on the url method ready for processing
     *
     * This method basically
     * It <strong>must</strong> be called after
     *  {@link #getHttpMethod()}
     */
    @Override
    protected void setParameters(final HttpRequestBase method) {
        if (_parts.isEmpty()) {
            return;
        }
        final MultipartEntity entity = new MultipartEntity();
        for (final Map.Entry<String, ContentBody> part : _parts) {
            entity.addPart(part.getKey(), part.getValue());
        }
        ((HttpPost) method).setEntity(entity);
    }
}
