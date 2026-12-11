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
package org.apache.commons.jelly.tags.core;

import java.io.StringReader;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

import org.apache.commons.jelly.JellyTagException;
import org.apache.commons.jelly.MissingAttributeException;
import org.apache.commons.jelly.Script;
import org.apache.commons.jelly.TagSupport;
import org.apache.commons.jelly.XMLOutput;
import org.apache.commons.jelly.parser.XMLParser;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.commons.xml.secure.SecureSAXParserFactory;
import org.xml.sax.ContentHandler;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.XMLReader;

/**
 * Parses the output of this tags body or of a given String as a Jelly script
 * then either outputting the Script as a variable or executing the script.
 */
public class ParseTag extends TagSupport {

    /** The Log to which logging calls will be made. */
    private static final Log log = LogFactory.getLog(ParseTag.class);

    /** The variable that will be generated for the document */
    private String var;

    /** The markup text to be parsed */
    private String text;

    /** The XMLReader used to parser the document */
    private XMLReader xmlReader;

    /** The Jelly parser */
    private XMLParser jellyParser;

    /**
     * Constructs a new {@code ParseTag} instance.
     */
    public ParseTag() {
    }

    // Tag interface
    //-------------------------------------------------------------------------

    /**
     * Factory method to create a new Jelly parser
     * @return XMLParser
     */
    protected XMLParser createJellyParser() {
        final XMLParser answer = new XMLParser();
        answer.setContext(context);
        return answer;
    }

    /**
     * Factory method to create a new XMLReader
     *
     * @return the new XML reader.
     * @throws ParserConfigurationException if an XML parser cannot be configured.
     * @throws SAXException if XML processing fails.
     */
    protected XMLReader createXMLReader() throws ParserConfigurationException, SAXException {
        final SAXParserFactory factory = SecureSAXParserFactory.newNSInstance();
        final SAXParser parser = factory.newSAXParser();
        return parser.getXMLReader();
    }

    /* (non-Javadoc)
     * @see org.apache.commons.jelly.Tag#doTag(org.apache.commons.jelly.XMLOutput)
     */
    @Override
    public void doTag(final XMLOutput output)
        throws MissingAttributeException, JellyTagException {

        final String text = getText();
        if (text != null) {
            parseText(text);
        }
        else {
            parseBody(output);
        }

        final Script script = getJellyParser().getScript();
        if (var != null) {
            context.setVariable(var, script);
        }
        else {
            // invoke the script
            script.run(context, output);
        }
    }

    /**
     * Gets the jelly parser.
     *
     * @return XMLParser
     */
    public XMLParser getJellyParser() {
        if (jellyParser == null) {
            jellyParser = createJellyParser();
        }
        return jellyParser;
    }

    /**
     * Returns the text to be parsed
     * @return String
     */
    public String getText() {
        return text;
    }

    /**
     * The variable name that will be used for the Document variable created
     *
     * @return the var.
     */
    public String getVar() {
        return var;
    }

    /**
     * Gets the XMLReader used for parsing, creating one lazily if need be.
     *
     * @return The XMLReader used for parsing, creating one lazily if need be
     * @throws ParserConfigurationException if an XML parser cannot be configured.
     * @throws SAXException if XML processing fails.
     */
    public XMLReader getXMLReader() throws ParserConfigurationException, SAXException {
        if (xmlReader == null) {
            xmlReader = createXMLReader();
        }
        return xmlReader;
    }

    /**
     * Parses the body of this tag and returns the parsed document
     *
     * @param output the XML output destination.
     * @throws JellyTagException if the tag body cannot be evaluated.
     */
    protected void parseBody(final XMLOutput output) throws JellyTagException {
        final ContentHandler handler = getJellyParser();
        final XMLOutput newOutput = new XMLOutput(handler);

        try {
            handler.startDocument();
            invokeBody(newOutput);
            handler.endDocument();
        }
        catch (final SAXException e) {
            throw new JellyTagException(e);
        }
    }

    /**
     * Parses the give piece of text as being markup
     *
     * @param text the text to process.
     * @throws JellyTagException if the tag cannot be evaluated.
     */
    protected void parseText(final String text) throws JellyTagException {
        if ( log.isDebugEnabled() ) {
            log.debug( "About to parse: " + text );
        }

        try {
            final XMLReader xmlReader = getXMLReader();
            xmlReader.setContentHandler(getJellyParser());
            xmlReader.parse( new InputSource( new StringReader( text ) ) );
        }
        catch (final Exception e) {
            throw new JellyTagException(e);
        }
    }

    /**
     * Sets the jellyParser.
     * @param jellyParser The jellyParser to set
     */
    public void setJellyParser(final XMLParser jellyParser) {
        this.jellyParser = jellyParser;
    }

    /**
     * Sets the text to be parsed by this parser
     * @param text The text to be parsed by this parser
     */
    public void setText(final String text) {
        this.text = text;
    }

    /**
     * Sets the variable name that will be used for the Document variable created
     *
     * @param var the variable name that will be used for the Document variable created.
     */
    public void setVar(final String var) {
        this.var = var;
    }

    /**
     * Sets the XMLReader used for parsing
     *
     * @param xmlReader the XMLReader used for parsing.
     */
    public void setXMLReader(final XMLReader xmlReader) {
        this.xmlReader = xmlReader;
    }
}
