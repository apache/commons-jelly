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

package org.apache.commons.jelly.tags.xmlunit;

import java.io.InputStream;
import java.io.Reader;
import java.net.URL;

import javax.xml.parsers.ParserConfigurationException;

import org.apache.commons.jelly.JellyTagException;
import org.apache.commons.jelly.XMLOutput;
import org.apache.commons.jelly.tags.junit.AssertTagSupport;
import org.apache.commons.xml.secure.SecureSAXParserFactory;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.io.SAXContentHandler;
import org.dom4j.io.SAXReader;
import org.xml.sax.SAXException;

/**
 * Provides XML parsing support for document assertions.
 */
public abstract class XMLUnitTagSupport extends AssertTagSupport {

    /**
     * Constructs a new {@code XMLUnitTagSupport} instance.
     */
    public XMLUnitTagSupport() {
    }

    /**
     * Creates a new SAXReader backed by an XMLReader from Commons Secure XML.
     *
     * @return a new SAXReader that does not fetch external entities.
     * @throws IllegalStateException if no XML reader can be created.
     */
    protected static SAXReader createSecureSAXReader() {
        // dom4j builds its reader through JAXP internally; hand it one from the secure factory instead.
        try {
            final SAXReader reader = new SAXReader(SecureSAXParserFactory.newNSInstance().newSAXParser().getXMLReader());
            // Without an explicit EntityResolver, SAXReader installs one at read time that fetches every system ID.
            // Resolving nothing instead hands each lookup to the ignore-all floor of Commons Secure XML.
            reader.setEntityResolver((publicId, systemId) -> null);
            return reader;
        } catch (final ParserConfigurationException | SAXException e) {
            // Current JAXP implementations fail eagerly while the factory is configured, so these
            // checked exceptions are not thrown in practice.
            throw new IllegalStateException("Unable to create a new XML reader", e);
        }
    }

    /** The SAXReader used to parser the document */
    private SAXReader saxReader;

    /**
     * Factory method to create a new SAXReader
     *
     * @return the new SAX reader.
     */
    protected abstract SAXReader createSAXReader();

    /**
     * Gets the SAXReader used for parsing, creating one lazily if need be.
     *
     * @return The SAXReader used for parsing, creating one lazily if need be
     */
    public SAXReader getSAXReader() {
        if (saxReader == null) {
            saxReader = createSAXReader();
        }
        return saxReader;
    }

    /**
     * Parses the given source
     *
     * @param source the input source.
     * @return the parsed document.
     * @throws JellyTagException if the tag cannot be evaluated.
     */
    protected Document parse(final Object source) throws JellyTagException {
        try {
            if (source instanceof Document) {
                return (Document) source;
            }
            if (source instanceof String) {
                final String uri = (String) source;
                final InputStream in = context.getResourceAsStream(uri);
                return getSAXReader().read(in, uri);
            }
            if (source instanceof Reader) {
                return getSAXReader().read((Reader) source);
            }
            if (source instanceof InputStream) {
                return getSAXReader().read((InputStream) source);
            }
            if (source instanceof URL) {
                return getSAXReader().read((URL) source);
            }
            throw new IllegalArgumentException(
                "Invalid source argument. Must be a Document, String, Reader, InputStream or URL."
                    + " Was type: "
                    + source.getClass().getName()
                    + " with value: "
                    + source);
        }
        catch (final DocumentException e) {
            throw new JellyTagException(e);
        }
    }

    /**
     * Parses the body of this tag and returns the parsed document
     *
     * @return the parsed document.
     * @throws JellyTagException if the tag body cannot be evaluated.
     */
    protected Document parseBody() throws JellyTagException {
        final SAXContentHandler handler = new SAXContentHandler();
        final XMLOutput newOutput = new XMLOutput(handler);
        try {
            handler.startDocument();
            invokeBody(newOutput);
            handler.endDocument();
        }
        catch (final SAXException e) {
            throw new JellyTagException(e);
        }
        return handler.getDocument();
    }

    /**
     * Sets the SAXReader used for parsing
     *
     * @param saxReader the SAXReader used for parsing.
     */
    public void setSAXReader(final SAXReader saxReader) {
        this.saxReader = saxReader;
    }
}
