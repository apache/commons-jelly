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

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.beanutils.BasicDynaClass;
import org.apache.commons.beanutils.DynaBean;
import org.apache.commons.beanutils.DynaClass;
import org.apache.commons.beanutils.DynaProperty;
import org.apache.commons.jelly.expression.ConstantExpression;
import org.apache.commons.jelly.impl.Attribute;
import org.apache.commons.jelly.impl.DynaBeanAdapter;
import org.apache.commons.jelly.impl.DynamicBeanTag;
import org.apache.commons.jelly.impl.DynamicDynaBeanTag;
import org.apache.commons.jelly.impl.ScriptBlock;

import junit.framework.TestCase;

/**
 * Tests that legacy dynamic beans and BeanUtils 2 beans share live tag attributes.
 */
public class TestDynaBeanCompatibility extends TestCase {

    /**
     * A tag with the constructor signatures used by both versions of BeanUtils.
     */
    public static class BeanTag extends DynaBeanTagSupport {

        /**
         * Constructs a legacy tag fixture.
         *
         * @param bean the legacy bean.
         * @deprecated Exercises the legacy superclass constructor.
         */
        @Deprecated
        public BeanTag(final DynaBean bean) {
            super(bean);
        }

        /**
         * Constructs a modern tag fixture.
         *
         * @param bean the modern bean.
         */
        public BeanTag(final org.apache.commons.beanutils2.DynaBean bean) {
            super(bean);
        }

        @Override
        public void doTag(final XMLOutput output) {
        }
    }

    /**
     * A fixture that supplies attributes through the legacy getter override.
     */
    private static class GetterTag extends DynaBeanTagSupport {
        /**
         * The bean supplied by the legacy getter.
         */
        private final DynaBean bean;

        /**
         * Constructs a tag with a legacy getter override.
         *
         * @param bean the bean returned by the getter.
         */
        private GetterTag(final DynaBean bean) {
            this.bean = bean;
        }

        @Override
        public void doTag(final XMLOutput output) {
        }

        /**
         * Gets the fixture's bean.
         *
         * @return the bean.
         * @deprecated Exercises legacy getter dispatch.
         */
        @Deprecated
        @Override
        public DynaBean getDynaBean() {
            return bean;
        }
    }

    /**
     * Creates a legacy dynamic class with simple, indexed, and mapped properties.
     *
     * @return the dynamic class.
     */
    private DynaClass createLegacyClass() {
        return new BasicDynaClass("legacy", null, new DynaProperty[] {
            new DynaProperty("value", String.class),
            new DynaProperty("indexed", String[].class),
            new DynaProperty("mapped", Map.class, String.class)
        });
    }

    /**
     * Creates a modern dynamic class with simple, indexed, and mapped properties.
     *
     * @return the dynamic class.
     */
    private org.apache.commons.beanutils2.DynaClass createModernClass() {
        return new org.apache.commons.beanutils2.BasicDynaClass("modern", null, new org.apache.commons.beanutils2.DynaProperty[] {
            new org.apache.commons.beanutils2.DynaProperty("value", String.class),
            new org.apache.commons.beanutils2.DynaProperty("indexed", String[].class),
            new org.apache.commons.beanutils2.DynaProperty("mapped", Map.class, String.class)
        });
    }

    /**
     * Invokes the legacy getter by its original signature.
     *
     * @param tag the tag to inspect.
     * @return the legacy bean.
     * @throws Exception if the getter cannot be invoked.
     */
    private DynaBean getLegacyBean(final DynaBeanTagSupport tag) throws Exception {
        return (DynaBean) DynaBeanTagSupport.class.getMethod("getDynaBean").invoke(tag);
    }

    /**
     * Tests the legacy constructor, setter, and backing bean identity.
     *
     * @throws Exception if the legacy API fails.
     */
    public void testLegacyConstructorAndSetter() throws Exception {
        final DynaBean bean = createLegacyClass().newInstance();
        final BeanTag tag = BeanTag.class.getConstructor(DynaBean.class).newInstance(bean);
        assertSame(bean, getLegacyBean(tag));
        assertEquals(String.class, tag.getAttributeType("value"));
        assertEquals(Object.class, tag.getAttributeType("unknown"));
        tag.setAttribute("value", "first");
        assertEquals("first", bean.get("value"));
        final DynaBean replacement = createLegacyClass().newInstance();
        DynaBeanTagSupport.class.getMethod("setDynaBean", DynaBean.class).invoke(tag, replacement);
        tag.setAttribute("value", "second");
        assertSame(replacement, getLegacyBean(tag));
        assertEquals("second", replacement.get("value"));
        assertEquals("first", bean.get("value"));
        DynaBeanTagSupport.class.getMethod("setDynaBean", DynaBean.class).invoke(tag, new Object[] {null});
        assertNull(tag.getDynaBean2());
    }

