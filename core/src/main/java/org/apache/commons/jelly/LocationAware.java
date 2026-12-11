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

package org.apache.commons.jelly;

/**
 * <p>{@code LocationAware} represents a Tag or Exception which is location aware.
 * That is to say it is capable of recording where in a Jelly script a tag or exception
 * is used which can aid debugging and tracing.</p>
 */

public interface LocationAware {

    /**
     * Gets the column number of the tag.
     *
     * @return The column number of the tag
     */
    int getColumnNumber();

    /**
     * Gets the element name which caused the problem.
     *
     * @return The element name which caused the problem
     */
    String getElementName();

    /**
     * Gets the Jelly file which caused the problem.
     *
     * @return The Jelly file which caused the problem
     */
    String getFileName();

    /**
     * Gets the line number of the tag.
     *
     * @return The line number of the tag
     */
    int getLineNumber();

    /**
     * Sets the column number of the tag
     *
     * @param columnNumber the column number of the tag.
     */
    void setColumnNumber(int columnNumber);

    /**
     * Sets the element name which caused the problem
     *
     * @param elementName the element name which caused the problem.
     */
    void setElementName(String elementName);

    /**
     * Sets the Jelly file which caused the problem
     *
     * @param fileName the Jelly file which caused the problem.
     */
    void setFileName(String fileName);

    /**
     * Sets the line number of the tag
     *
     * @param lineNumber the line number of the tag.
     */
    void setLineNumber(int lineNumber);
}
