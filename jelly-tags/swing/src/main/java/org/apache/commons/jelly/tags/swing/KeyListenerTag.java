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

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

import org.apache.commons.jelly.JellyTagException;
import org.apache.commons.jelly.Script;
import org.apache.commons.jelly.TagSupport;
import org.apache.commons.jelly.XMLOutput;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * Runs Jelly scripts in response to keyboard events.
 */
public class KeyListenerTag extends TagSupport
{
  /**
   * The logger for this tag.
   */
  protected static final Log log = LogFactory.getLog(KeyListenerTag.class);

  /**
   * The context variable name used to expose the result.
   */
  protected String var;
  /**
   * The script run when a key is pressed.
   */
  protected Script pressed;
  /**
   * The script run when a key is typed.
   */
  protected Script typed;
  /**
   * The script run when a key is released.
   */
  protected Script released;

  /**
   * Constructs a new {@code KeyListenerTag} instance.
   */
  public KeyListenerTag()
  {
  }

  @Override
public void doTag(final XMLOutput output) throws JellyTagException
  {
    // now lets add this action to its parent if we have one
    final ComponentTag tag = (ComponentTag)findAncestorWithClass(ComponentTag.class);
    if (tag != null)
    {
      final KeyListener listener = new KeyListener()
      {
        @Override
        public void keyPressed(final KeyEvent e)
        {
          invokeScript(output, e, pressed);
        }

        @Override
        public void keyReleased(final KeyEvent e)
        {
          invokeScript(output, e, released);
        }

        @Override
        public void keyTyped(final KeyEvent e)
        {
          invokeScript(output, e, typed);
        }
      };
      tag.addKeyListener(listener);
    }
  }

  /**
   * Runs a script with the event exposed in the Jelly context.
   *
   * @param output the XML output destination.
   * @param event the event that triggered the script.
   * @param script the script to execute.
   */
  protected void invokeScript(final XMLOutput output, final KeyEvent event, final Script script)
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
   * Sets the pressed.
   *
   * @param pressed the pressed.
   */
  public void setPressed(final Script pressed)
  {
    this.pressed = pressed;
  }

  /**
   * Sets the released.
   *
   * @param released the released.
   */
  public void setReleased(final Script released)
  {
    this.released = released;
  }

  /**
   * Sets the typed.
   *
   * @param typed the typed.
   */
  public void setTyped(final Script typed)
  {
    this.typed = typed;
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
