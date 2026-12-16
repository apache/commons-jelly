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
package org.apache.commons.jelly.tags.soap;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.apache.commons.jelly.JellyContext;
import org.apache.commons.jelly.XMLOutput;
import org.apache.commons.jelly.impl.TextScript;

import junit.framework.TestCase;

/**
 * Exercises {@link InvokeRawTag} against a raw socket server, checking the
 * request that goes out and the behaviors Commons HttpClient 2.0 had by default:
 * lenient status line parsing and no automatic redirect following.
 */
public class TestInvokeRawTag extends TestCase {

    /** Serves one canned response per connection and records each request (head and body). */
    private static final class RawServer implements Runnable {
        final ServerSocket socket;
        final String[] responses;
        final List<String> requests = Collections.synchronizedList(new ArrayList<>());

        RawServer(final String... responses) throws IOException {
            this.socket = new ServerSocket(0);
            this.responses = responses;
            final Thread thread = new Thread(this);
            thread.setDaemon(true);
            thread.start();
        }

        String url() {
            return "http://127.0.0.1:" + socket.getLocalPort() + "/service";
        }

        private static String readRequest(final InputStream in) throws IOException {
            final ByteArrayOutputStream raw = new ByteArrayOutputStream();
            int length = 0;
            int headEnd = -1;
            int b;
            while (headEnd < 0 || raw.size() < headEnd + length) {
                if ((b = in.read()) < 0) {
                    break;
                }
                raw.write(b);
                if (headEnd < 0 && raw.size() >= 4) {
                    final String text = raw.toString("ISO-8859-1");
                    if (text.endsWith("\r\n\r\n")) {
                        headEnd = text.length();
                        for (final String line : text.split("\r\n")) {
                            if (line.toLowerCase().startsWith("content-length:")) {
                                length = Integer.parseInt(line.substring(15).trim());
                            }
                        }
                    }
                }
            }
            return raw.toString("ISO-8859-1");
        }

        @Override
        public void run() {
            try {
                for (final String response : responses) {
                    try (Socket client = socket.accept()) {
                        requests.add(readRequest(client.getInputStream()));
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

    private String invoke(final String endpoint, final String soapAction, final String body)
            throws Exception {
        final JellyContext context = new JellyContext();
        final InvokeRawTag tag = new InvokeRawTag();
        tag.setContext(context);
        tag.setEndpoint(endpoint);
        tag.setSoapAction(soapAction);
        tag.setVar("answer");
        tag.setBody(new TextScript(body));
        tag.doTag(XMLOutput.createDummyXMLOutput());
        return (String) context.getVariable("answer");
    }

    public void testPostsEnvelopeWithSoapHeaders() throws Exception {
        final RawServer server = new RawServer(
            "HTTP/1.1 200 OK\r\nContent-Length: 4\r\nConnection: close\r\n\r\n<ok>");
        final String answer = invoke(server.url(), "urn:act", "env");
        assertEquals("<ok>", answer);

        final String request = server.requests.get(0);
        assertTrue(request, request.startsWith("POST /service HTTP/1.1"));
        assertTrue(request, request.contains("SOAPAction: urn:act\r\n"));
        assertTrue(request, request.contains("Content-Type: text/xml; charset=ISO-8859-1\r\n"));
        assertTrue(request, request.contains("Content-Length: 3\r\n"));
        assertTrue(request, request.endsWith("\r\n\r\nenv"));
        // 2.0 never sent Expect: 100-continue
        assertFalse(request, request.contains("Expect:"));
    }

    public void testMissingSoapActionSendsEmptyHeader() throws Exception {
        final RawServer server = new RawServer(
            "HTTP/1.1 200 OK\r\nContent-Length: 0\r\nConnection: close\r\n\r\n");
        invoke(server.url(), null, "env");
        assertTrue(server.requests.get(0), server.requests.get(0).contains("SOAPAction: \r\n"));
    }

    /** Commons HttpClient 2.0 (non-strict) accepted a status line without the protocol version. */
    public void testAcceptsAmbiguousStatusLine() throws Exception {
        final RawServer server = new RawServer(
            "HTTP 200 OK\r\nContent-Length: 2\r\nConnection: close\r\n\r\nhi");
        assertEquals("hi", invoke(server.url(), null, "env"));
    }

    /** Commons HttpClient 2.0 did not follow redirects, so the redirect response is returned as is. */
    public void testDoesNotFollowRedirects() throws Exception {
        final RawServer server = new RawServer(
            "HTTP/1.1 303 See Other\r\nLocation: /other\r\nContent-Length: 5\r\n"
                + "Connection: close\r\n\r\nmoved",
            "HTTP/1.1 200 OK\r\nContent-Length: 4\r\nConnection: close\r\n\r\nnope");
        assertEquals("moved", invoke(server.url(), null, "env"));
        assertEquals(1, server.requests.size());
    }

    /** Error responses still deliver their body, as 2.0's getResponseBodyAsString did. */
    public void testReturnsBodyOfErrorResponse() throws Exception {
        final RawServer server = new RawServer(
            "HTTP/1.1 500 Server Error\r\nContent-Length: 5\r\nConnection: close\r\n\r\nfault");
        assertEquals("fault", invoke(server.url(), null, "env"));
    }
}