    /**
     * Tests attribute access through an existing legacy getter override.
     *
     * @throws Exception if attribute access fails.
     */
    public void testLegacyGetterOverride() throws Exception {
        final DynaBean bean = createLegacyClass().newInstance();
        final GetterTag tag = new GetterTag(bean);
        assertEquals(String.class, tag.getAttributeType("value"));
        tag.setAttribute("value", "overridden");
        assertEquals("overridden", bean.get("value"));
    }

    /**
     * Tests shared attributes and null values through the modern API.
     *
     * @throws Exception if bean access fails.
     */
    public void testModernConstructorAndSetter() throws Exception {
        final org.apache.commons.beanutils2.DynaBean bean = createModernClass().newInstance();
        final BeanTag tag = new BeanTag(bean);
        assertSame(bean, tag.getDynaBean2());
        getLegacyBean(tag).set("value", "legacy write");
        assertEquals("legacy write", bean.get("value"));
        final org.apache.commons.beanutils2.DynaBean replacement = createModernClass().newInstance();
        tag.setDynaBean(replacement);
        tag.setAttribute("value", "modern write");
        assertSame(replacement, tag.getDynaBean2());
        assertEquals("modern write", getLegacyBean(tag).get("value"));
        tag.setDynaBean((org.apache.commons.beanutils2.DynaBean) null);
        assertNull(getLegacyBean(tag));
    }

    /**
     * Tests all property operations and metadata through a modern view of a legacy bean.
     *
     * @throws Exception if bean creation fails.
     */
    public void testLegacyBeanAdapter() throws Exception {
        final DynaBean legacy = createLegacyClass().newInstance();
        legacy.set("indexed", new String[2]);
        legacy.set("mapped", new HashMap<String, String>());
        final org.apache.commons.beanutils2.DynaBean modern = DynaBeanAdapter.toBeanUtils2(legacy);
        modern.set("value", "simple");
        modern.set("indexed", 1, "indexed");
        modern.set("mapped", "key", "mapped");
        assertEquals("simple", legacy.get("value"));
        assertEquals("simple", modern.get("value"));
        assertEquals("indexed", legacy.get("indexed", 1));
        assertEquals("indexed", modern.get("indexed", 1));
        assertEquals("mapped", legacy.get("mapped", "key"));
        assertEquals("mapped", modern.get("mapped", "key"));
        assertTrue(modern.contains("mapped", "key"));
        modern.remove("mapped", "key");
        assertFalse(legacy.contains("mapped", "key"));
        assertSame(legacy, DynaBeanAdapter.toBeanUtils1(modern));
        assertEquals("legacy", modern.getDynaClass().getName());
        assertEquals(3, modern.getDynaClass().getDynaProperties().length);
        assertEquals(String.class, modern.getDynaClass().getDynaProperty("mapped").getContentType());
        assertTrue(modern.getDynaClass().getDynaProperty("indexed").isIndexed());
        assertNull(modern.getDynaClass().getDynaProperty("unknown"));
        assertSame(legacy.getDynaClass(), DynaBeanAdapter.toBeanUtils1(modern.getDynaClass().newInstance()).getDynaClass());
    }

