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

/**
 * Adapts dynamic beans between BeanUtils 1.x and BeanUtils 2 without copying their values.
 *
 * @since 1.1.0
 */
public final class DynaBeanAdapter {

    /**
     * Prevents instantiation.
     */
    private DynaBeanAdapter() {
    }

    /**
     * Gets a BeanUtils 1.x view of a bean.
     *
     * @param delegate the bean to adapt, or null.
     * @return a live view, the original object when unwrapping an adapter, or null.
     */
    public static org.apache.commons.beanutils.DynaBean toBeanUtils1(final org.apache.commons.beanutils2.DynaBean delegate) {
        if (delegate == null) {
            return null;
        }
        if (delegate instanceof DynaBean2Adapter) {
            return ((DynaBean2Adapter) delegate).delegate;
        }
        return new DynaBean1Adapter(delegate);
    }

    /**
     * Gets a BeanUtils 1.x view of a dynamic class.
     *
     * @param delegate the dynamic class to adapt, or null.
     * @return a live view, the original object when unwrapping an adapter, or null.
     */
    private static org.apache.commons.beanutils.DynaClass toBeanUtils1(final org.apache.commons.beanutils2.DynaClass delegate) {
        if (delegate == null) {
            return null;
        }
        if (delegate instanceof DynaClass2Adapter) {
            return ((DynaClass2Adapter) delegate).delegate;
        }
        return new DynaClass1Adapter(delegate);
    }

    /**
     * Gets a BeanUtils 2 view of a bean.
     *
     * @param delegate the bean to adapt, or null.
     * @return a live view, the original object when unwrapping an adapter, or null.
     */
    public static org.apache.commons.beanutils2.DynaBean toBeanUtils2(final org.apache.commons.beanutils.DynaBean delegate) {
        if (delegate == null) {
            return null;
        }
        if (delegate instanceof DynaBean1Adapter) {
            return ((DynaBean1Adapter) delegate).delegate;
        }
        return new DynaBean2Adapter(delegate);
    }

    /**
     * Gets a BeanUtils 2 view of a dynamic class.
     *
     * @param delegate the dynamic class to adapt, or null.
     * @return a live view, the original object when unwrapping an adapter, or null.
     */
    public static org.apache.commons.beanutils2.DynaClass toBeanUtils2(final org.apache.commons.beanutils.DynaClass delegate) {
        if (delegate == null) {
            return null;
        }
        if (delegate instanceof DynaClass1Adapter) {
            return ((DynaClass1Adapter) delegate).delegate;
        }
        return new DynaClass2Adapter(delegate);
    }

    /**
     * A live BeanUtils 1 view of a BeanUtils 2 bean.
     */
    private static final class DynaBean1Adapter implements org.apache.commons.beanutils.DynaBean {

        /**
         * The bean whose values are exposed by this view.
         */
        private final org.apache.commons.beanutils2.DynaBean delegate;

        /**
         * Constructs a bean view.
         *
         * @param delegate the underlying bean.
         */
        private DynaBean1Adapter(final org.apache.commons.beanutils2.DynaBean delegate) {
            this.delegate = delegate;
        }

        @Override
        public boolean contains(final String name, final String key) {
            return delegate.contains(name, key);
        }

        @Override
        public Object get(final String name) {
            return delegate.get(name);
        }

        @Override
        public Object get(final String name, final int index) {
            return delegate.get(name, index);
        }

        @Override
        public Object get(final String name, final String key) {
            return delegate.get(name, key);
        }

        @Override
        public void remove(final String name, final String key) {
            delegate.remove(name, key);
        }

        @Override
        public void set(final String name, final Object value) {
            delegate.set(name, value);
        }

        @Override
        public void set(final String name, final int index, final Object value) {
            delegate.set(name, index, value);
        }

        @Override
        public void set(final String name, final String key, final Object value) {
            delegate.set(name, key, value);
        }

        @Override
        public org.apache.commons.beanutils.DynaClass getDynaClass() {
            return toBeanUtils1(delegate.getDynaClass());
        }
    }

    /**
     * A live BeanUtils 1 view of a BeanUtils 2 dynamic class.
     */
    private static final class DynaClass1Adapter implements org.apache.commons.beanutils.DynaClass {

        /**
         * The dynamic class whose metadata and instances are adapted.
         */
        private final org.apache.commons.beanutils2.DynaClass delegate;

        /**
         * Constructs a dynamic class view.
         *
         * @param delegate the underlying dynamic class.
         */
        private DynaClass1Adapter(final org.apache.commons.beanutils2.DynaClass delegate) {
            this.delegate = delegate;
        }

