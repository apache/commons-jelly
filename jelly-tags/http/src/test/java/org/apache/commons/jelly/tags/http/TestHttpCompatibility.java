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

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.params.ClientPNames;
import org.apache.http.client.params.CookiePolicy;

import junit.framework.TestCase;

/**
 * Checks the compatibility shims over HttpClient 4.0: the {@code values}
 * header accessor and the strict mode parameter mapping.
 */
public class TestHttpCompatibility extends TestCase {

    /** Serves canned raw responses, one per connection, and records the requests. */
    private static final class RawServer implements Runnable {
        final ServerSocket socket;
        final String[] responses;
        final List<List<String>> requests = Collections.synchronizedList(new ArrayList<>());

        RawServer(final String... responses) throws IOException {
            this.socket = new ServerSocket(0);
            this.responses = responses;
            final Thread thread = new Thread(this);
            thread.setDaemon(true);
            thread.start();
        }

        String url() {
            return "http://127.0.0.1:" + socket.getLocalPort() + "/";
        }

        @Override
        public void run() {
            try {
                for (final String response : responses) {
                    try (Socket client = socket.accept()) {
                        final BufferedReader in = new BufferedReader(
                            new InputStreamReader(client.getInputStream(), "ISO-8859-1"));
                        final List<String> lines = new ArrayList<>();
                        String line;
                        while ((line = in.readLine()) != null && line.length() > 0) {
                            lines.add(line);
                        }
                        requests.add(lines);
                        final OutputStream out = client.getOutputStream();
                        out.write(response.getBytes("ISO-8859-1"));
                        out.flush();
                    }
                }
            } catch (final IOException e) {
                // the test fails on its own assertions
            }
        }
    }

    private static final String OK = "HTTP/1.1 200 OK\r\nConnection: close\r\nContent-Length: 2\r\n";

    private HttpResult get(final LegacyHttpClient client, final String url) throws IOException {
        final HttpGet get = new HttpGet(url);
        final HttpResponse response = client.execute(get);
        return new HttpResult(get, response);
    }

    private LegacyHttpClient client(final boolean strict) {
        final LegacyHttpClient client = new LegacyHttpClient();
        HttpTagSupport.applyStrictMode(client.getParams(), strict);
        return client;
    }

    public void testHeaderValuesAccessor() throws Exception {
        final RawServer server = new RawServer(
            OK + "Set-Cookie: a=1; Path=/\r\nSet-Cookie: b=2; Path=/\r\n\r\nok");
        final HttpResult result = get(client(false), server.url());
        final JellyHeader header = (JellyHeader) result.getResponseHeader("Set-Cookie");
        assertEquals("a", header.getValues()[0].getName());
        assertEquals("1", header.getValues()[0].getValue());
        assertEquals(header.getElements().length, header.getValues().length);
        assertEquals(2, result.getResponseHeaders().length - countNonCookie(result));
        assertNull(result.getResponseHeader("No-Such-Header"));
        assertEquals(200, result.getStatusCode());
        assertEquals("OK", result.getStatusText());
        assertEquals("ok", result.getResponseBodyAsString());
    }

    private int countNonCookie(final HttpResult result) {
        int count = 0;
        for (final org.apache.http.Header header : result.getResponseHeaders()) {
            assertTrue(header instanceof JellyHeader);
            if (!"Set-Cookie".equals(header.getName())) {
                count++;
            }
        }
        return count;
    }

    private int cookieHeaderCount(final boolean strict) throws Exception {
        final RawServer server = new RawServer(
            OK + "Set-Cookie: a=1; Path=/\r\nSet-Cookie: b=2; Path=/\r\n\r\nok",
            OK + "\r\nok");
        final LegacyHttpClient client = client(strict);
        // the single header setting only applies to the RFC cookie policies
        client.getParams().setParameter(ClientPNames.COOKIE_POLICY, CookiePolicy.RFC_2109);
        get(client, server.url());
        get(client, server.url());
        int count = 0;
        for (final String line : server.requests.get(1)) {
            if (line.toLowerCase().startsWith("cookie:")) {
                count++;
            }
        }
        return count;
    }

    public void testStrictModeSendsSingleCookieHeader() throws Exception {
        assertEquals(1, cookieHeaderCount(true));
    }

    public void testLenientModeSendsSeparateCookieHeaders() throws Exception {
        assertEquals(2, cookieHeaderCount(false));
    }

    public void testLenientModeSkipsGarbageBeforeStatusLine() throws Exception {
        final RawServer server = new RawServer("garbage\r\n" + OK + "\r\nok");
        assertEquals(200, get(client(false), server.url()).getStatusCode());
    }

    public void testStrictModeRejectsGarbageBeforeStatusLine() throws Exception {
        final RawServer server = new RawServer("garbage\r\n" + OK + "\r\nok");
        try {
            get(client(true), server.url());
            fail("garbage before the status line must be rejected in strict mode");
        } catch (final org.apache.http.client.ClientProtocolException expected) {
            // expected
        }
    }

