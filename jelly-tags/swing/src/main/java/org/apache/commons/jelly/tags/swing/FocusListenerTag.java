/*
* Licensed to the Apache Software Foundation (ASF) under one or more
* contributor license agreements.  See the NOTICE file distributed with
* this work for additional information regarding copyright ownership.
* The ASF licenses this file to You under the Apache License, Version 2.0
* (the "License"); you may not use this file except in compliance with
* the License.  You may obtain a copy of the License at
*
*     https://www.apache.org/licenses/LICENSE-2.0
*
* Unless required by applicable law or agreed to in writing, software
* distributed under the License is distributed on an "AS IS" BASIS,
* WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
* See the License for the specific language governing permissions and
* limitations under the License.
*/
package org.apache.commons.jelly.tags.swing;

import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;

import org.apache.commons.jelly.JellyTagException;
import org.apache.commons.jelly.Script;
import org.apache.commons.jelly.TagSupport;
import org.apache.commons.jelly.XMLOutput;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * Runs Jelly scripts when a component gains or loses focus.
 */
public class FocusListenerTag extends TagSupport
{
  /**
   * The logger for this tag.
   */
  protected static final Log log = LogFactory.getLog(FocusListenerTag.class);

  /**
   * The context variable name used to expose the result.
   */
  protected String var;
  /**
   * The script run when focus is gained.
   */
  protected Script gained;
  /**
   * The script run when focus is lost.
   */
  protected Script lost;

  /**
   * Constructs a new {@code FocusListenerTag} instance.
   */
  public FocusListenerTag()
  {
  }

  @Override
public void doTag(final XMLOutput output) throws JellyTagException
  {
    // now lets add this action to its parent if we have one
    final ComponentTag tag = (ComponentTag)findAncestorWithClass(ComponentTag.class);
    if (tag != null)
    {
      final FocusListener listener = new FocusListener()
      {
        @Override
        public void focusGained(final FocusEvent e)
        {
          invokeScript(output, e, gained);
        }

        @Override
        public void focusLost(final FocusEvent e)
        {
          invokeScript(output, e, lost);
        }
      };
      tag.addFocusListener(listener);
    }
  }

  /**
   * Runs a script with the event exposed in the Jelly context.
   *
   * @param output the XML output destination.
   * @param event the event that triggered the script.
   * @param script the script to execute.
   */
  protected void invokeScript(final XMLOutput output, final FocusEvent event, final Script script)
  {
    if (var != null)
    {
      // define a variable of the event
      context.setVariable(var, event);
    }

    try
    {
      if (script != null)
      {
        script.run(context, output);
      }
      else
      {
        // invoke the body
        invokeBody(output);
      }
    }
    catch (final Exception e)
    {
      log.error("Caught exception processing window event: " + event, e);
    }
  }

  /**
   * Sets the gained.
   *
   * @param gained the gained.
   */
  public void setGained(final Script gained)
  {
    this.gained = gained;
  }

  /**
   * Sets the lost.
   *
   * @param lost the lost.
   */
  public void setLost(final Script lost)
  {
    this.lost = lost;
  }

  /**
   * Sets the var.
   *
   * @param var the var.
   */
  public void setVar(final String var)
  {
    this.var = var;
  }

}