    /**
     * Tests all property operations and metadata through a legacy view of a modern bean.
     *
     * @throws Exception if bean creation fails.
     */
    public void testModernBeanAdapter() throws Exception {
        final org.apache.commons.beanutils2.DynaBean modern = createModernClass().newInstance();
        modern.set("indexed", new String[2]);
        modern.set("mapped", new HashMap<String, String>());
        final DynaBean legacy = DynaBeanAdapter.toBeanUtils1(modern);
        legacy.set("value", "simple");
        legacy.set("indexed", 1, "indexed");
        legacy.set("mapped", "key", "mapped");
        assertEquals("simple", modern.get("value"));
        assertEquals("simple", legacy.get("value"));
        assertEquals("indexed", modern.get("indexed", 1));
        assertEquals("indexed", legacy.get("indexed", 1));
        assertEquals("mapped", modern.get("mapped", "key"));
        assertEquals("mapped", legacy.get("mapped", "key"));
        assertTrue(legacy.contains("mapped", "key"));
        legacy.remove("mapped", "key");
        assertFalse(modern.contains("mapped", "key"));
        assertSame(modern, DynaBeanAdapter.toBeanUtils2(legacy));
        assertEquals("modern", legacy.getDynaClass().getName());
        assertEquals(3, legacy.getDynaClass().getDynaProperties().length);
        assertEquals(String.class, legacy.getDynaClass().getDynaProperty("mapped").getContentType());
        assertTrue(legacy.getDynaClass().getDynaProperty("indexed").isIndexed());
        assertNull(legacy.getDynaClass().getDynaProperty("unknown"));
        assertSame(modern.getDynaClass(), DynaBeanAdapter.toBeanUtils2(legacy.getDynaClass()));
        assertSame(modern.getDynaClass(), DynaBeanAdapter.toBeanUtils2(legacy.getDynaClass().newInstance()).getDynaClass());
    }

    /**
     * Runs a dynamic tag and verifies the identity of the exported bean.
     *
     * @param tag the tag to run.
     * @throws Exception if the tag fails.
     */
    private void runDynamicTag(final DynamicDynaBeanTag tag) throws Exception {
        tag.setContext(new JellyContext());
        tag.setBody(new ScriptBlock());
        tag.setAttribute("var", "result");
        tag.doTag(XMLOutput.createDummyXMLOutput());
        assertSame(tag.getBean(), tag.getContext().getVariable("result"));
    }

    /**
     * Tests default attributes, export, and reuse of a legacy dynamic tag.
     *
     * @throws Exception if the tag fails.
     */
    public void testLegacyDynamicTag() throws Exception {
        final Attribute attribute = new Attribute();
        attribute.setName("value");
        attribute.setDefaultValue(new ConstantExpression("default"));
        final DynamicDynaBeanTag tag = DynamicDynaBeanTag.class.getConstructor(DynaClass.class, Map.class, String.class)
                .newInstance(createLegacyClass(), Collections.singletonMap("value", attribute), "var");
        runDynamicTag(tag);
        assertTrue(tag.getBean() instanceof DynaBean);
        assertSame(getLegacyBean(tag), tag.getBean());
        assertEquals("default", ((DynaBean) tag.getBean()).get("value"));
        final Object previous = tag.getBean();
        tag.setContext(new JellyContext());
        assertNotSame(previous, tag.getBean());
    }

    /**
     * Tests export and reuse of a modern dynamic tag.
     *
     * @throws Exception if the tag fails.
     */
    public void testModernDynamicTag() throws Exception {
        final DynamicDynaBeanTag tag = new DynamicDynaBeanTag(createModernClass(), Collections.emptyMap(), "var");
        tag.setContext(new JellyContext());
        tag.setAttribute("value", "discarded when reused");
        runDynamicTag(tag);
        assertTrue(tag.getBean() instanceof org.apache.commons.beanutils2.DynaBean);
        assertSame(tag.getDynaBean2(), tag.getBean());
        assertNull(((org.apache.commons.beanutils2.DynaBean) tag.getBean()).get("value"));
        tag.setAttribute("value", "explicit");
        assertEquals("explicit", getLegacyBean(tag).get("value"));
    }

    /**
     * Tests inherited legacy bean access on a dynamic JavaBean tag.
     *
     * @throws Exception if the tag fails.
     */
    public void testDynamicBeanTagLegacyAccess() throws Exception {
        final DynamicBeanTag tag = new DynamicBeanTag(Attribute.class, Collections.emptyMap(), "var", null);
        tag.setContext(new JellyContext());
        tag.setAttribute("name", "converted");
        assertEquals("converted", getLegacyBean(tag).get("name"));
        getLegacyBean(tag).set("name", "legacy write");
        assertEquals("legacy write", ((Attribute) tag.getBean()).getName());
    }
}
