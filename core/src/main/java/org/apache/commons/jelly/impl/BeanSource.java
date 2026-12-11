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

import org.apache.commons.jelly.JellyTagException;

/**
 * A tag which is associated with a JavaBean, such as a {@link DynamicBeanTag}
 */
public interface BeanSource {

    /**
     * Gets the bean to which this tag is associated.
     *
     * @return The bean to which this tag is associated
     * @throws JellyTagException if the requested object cannot be obtained.
     */
    Object getBean() throws JellyTagException;
}
