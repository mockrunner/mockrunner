package com.mockrunner.mock.web;

import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.SessionCookieConfig;

/**
 * Mock implementation of <code>SessionCookieConfig</code>.
 */
public class MockSessionCookieConfig implements SessionCookieConfig
{
    private String comment;
    private String domain;
    private int maxAge;
    private String name;
    private String path;
    private boolean isHttpOnly;
    private boolean isSecure;
    private Map<String, String> attributes;

    public MockSessionCookieConfig()
    {
        comment = null;
        domain = null;
        maxAge = -1;
        name = "JSESSIONID";
        path = null;
        isHttpOnly = false;
        isSecure = false;
        attributes = new HashMap<>();
    }

    public String getComment()
    {
        return comment;
    }

    public String getDomain()
    {
        return domain;
    }

    public int getMaxAge()
    {
        return maxAge;
    }

    public String getName()
    {
        return name;
    }

    public String getPath()
    {
        return path;
    }

    public boolean isHttpOnly()
    {
        return isHttpOnly;
    }

    public boolean isSecure()
    {
        return isSecure;
    }

    public void setComment(String comment)
    {
        this.comment = comment;
    }

    public void setDomain(String domain)
    {
        this.domain = domain;
    }

    public void setHttpOnly(boolean isHttpOnly)
    {
        this.isHttpOnly = isHttpOnly;
    }

    public void setMaxAge(int maxAge)
    {
        this.maxAge = maxAge;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public void setPath(String path)
    {
        this.path = path;
    }

    public void setSecure(boolean isSecure)
    {
        this.isSecure = isSecure;
    }

    @Override
    public void setAttribute(String name, String value) {
        attributes.put(name, value);
    }

    @Override
    public String getAttribute(String name) {
        return attributes.get(name);
    }

    @Override
    public Map<String, String> getAttributes() {
        return attributes;
    }
}
