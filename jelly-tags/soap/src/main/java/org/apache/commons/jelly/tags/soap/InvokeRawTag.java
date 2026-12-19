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

import java.io.IOException;

import org.apache.commons.jelly.JellyTagException;
import org.apache.commons.jelly.MissingAttributeException;
import org.apache.commons.jelly.TagSupport;
import org.apache.commons.jelly.XMLOutput;
import org.apache.commons.jelly.tags.http.LegacyHttpClient;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.params.HttpClientParams;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.InputStreamEntity;
import org.apache.http.util.EntityUtils;

/**
 * Invokes a web service
 *
 */
public class InvokeRawTag extends TagSupport
{

    private String var;
    private String endpoint = null;
    private String soapAction;

    /**
     * Constructs a new {@code InvokeRawTag} instance.
     */
    public InvokeRawTag()
    {
    }

    // Tag interface
    //-------------------------------------------------------------------------
    @Override
    public void doTag(final XMLOutput output)
        throws MissingAttributeException, JellyTagException
    {
        if (endpoint == null)
        {
            throw new MissingAttributeException("endpoint");
        }

        final String request = getBodyText();

        String answer = null;
        try
        {
            // Prepare HTTP post
            final HttpPost post = new HttpPost(endpoint);

            // Request content is streamed from the input stream with a known length
            final InputStreamEntity entity = new InputStreamEntity(
                new StringInputStream(request), request.length());
            // Specify content type and encoding
            // If content encoding is not explicitly specified
            // ISO-8859-1 is assumed
            entity.setContentType("text/xml; charset=ISO-8859-1");
            post.setEntity(entity);

            // Set the SOAPAction header
            if ( soapAction == null )
            {
                post.setHeader( "SOAPAction", "");
            }
            else
            {
                post.setHeader( "SOAPAction", soapAction);
            }

            // Get HTTP client
            // Commons HttpClient 2.0 ran in non-strict mode (lenient status line parsing, as
            // provided by LegacyHttpClient) and never followed redirects on its own.
            final HttpClient httpclient = new LegacyHttpClient();
            HttpClientParams.setRedirecting(httpclient.getParams(), false);
            try
            {
                // Execute request
                final HttpResponse response = httpclient.execute(post);
                answer = response.getEntity() == null ? null
                    : EntityUtils.toString(response.getEntity());
            }
            finally
            {
                // Release the connection resources
                httpclient.getConnectionManager().shutdown();
            }
        }
        catch (final IOException e)
        {
            throw new JellyTagException(e);
        }

        if (var == null) {
            // should turn the answer into XML events...
            throw new JellyTagException(
                "Not implemented yet; should stream results as XML events. Results: "
                    + answer);
        }
        context.setVariable(var, answer);
    }

    /**
     * Sets the end point to which the invocation will occur
     *
     * @param endpoint the end point to which the invocation will occur.
     */
    public void setEndpoint(final String endpoint)
    {
        this.endpoint = endpoint;
    }

    /**
     * The SOAPAction HTTP header.
     *
     * @param action the action.
     */
    public void setSoapAction(final String action)
    {
        soapAction = action;
    }

    /**
     * Sets the name of the variable to output the results of the SOAP call to.
     *
     * @param var the name of the variable to output the results of the SOAP call to.
     */
    public void setVar(final String var)
    {
        this.var = var;
    }

}