        /**
         * Adapts a property descriptor, retaining its type and content type.
         *
         * @param property the property descriptor, or null.
         * @return the adapted descriptor, or null.
         */
        private org.apache.commons.beanutils.DynaProperty adapt(final org.apache.commons.beanutils2.DynaProperty property) {
            return property == null ? null : new org.apache.commons.beanutils.DynaProperty(property.getName(), property.getType(), property.getContentType());
        }

        @Override
        public org.apache.commons.beanutils.DynaProperty[] getDynaProperties() {
            final org.apache.commons.beanutils2.DynaProperty[] properties = delegate.getDynaProperties();
            final org.apache.commons.beanutils.DynaProperty[] result = new org.apache.commons.beanutils.DynaProperty[properties.length];
            for (int i = 0; i < properties.length; i++) {
                result[i] = adapt(properties[i]);
            }
            return result;
        }

        @Override
        public org.apache.commons.beanutils.DynaProperty getDynaProperty(final String name) {
            return adapt(delegate.getDynaProperty(name));
        }

        @Override
        public String getName() {
            return delegate.getName();
        }

        @Override
        public org.apache.commons.beanutils.DynaBean newInstance() throws IllegalAccessException, InstantiationException {
            return toBeanUtils1(delegate.newInstance());
        }
    }

    /**
     * A live BeanUtils 2 view of a BeanUtils 1 bean.
     */
    private static final class DynaBean2Adapter implements org.apache.commons.beanutils2.DynaBean {

        /**
         * The bean whose values are exposed by this view.
         */
        private final org.apache.commons.beanutils.DynaBean delegate;

        /**
         * Constructs a bean view.
         *
         * @param delegate the underlying bean.
         */
        private DynaBean2Adapter(final org.apache.commons.beanutils.DynaBean delegate) {
            this.delegate = delegate;
        }

        @Override
        public boolean contains(final String name, final String key) {
            return delegate.contains(name, key);
        }

        @Override
        public Object get(final String name) {
            return delegate.get(name);
        }

        @Override
        public Object get(final String name, final int index) {
            return delegate.get(name, index);
        }

        @Override
        public Object get(final String name, final String key) {
            return delegate.get(name, key);
        }

        @Override
        public void remove(final String name, final String key) {
            delegate.remove(name, key);
        }

        @Override
        public void set(final String name, final Object value) {
            delegate.set(name, value);
        }

        @Override
        public void set(final String name, final int index, final Object value) {
            delegate.set(name, index, value);
        }

        @Override
        public void set(final String name, final String key, final Object value) {
            delegate.set(name, key, value);
        }

        @Override
        public org.apache.commons.beanutils2.DynaClass getDynaClass() {
            return toBeanUtils2(delegate.getDynaClass());
        }
    }

    /**
     * A live BeanUtils 2 view of a BeanUtils 1 dynamic class.
     */
    private static final class DynaClass2Adapter implements org.apache.commons.beanutils2.DynaClass {

        /**
         * The dynamic class whose metadata and instances are adapted.
         */
        private final org.apache.commons.beanutils.DynaClass delegate;

        /**
         * Constructs a dynamic class view.
         *
         * @param delegate the underlying dynamic class.
         */
        private DynaClass2Adapter(final org.apache.commons.beanutils.DynaClass delegate) {
            this.delegate = delegate;
        }

        /**
         * Adapts a property descriptor, retaining its type and content type.
         *
         * @param property the property descriptor, or null.
         * @return the adapted descriptor, or null.
         */
        private org.apache.commons.beanutils2.DynaProperty adapt(final org.apache.commons.beanutils.DynaProperty property) {
            return property == null ? null : new org.apache.commons.beanutils2.DynaProperty(property.getName(), property.getType(), property.getContentType());
        }

        @Override
        public org.apache.commons.beanutils2.DynaProperty[] getDynaProperties() {
            final org.apache.commons.beanutils.DynaProperty[] properties = delegate.getDynaProperties();
            final org.apache.commons.beanutils2.DynaProperty[] result = new org.apache.commons.beanutils2.DynaProperty[properties.length];
            for (int i = 0; i < properties.length; i++) {
                result[i] = adapt(properties[i]);
            }
            return result;
        }

        @Override
        public org.apache.commons.beanutils2.DynaProperty getDynaProperty(final String name) {
            return adapt(delegate.getDynaProperty(name));
        }

        @Override
        public String getName() {
            return delegate.getName();
        }

        @Override
        public org.apache.commons.beanutils2.DynaBean newInstance() throws IllegalAccessException, InstantiationException {
            return toBeanUtils2(delegate.newInstance());
        }
    }

}
