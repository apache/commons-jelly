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
import java.net.MalformedURLException;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.jelly.JellyTagException;
import org.apache.commons.jelly.TagSupport;
import org.apache.commons.jelly.XMLOutput;
import org.apache.http.NameValuePair;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpRequestBase;
import org.apache.http.client.params.ClientPNames;
import org.apache.http.client.params.HttpClientParams;
import org.apache.http.client.utils.URLEncodedUtils;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.conn.params.ConnConnectionPNames;
import org.apache.http.cookie.params.CookieSpecPNames;
import org.apache.http.params.HttpParams;
import org.apache.http.protocol.HTTP;

/**
 * The base tag for all http requests
 */
public abstract class HttpTagSupport extends TagSupport {

    /** The header name for the user agent */
    private static final String HEADER_NAME_USER_AGENT = "User-Agent";

    /** Unique identifier of the tag/ variable to store result in */
    private String _var;

    /**
     * the path to be tested relative to the host/port specifed on the parent
     * {@link SuiteTag suite tag}.
     * Either this property and the suite's host
     * must be provided, or the {@link #getUrl() url} property must be specifed
     */
    private String _path;

    /**
     * The complete uri to be processed
     * Either this property or the {@link #getPath() path} and the suite's host
     * must be provided.
     */
    private String _uri;

    /** Whether or not to follow redirects */
    private boolean _followRedirects = false;

    /** List of parameters as name value pairs */
    private List _parameters;

    /** List of headers as name value pairs */
    private List _requestHeaders;

    /**
     * Creates a new instance of HttpTag
     */
    public HttpTagSupport() {
        setParameters(new ArrayList());
        setRequestHeaders(new ArrayList());
    }

    /**
     * Add a parameter to the list
     *
     * @param name The parameter name
     * @param value The parameter value
     */
    public void addParameter(final String name, final String value) {
        getParameters().add(new BasicNameValuePair(name, value));
    }

    /**
     * Add a request header to the list
     *
     * @param name The header name
     * @param value The header value
     */
    public void addRequestHeader(final String name, final String value) {
        getRequestHeaders().add(new BasicNameValuePair(name, value));
    }

    /**
     * Perform the tag functionality. In this case, get the http url method
     * execute it and make it available for validation
     *
     * @param xmlOutput where to send output
     * @throws JellyTagException when an error occurs
     */
    @Override
    public void doTag(final XMLOutput xmlOutput) throws JellyTagException {
        // allow nested tags first, e.g body
        invokeBody(xmlOutput);

        // track request execution
        final long start = System.currentTimeMillis();
        HttpResult result = null;
        try {
            final HttpRequestBase urlMethod = getConfiguredHttpMethod();
            result = new HttpResult(urlMethod, getHttpClient().execute(urlMethod));
        }
        catch (final IOException e) {
            throw new JellyTagException(e);
        }
        final long end = System.currentTimeMillis();

        // set variable to value
        if (getVar() != null) {
            getContext().setVariable(getVar(), result);
            getContext().setVariable(getVar() + ".responseTime",
                String.valueOf(end - start));
        }
    }

    /**
     * retrieve the {@link HttpUrlMethod method} from the subclass and
     * configure it ready for execution
     *
     * @return A configured {@link HttpUrlMethod method}
     * @throws MalformedURLException when retrieving the URL fails
     */
    private HttpRequestBase getConfiguredHttpMethod() throws
    MalformedURLException {
        // retrieve and configure url method
        final HttpRequestBase urlMethod = getHttpMethod();
        HttpClientParams.setRedirecting(urlMethod.getParams(), isFollowRedirects());
        // add request headers
        NameValuePair header = null;
        for (final Object element : getRequestHeaders()) {
            header = (NameValuePair) element;
            urlMethod.addHeader(header.getName(), header.getValue());
        }
        // add parameters
        setParameters(urlMethod);
        // add the default user agent to the list if one doesn't exist
        // and the session tag does exist and have a user agent
        if (urlMethod.getFirstHeader(HttpTagSupport.HEADER_NAME_USER_AGENT)
            == null && getSessionTag() != null
            && getSessionTag().getUserAgent() != null) {

            urlMethod.addHeader(HttpTagSupport.HEADER_NAME_USER_AGENT,
                    getSessionTag().getUserAgent());
        }
        return urlMethod;
    }

    /**
     * return a HttpClient shared on the session tag, or a new one if no
     * session tag exists
     *
     * @return The shared http client from the session tag, or create a new one.
     */
    private HttpClient getHttpClient() {
        final SessionTag session = getSessionTag();
        HttpClient client = null;
        if (session != null) {
            client = session.getHttpClient();
            applyStrictMode(client.getParams(), session.isStrictMode());
        } else {
            client = new LegacyHttpClient();
        }
        return client;
    }

