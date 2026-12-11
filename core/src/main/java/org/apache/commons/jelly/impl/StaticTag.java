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
package org.apache.commons.jelly.impl;

import org.apache.commons.jelly.DynaTagSupport;
import org.apache.commons.jelly.JellyTagException;
import org.apache.commons.jelly.XMLOutput;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.AttributesImpl;

/**
 * <p>{@code StaticTag} represents a static XML element
 * which echos itself to XMLOutput when it is invoked.</p>
 */

public class StaticTag extends DynaTagSupport {

    /** The namespace URI */
    private String uri;

    /** The qualified name */
    private String qualifiedName;

    /** The local name */
    private String localName;

    /** The XML Attributes */
    private final AttributesImpl attributes = new AttributesImpl();

    /**
     * Constructs a new {@code StaticTag} instance.
     */
    public StaticTag() {
    }

    /**
     * Constructs a new {@code StaticTag} instance.
     *
     * @param uri the namespace URI.
     * @param localName the local element name.
     * @param qualifiedName the qualified element name.
     */
    public StaticTag(final String uri, final String localName, final String qualifiedName) {
        this.uri = uri;
        this.localName = localName;
        this.qualifiedName = qualifiedName;
    }

    // Tag interface
    //-------------------------------------------------------------------------
    @Override
    public void doTag(final XMLOutput output) throws JellyTagException {
        try {
            output.startElement(uri, localName, qualifiedName, attributes);
            invokeBody(output);
            output.endElement(uri, localName, qualifiedName);
        } catch (final SAXException e) {
            throw new JellyTagException(e);
        } finally {
            attributes.clear();
        }
    }

    /**
     * Gets the local name.
     *
     * @return the local name.
     */
    public String getLocalName() {
        return localName;
    }

    /**
     * Gets the qualified XML element name.
     *
     * @return the qualified XML element name.
     */
    public String getQName() {
        return qualifiedName;
    }

    // Properties
    //-------------------------------------------------------------------------
    /**
     * Gets the namespace URI.
     *
     * @return the namespace URI.
     */
    public String getUri() {
        return uri;
    }

    // DynaTag interface
    //-------------------------------------------------------------------------
    @Override
    public void setAttribute(final String name, final Object value) throws JellyTagException {
        // ### we'll assume that all attributes are in no namespace!
        // ### this is severely limiting!
        // ### - Tag attributes should allow for namespace aware
        final int index = attributes.getIndex("", name);
        if (index >= 0) {
            attributes.removeAttribute(index);
        }
        // treat null values as no attribute
        if (value != null) {
            attributes.addAttribute("", name, name, "CDATA", value.toString());
        }
    }

    /**
     * Sets the attribute.
     *
     * @param name the attribute name.
     * @param prefix the namespace prefix.
     * @param nsURI the namespace URI.
     * @param value the value to use.
     */
    public void setAttribute(final String name, final String prefix, final String nsURI, final Object value) {
        if (value == null) {
            return;
        }
        if (prefix != null && prefix.length() > 0) {
            attributes.addAttribute(nsURI, name, prefix + ":" + name, "CDATA", value.toString());
        } else {
            attributes.addAttribute("", name, name, "CDATA", value.toString());
        }
    }

    /**
     * Sets the local name.
     *
     * @param localName the local name.
     */
    public void setLocalName(String localName) {
        this.localName = localName;
        // FIXME This just doesn't seem right or work...
        if (qualifiedName == null || !qualifiedName.endsWith(localName)) {
            localName = qualifiedName;
        }
    }

    /**
     * Sets the qualified XML element name.
     *
     * @param qualifiedName the qualified XML element name.
     */
    public void setQName(final String qualifiedName) {
        this.qualifiedName = qualifiedName;
        final int idx = qualifiedName.indexOf(':');
        if (idx >= 0) {
            this.localName = qualifiedName.substring(idx + 1);
        }
        else {
            this.localName = qualifiedName;
        }
    }

    /**
     * Sets the namespace URI.
     *
     * @param uri the namespace URI.
     */
    public void setUri(final String uri) {
        this.uri = uri;
    }

    @Override
    public String toString() {
        return super.toString() + "[qname=" + qualifiedName + ";attributes=" + attributes + "]";
    }
}
