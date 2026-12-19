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

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.http.Header;
import org.apache.http.HeaderElement;
import org.apache.http.HttpException;
import org.apache.http.HttpMessage;
import org.apache.http.HttpRequest;
import org.apache.http.HttpResponse;
import org.apache.http.HttpResponseFactory;
import org.apache.http.ProtocolException;
import org.apache.http.conn.ClientConnectionManager;
import org.apache.http.conn.ClientConnectionOperator;
import org.apache.http.conn.OperatedClientConnection;
import org.apache.http.conn.scheme.PlainSocketFactory;
import org.apache.http.conn.scheme.Scheme;
import org.apache.http.conn.scheme.SchemeRegistry;
import org.apache.http.conn.ssl.SSLSocketFactory;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.impl.conn.DefaultClientConnection;
import org.apache.http.impl.conn.DefaultClientConnectionOperator;
import org.apache.http.impl.conn.DefaultResponseParser;
import org.apache.http.impl.conn.SingleClientConnManager;
import org.apache.http.io.HttpMessageParser;
import org.apache.http.io.SessionInputBuffer;
import org.apache.http.message.BasicLineParser;
import org.apache.http.message.ParserCursor;
import org.apache.http.params.HttpConnectionParams;
import org.apache.http.params.HttpParams;
import org.apache.http.params.HttpProtocolParams;
import org.apache.http.protocol.HTTP;
import org.apache.http.StatusLine;
import org.apache.http.util.CharArrayBuffer;

/**
 * A {@link DefaultHttpClient} that keeps two Commons HttpClient 3 protocol
 * behaviors HttpClient 4.0 has no setting for: lenient acceptance of a status
 * line without a protocol version ({@code HTTP 200 OK}, treated as HTTP/1.0), and,
 * in strict mode, rejection of a chunk-encoded response whose body never arrives.
 * Both are driven by the parameters in {@link #UNAMBIGUOUS_STATUS_LINE} and
 * {@link #STRICT_CHUNKED_BODY}; without them the lenient 3.x defaults apply.
 */
public class LegacyHttpClient extends DefaultHttpClient {

    /** When true, a status line without a protocol version is rejected. */
    public static final String UNAMBIGUOUS_STATUS_LINE = "jelly.http.unambiguous-status-line";

    /** When true, a chunk-encoded response without a body is a protocol error. */
    public static final String STRICT_CHUNKED_BODY = "jelly.http.strict-chunked-body";

    private static final Log LOG = LogFactory.getLog(LegacyHttpClient.class);

    /** Accepts {@code HTTP 200 OK} style status lines unless told otherwise. */
    private static final class LegacyLineParser extends BasicLineParser {

        private final boolean _lenient;

        LegacyLineParser(final boolean lenient) {
            _lenient = lenient;
        }

        private static int ambiguousProtocolEnd(final CharArrayBuffer buffer, final int from) {
            int index = Math.max(from, 0);
            while (index < buffer.length() && HTTP.isWhitespace(buffer.charAt(index))) {
                index++;
            }
            final int end = index + 4;
            if (end <= buffer.length() && buffer.substring(index, end).equals("HTTP")
                && (end == buffer.length() || HTTP.isWhitespace(buffer.charAt(end)))) {
                return end;
            }
            return -1;
        }

        @Override
        public boolean hasProtocolVersion(final CharArrayBuffer buffer, final ParserCursor cursor) {
            return super.hasProtocolVersion(buffer, cursor)
                || _lenient && ambiguousProtocolEnd(buffer, cursor.getPos()) >= 0;
        }

        @Override
        public StatusLine parseStatusLine(final CharArrayBuffer buffer, final ParserCursor cursor) {
            if (_lenient && !super.hasProtocolVersion(buffer, cursor)) {
                final int end = ambiguousProtocolEnd(buffer, cursor.getPos());
                if (end >= 0) {
                    LOG.warn("Ambiguous status line (HTTP protocol version missing): " + buffer);
                    final CharArrayBuffer fixed = new CharArrayBuffer(buffer.length() + 4);
                    fixed.append("HTTP/1.0");
                    fixed.append(buffer.substring(end, buffer.length()));
                    return super.parseStatusLine(fixed, new ParserCursor(0, fixed.length()));
                }
            }
            return super.parseStatusLine(buffer, cursor);
        }
    }

    /**
     * A connection that applies the parameters of the request being executed rather than
     * those it was opened with. Pooled connections are reused across requests, and the
     * strict/lenient settings may change in between (for example a session's
     * {@code strictMode}), so nothing is cached at connect time.
     */
    private static final class LegacyConnection extends DefaultClientConnection {

        /** Parameters of the request currently executing on this connection. */
        private HttpParams _params;
        private boolean _head;

        @Override
        protected HttpMessageParser createResponseParser(final SessionInputBuffer buffer,
                final HttpResponseFactory responseFactory, final HttpParams params) {
            _params = params;
            // DefaultResponseParser and the line parser read their settings once on
            // construction, so build a fresh one for every response from the current parameters.
            return new HttpMessageParser() {
                @Override
                public HttpMessage parse() throws IOException, HttpException {
                    final HttpParams current = _params;
                    return new DefaultResponseParser(buffer,
                        new LegacyLineParser(!current.getBooleanParameter(UNAMBIGUOUS_STATUS_LINE, false)),
                        responseFactory, current).parse();
                }
            };
        }

        @Override
        public void sendRequestHeader(final HttpRequest request) throws HttpException, IOException {
            _head = "HEAD".equalsIgnoreCase(request.getRequestLine().getMethod());
            if (request.getParams() != null) {
                _params = request.getParams();
            }
            super.sendRequestHeader(request);
        }

        @Override
        public HttpResponse receiveResponseHeader() throws HttpException, IOException {
            final HttpResponse response = super.receiveResponseHeader();
            final int status = response.getStatusLine().getStatusCode();
            final Header encoding = response.getFirstHeader(HTTP.TRANSFER_ENCODING);
            if (_params != null && _params.getBooleanParameter(STRICT_CHUNKED_BODY, false)
                && encoding != null && !_head && status >= 200 && status != 204 && status != 304) {
                final HeaderElement[] elements = encoding.getElements();
                if (elements.length > 0
                    && HTTP.CHUNK_CODING.equalsIgnoreCase(elements[elements.length - 1].getName())
                    && !isResponseAvailable(HttpConnectionParams.getSoTimeout(_params))) {
                    throw new ProtocolException("Chunk-encoded body declared but not sent");
                }
            }
            return response;
        }
    }

    /**
     * Commons HttpClient 2.x/3.x never sent {@code Expect: 100-continue} unless asked
     * to, whereas the HttpClient 4.0 defaults enable it.
     */
    @Override
    protected HttpParams createHttpParams() {
        final HttpParams params = super.createHttpParams();
        HttpProtocolParams.setUseExpectContinue(params, false);
        return params;
    }

    @Override
    protected ClientConnectionManager createClientConnectionManager() {
        final SchemeRegistry registry = new SchemeRegistry();
        registry.register(new Scheme("http", PlainSocketFactory.getSocketFactory(), 80));
        registry.register(new Scheme("https", SSLSocketFactory.getSocketFactory(), 443));
        return new SingleClientConnManager(getParams(), registry) {
            @Override
            protected ClientConnectionOperator createConnectionOperator(final SchemeRegistry schemes) {
                return new DefaultClientConnectionOperator(schemes) {
                    @Override
                    public OperatedClientConnection createConnection() {
                        return new LegacyConnection();
                    }
                };
            }
        };
    }
}