    /**
     * Applies the HttpClient 4 equivalents of Commons HttpClient 3's
     * {@code makeStrict()}/{@code makeLenient()}. The 3.x parameters
     * {@code STRICT_TRANSFER_ENCODING} and {@code UNAMBIGUOUS_STATUS_LINE} are honored
     * by {@link LegacyHttpClient}. {@code REJECT_HEAD_BODY} (3.x only checks when
     * {@code HEAD_BODY_CHECK_TIMEOUT} is set, which Jelly never did) and the log-only
     * {@code WARN_EXTRA_INPUT} are not mapped.
     * {@code SINGLE_COOKIE_HEADER} only affects the RFC 2109/2965 cookie policies.
     *
     * @param params The client parameters to configure
     * @param strict true for strict, false for lenient behavior
     */
    static void applyStrictMode(final HttpParams params, final boolean strict) {
        params.setBooleanParameter(CookieSpecPNames.SINGLE_COOKIE_HEADER, strict);
        params.setBooleanParameter(LegacyHttpClient.UNAMBIGUOUS_STATUS_LINE, strict);
        params.setBooleanParameter(LegacyHttpClient.STRICT_CHUNKED_BODY, strict);
        params.setIntParameter(ConnConnectionPNames.MAX_STATUS_LINE_GARBAGE,
            strict ? 0 : Integer.MAX_VALUE);
        params.setBooleanParameter(ClientPNames.REJECT_RELATIVE_REDIRECT, strict);
        params.setBooleanParameter(ClientPNames.ALLOW_CIRCULAR_REDIRECTS, strict);
    }

    /**
     * A method that must be implemented by subclasses to provide the
     * {@link HttpRequestBase url method} implementation
     *
     * @return A HttpUrlMethod implementation
     * @throws MalformedURLException when the {@link #getUri() uri} or
     * {@link #getPath() path} is invalid
     */
    protected abstract HttpRequestBase getHttpMethod()
        throws MalformedURLException;

    /**
     * Getter for property parameters.
     *
     * @return Value of property parameters.
     */
    public List getParameters() {
        return _parameters;
    }

    /**
     * Getter for property path.
     *
     * @return Value of property path.
     */
    public String getPath() {
        return _path;
    }

    /**
     * Getter for property requestHeaders.
     *
     * @return Value of property requestHeaders.
     */
    public List getRequestHeaders() {
        return _requestHeaders;
    }

    //--------------------------------------------------------------------------
    // Property accessors/mutators
    //--------------------------------------------------------------------------

    /**
     * Gets the url specified by the tag, either the url if not null, or a combination of the host, port and path.
     *
     * @return The url specified by the tag, either the url if not null, or
     * a combination of the host, port and path
     */
    public String getResolvedUrl() {
        if (getUri() != null) {
            return getUri();
        }
        // build it from path, host and optionally port
        final SessionTag session = (SessionTag) findAncestorWithClass(
            SessionTag.class);
        final String host = session.getHost();
        final String port = session.getPort();
        // short term hack, need to add port and security in
        return "http://" + host + getPath();
    }

    /**
     * retrieve the optional parent session tag
     *
     * @return The ancestor tag with class {@link SessionTag} or null if
     *      not found
     */
    private SessionTag getSessionTag() {
        final SessionTag sessionTag = (SessionTag) findAncestorWithClass(
            SessionTag.class);
        return sessionTag;
    }

    /**
     * Getter for property uri.
     *
     * @return Value of property uri.
     */
    public String getUri() {
        return _uri;
    }

    /**
     * Getter for property var.
     *
     * @return Value of property var.
     */
    public String getVar() {
        return _var;
    }

    /**
     * Getter for property followRedirects.
     *
     * @return Value of property followRedirects.
     */
    public boolean isFollowRedirects() {
        return _followRedirects;
    }

    /**
     * Setter for property followRedirects.
     *
     * @param followRedirects New value of property followRedirects.
     */
    public void setFollowRedirects(final boolean followRedirects) {
        _followRedirects = followRedirects;
    }

    /**
     * Sets the current parameters on the url method ready for processing
     *
     * @param method The {@link HttpRequestBase method} to configure
     * @throws MalformedURLException Never thrown here but can be from a subclass.
     */
    protected void setParameters(final HttpRequestBase method) throws MalformedURLException {
        if (getParameters().size() > 0) {
            final String query = URLEncodedUtils.format(getParameters(), HTTP.UTF_8);
            final String uri = method.getURI().toString();
            final int fragment = uri.indexOf('#');
            final String base = fragment < 0 ? uri : uri.substring(0, fragment);
            method.setURI(URI.create(base.indexOf('?') < 0 ? base + '?' + query : base + '&' + query));
        }
    }

    /**
     * Setter for property parameters.
     *
     * @param parameters New value of property parameters.
     */
    public void setParameters(final List parameters) {
        _parameters = parameters;
    }

    /**
     * Setter for property path.
     *
     * @param path New value of property path.
     */
    public void setPath(final String path) {
        _path = path;
    }

    /**
     * Setter for property requestHeaders.
     *
     * @param requestHeaders New value of property requestHeaders.
     */
    public void setRequestHeaders(final List requestHeaders) {
        _requestHeaders = requestHeaders;
    }

    /**
     * Setter for property uri.
     *
     * @param uri New value of property uri.
     */
    public void setUri(final String uri) {
        _uri = uri;
    }

    /**
     * Setter for property var.
     *
     * @param var New value of property var.
     */
    public void setVar(final String var) {
        _var = var;
    }

}
