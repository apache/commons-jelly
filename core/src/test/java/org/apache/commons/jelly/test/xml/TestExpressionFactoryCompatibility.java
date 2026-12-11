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

package org.apache.commons.jelly.test.xml;

import org.apache.commons.jelly.expression.ExpressionFactory;
import org.apache.commons.jelly.expression.jexl.JexlExpressionFactory;
import org.apache.commons.jelly.parser.XMLParser;

import junit.framework.TestCase;

/**
 * Tests the restored parser getter and dispatch to existing subclass overrides.
 */
public class TestExpressionFactoryCompatibility extends TestCase {

    /**
     * Tests lazy initialization and replacement of the default expression factory.
     *
     * @throws Exception if the legacy getter cannot be invoked.
     */
    public void testDefaultFactory() throws Exception {
        final XMLParser parser = new XMLParser();
        final Object factory = XMLParser.class.getMethod("getExpressionFactory").invoke(parser);
        assertTrue(factory instanceof JexlExpressionFactory);
        assertSame(factory, parser.getExpressionFactory(null));
        final ExpressionFactory replacement = new JexlExpressionFactory();
        parser.setExpressionFactory(replacement);
        assertSame(replacement, XMLParser.class.getMethod("getExpressionFactory").invoke(parser));
    }

    /**
     * Tests dispatch to a legacy getter override from the tag-aware lookup.
     */
    public void testLegacyOverride() {
        final ExpressionFactory customFactory = new JexlExpressionFactory();
        final XMLParser parser = new XMLParser() {
            /**
             * Gets the fixture's expression factory.
             *
             * @return the factory.
             * @deprecated Exercises legacy getter dispatch.
             */
            @Deprecated
            @Override
            public ExpressionFactory getExpressionFactory() {
                return customFactory;
            }
        };
        assertSame(customFactory, parser.getExpressionFactory(null));
    }
}