    public void testLenientModeAcceptsAmbiguousStatusLine() throws Exception {
        final HttpResult result = get(client(false), new RawServer(AMBIGUOUS).url());
        assertEquals(200, result.getStatusCode());
        assertEquals("ok", result.getResponseBodyAsString());
        assertEquals(org.apache.http.HttpVersion.HTTP_1_0, result.getResponse().getProtocolVersion());
    }

    public void testStrictModeRejectsAmbiguousStatusLine() throws Exception {
        try {
            get(client(true), new RawServer(AMBIGUOUS).url());
            fail("an ambiguous status line must be rejected in strict mode");
        } catch (final org.apache.http.client.ClientProtocolException expected) {
            // expected
        }
    }

    private static final String AMBIGUOUS =
        "HTTP 200 OK\r\nConnection: close\r\nContent-Length: 2\r\n\r\nok";

    private static final String EMPTY_CHUNKED =
        "HTTP/1.1 200 OK\r\nConnection: close\r\nTransfer-Encoding: chunked\r\n\r\n";

    public void testStrictModeRejectsChunkedResponseWithoutBody() throws Exception {
        try {
            get(client(true), new RawServer(EMPTY_CHUNKED).url());
            fail("a declared but missing chunked body must be rejected in strict mode");
        } catch (final org.apache.http.client.ClientProtocolException expected) {
            // expected
        }
    }

    public void testLenientModeToleratesChunkedResponseWithoutBody() throws Exception {
        assertEquals(200, get(client(false), new RawServer(EMPTY_CHUNKED).url()).getStatusCode());
    }

    public void testValidChunkedResponseIsAcceptedInStrictMode() throws Exception {
        final String response = "HTTP/1.1 200 OK\r\nConnection: close\r\n"
            + "Transfer-Encoding: chunked\r\n\r\n2\r\nok\r\n0\r\n\r\n";
        assertEquals("ok", get(client(true), new RawServer(response).url()).getResponseBodyAsString());
    }

    /** Commons HttpClient never sent Expect: 100-continue by default; HttpClient 4.0 does. */
    public void testEntityRequestDoesNotExpectContinue() throws Exception {
        final RawServer server = new RawServer(
            "HTTP/1.1 200 OK\r\nContent-Length: 0\r\nConnection: close\r\n\r\n");
        final org.apache.http.client.methods.HttpPost post =
            new org.apache.http.client.methods.HttpPost(server.url());
        post.setEntity(new org.apache.http.entity.StringEntity(""));
        new LegacyHttpClient().execute(post);
        for (final String line : server.requests.get(0)) {
            assertFalse(line, line.startsWith("Expect:"));
        }
    }

    /**
     * A strictMode change must reach a connection that is already open: the parameters
     * in force for each request apply, not the ones the connection was created with.
     */
    public void testStrictModeChangeAppliesToReusedConnection() throws Exception {
        final ServerSocket socket = new ServerSocket(0);
        final int[] connections = new int[1];
        final String keepAlive = "Connection: keep-alive\r\nContent-Length: 2\r\n\r\nok";
        final String[] responses = {
            "HTTP/1.1 200 OK\r\n" + keepAlive,
            "HTTP 200 OK\r\n" + keepAlive,
            "garbage\r\nHTTP/1.1 200 OK\r\n" + keepAlive,
            "HTTP 200 OK\r\n" + keepAlive};
        final Thread thread = new Thread(() -> {
            try (Socket client = socket.accept()) {
                connections[0]++;
                final BufferedReader in = new BufferedReader(
                    new InputStreamReader(client.getInputStream(), "ISO-8859-1"));
                for (final String response : responses) {
                    String line;
                    while ((line = in.readLine()) != null && line.length() > 0) {
                        // skip the request head
                    }
                    client.getOutputStream().write(response.getBytes("ISO-8859-1"));
                    client.getOutputStream().flush();
                }
            } catch (final IOException e) {
                // the test fails on its own assertions
            }
        });
        thread.setDaemon(true);
        thread.start();
        final String url = "http://127.0.0.1:" + socket.getLocalPort() + "/";

        final LegacyHttpClient client = client(true);
        assertEquals(200, get(client, url).getStatusCode());

        HttpTagSupport.applyStrictMode(client.getParams(), false);
        assertEquals(200, get(client, url).getStatusCode());
        assertEquals(200, get(client, url).getStatusCode());

        HttpTagSupport.applyStrictMode(client.getParams(), true);
        try {
            get(client, url);
            fail("the ambiguous status line must be rejected once strict mode is switched back on");
        } catch (final org.apache.http.client.ClientProtocolException expected) {
            // expected
        }
        assertEquals("all requests must share one connection", 1, connections[0]);
        socket.close();
    }
}
