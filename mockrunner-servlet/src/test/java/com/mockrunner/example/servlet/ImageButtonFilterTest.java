package com.mockrunner.example.servlet;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import jakarta.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.mockrunner.servlet.BasicServletTestCaseAdapter;

/**
 * Example test for the {@link ImageButtonFilter}.
 * Demonstrates the usage of the filter test features in
 * {@link com.mockrunner.servlet.ServletTestModule}
 * and {@link com.mockrunner.servlet.BasicServletTestCaseAdapter}.
 */
public class ImageButtonFilterTest extends BasicServletTestCaseAdapter
{
    @BeforeEach
    public void setUp() throws Exception
    {
        super.setUp();
        createFilter(ImageButtonFilter.class);
    }

    @Test
    public void testImageButtonParameter()
    {
        addRequestParameter("param", "value");
        addRequestParameter("image.x", "123");
        addRequestParameter("image.y", "456");
        doFilter();
        HttpServletRequest filteredRequest = (HttpServletRequest)getFilteredRequest();
        assertEquals("value", filteredRequest.getParameter("param"));
        assertEquals("123", filteredRequest.getParameter("image"));
        assertNull(filteredRequest.getParameter("image.x"));
        assertNull(filteredRequest.getParameter("image.y"));
    }
}
