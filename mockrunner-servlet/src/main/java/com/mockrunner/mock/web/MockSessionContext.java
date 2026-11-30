package com.mockrunner.mock.web;

import java.util.Enumeration;
import java.util.Vector;

import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpSessionContext;

/**
 * Mock implementation of <code>HttpSessionContext</code>.
 */
public class MockSessionContext implements HttpSessionContext
{
    public Enumeration getIds()
    {
        return new Vector().elements();
    }

    public HttpSession getSession(String arg0)
    {
        return null;
    }
}
