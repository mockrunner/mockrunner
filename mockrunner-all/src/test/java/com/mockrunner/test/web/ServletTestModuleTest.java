package com.mockrunner.test.web;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;

import org.junit.Before;
import org.junit.Test;

import com.mockrunner.base.BaseTestCase;
import com.mockrunner.base.VerifyFailedException;
import com.mockrunner.mock.web.MockFilterChain;
import com.mockrunner.servlet.ServletTestModule;

public class ServletTestModuleTest extends BaseTestCase
{
    private ServletTestModule module;

    @Before
    public void setUp() throws Exception
    {
        module = new ServletTestModule(getWebMockObjectFactory());
    }

    @Test
    public void testServletInitCalls() throws Exception
    {
        TestServlet servlet = module.createServlet(TestServlet.class);
        assertTrue(servlet.wasInitCalled());
        servlet = new TestServlet();
        module.setServlet(servlet);
        assertFalse(servlet.wasInitCalled());
        assertNull(servlet.getPassedServletConfig());
        servlet = new TestServlet();
        module.setServlet(servlet, false);
        assertFalse(servlet.wasInitCalled());
        assertNull(servlet.getPassedServletConfig());
        servlet = new TestServlet();
        module.setServlet(servlet, true);
        assertTrue(servlet.wasInitCalled());
        assertSame(getWebMockObjectFactory().getMockServletConfig(), servlet.getPassedServletConfig());
        servlet = new TestServlet();
        module.setServlet(servlet, false);
        module.init();
        assertTrue(servlet.wasInitCalled());
        assertSame(getWebMockObjectFactory().getMockServletConfig(), servlet.getPassedServletConfig());
    }

    @Test
    public void testFilterInitCalls() throws Exception
    {
        TestFilter filter1 = module.createFilter(TestFilter.class);
        assertTrue(filter1.wasInitCalled());
        TestFilter filter2 = new TestFilter();
        module.addFilter(filter2);
        assertFalse(filter2.wasInitCalled());
        TestFilter filter3 = new TestFilter();
        module.addFilter(filter3, false);
        assertFalse(filter3.wasInitCalled());
        TestFilter filter4 = new TestFilter();
        module.addFilter(filter4, true);
        assertTrue(filter4.wasInitCalled());
    }

    @Test
    public void testVerifyOutput() throws Exception
    {
        getWebMockObjectFactory().getMockResponse().getWriter().write("This is a test");
        try
        {
            module.verifyOutput("this is a test");
            fail();
        }
        catch(VerifyFailedException exc)
        {
            //should throw exception
        }
        module.setCaseSensitive(false);
        module.verifyOutput("this is a test");
        module.verifyOutputContains("TeSt");
        module.verifyOutputRegularExpression("THIS.*");
        module.setCaseSensitive(true);
        try
        {
            module.verifyOutputContains("THIS");
            fail();
        }
        catch(VerifyFailedException exc)
        {
            //should throw exception
        }
        try
        {
            module.verifyOutputRegularExpression(".*TEST");
            fail();
        }
        catch(VerifyFailedException exc)
        {
            //should throw exception
        }
    }

    @Test
    public void testServletMethodsCalled()
    {
        TestServlet servlet = module.createServlet(TestServlet.class);
        module.doDelete();
        assertTrue(servlet.wasDoDeleteCalled());
        module.doGet();
        assertTrue(servlet.wasDoGetCalled());
        module.doOptions();
        assertTrue(servlet.wasDoOptionsCalled());
        module.doPost();
        assertTrue(servlet.wasDoPostCalled());
        module.doPut();
        assertTrue(servlet.wasDoPutCalled());
        module.doTrace();
        assertTrue(servlet.wasDoTraceCalled());
        module.doHead();
        assertTrue(servlet.wasDoHeadCalled());
    }

    @Test
    public void testFilterChain()
    {
        module.setServlet(new TestServlet(), true);
        TestServlet servlet = (TestServlet)module.getServlet();
        TestFilter filter1 = module.createFilter(TestFilter.class);
        TestFilter filter2 = module.createFilter(TestFilter.class);
        TestFilter filter3 = module.createFilter(TestFilter.class);
        module.doGet();
        assertTrue(filter1.wasInitCalled());
        assertTrue(filter2.wasInitCalled());
        assertTrue(filter3.wasInitCalled());
        assertFalse(filter1.wasDoFilterCalled());
        assertFalse(filter2.wasDoFilterCalled());
        assertFalse(filter3.wasDoFilterCalled());
        assertTrue(servlet.wasDoGetCalled());
        module.setDoChain(true);
        module.doGet();
        assertTrue(filter1.wasDoFilterCalled());
        assertTrue(filter2.wasDoFilterCalled());
        assertTrue(filter3.wasDoFilterCalled());
        assertSame(getWebMockObjectFactory().getMockFilterChain(), filter1.getLastFilterChain());
        assertSame(getWebMockObjectFactory().getMockFilterChain(), filter2.getLastFilterChain());
        assertSame(getWebMockObjectFactory().getMockFilterChain(), filter3.getLastFilterChain());
        filter1.reset();
        filter2.reset();
        filter3.reset();
        module.setDoChain(true);
        module.doGet();
        assertTrue(filter1.wasDoFilterCalled());
        assertTrue(filter2.wasDoFilterCalled());
        assertTrue(filter3.wasDoFilterCalled());
    }

    @Test
    public void testFilterChainWithRelease()
    {
        TestServlet servlet = module.createServlet(TestServlet.class);
        TestFilter filter = new TestFilter();
        module.setDoChain(true);
        module.addFilter(filter, true);
        module.doPost();
        assertTrue(servlet.wasInitCalled());
        assertTrue(servlet.wasDoPostCalled());
        assertTrue(filter.wasInitCalled());
        assertTrue(filter.wasDoFilterCalled());
        servlet.reset();
        filter.reset();
        module.releaseFilters();
        module.doPost();
        assertTrue(servlet.wasDoPostCalled());
        assertFalse(filter.wasInitCalled());
        assertFalse(filter.wasDoFilterCalled());
    }

    @Test
    public void testFilterChainWithWrapper()
    {
        TestFilter filter1 = new TestFilter();
        TestFilter filter2 = new TestFilter();
        module.addFilter(filter1);
        module.addFilter(filter2);
        HttpServletRequestWrapper requestWrapper = new HttpServletRequestWrapper(getWebMockObjectFactory().getMockRequest());
        HttpServletResponseWrapper responseWrapper = new HttpServletResponseWrapper(getWebMockObjectFactory().getMockResponse());
        filter1.setRequestWrapper(requestWrapper);
        filter2.setResponseWrapper(responseWrapper);
        module.setDoChain(true);
        module.doPost();
        MockFilterChain chain = getWebMockObjectFactory().getMockFilterChain();
        assertSame(requestWrapper, chain.getLastRequest());
        assertSame(responseWrapper, chain.getLastResponse());
        assertSame(requestWrapper, module.getFilteredRequest());
        assertSame(responseWrapper, module.getFilteredResponse());
        assertEquals(3, chain.getRequestList().size());
        assertEquals(3, chain.getResponseList().size());
        assertSame(getWebMockObjectFactory().getMockRequest(), chain.getRequestList().get(0));
        assertSame(requestWrapper, chain.getRequestList().get(1));
        assertSame(requestWrapper, chain.getRequestList().get(2));
        assertSame(getWebMockObjectFactory().getMockResponse(), chain.getResponseList().get(0));
        assertSame(getWebMockObjectFactory().getMockResponse(), chain.getResponseList().get(1));
        assertSame(responseWrapper, chain.getResponseList().get(2));
    }

    @Test
    public void testWrappedRequestAndResponse()
    {
        HttpServletRequestWrapper requestWrapper = new HttpServletRequestWrapper(getWebMockObjectFactory().getMockRequest());
        HttpServletResponseWrapper responseWrapper = new HttpServletResponseWrapper(getWebMockObjectFactory().getMockResponse());
        getWebMockObjectFactory().addRequestWrapper(requestWrapper);
        getWebMockObjectFactory().addResponseWrapper(responseWrapper);
        module.createServlet(TestServlet.class);
        module.setDoChain(true);
        module.doPost();
        assertSame(requestWrapper, getWebMockObjectFactory().getMockFilterChain().getLastRequest());
        assertSame(responseWrapper, getWebMockObjectFactory().getMockFilterChain().getLastResponse());
    }

    @Test
    public void testDoFilterReset()
    {
        TestFilter filter1 = new TestFilter();
        SkipTestFilter filter2 = new SkipTestFilter();
        TestFilter filter3 = new TestFilter();
        module.addFilter(filter1);
        module.addFilter(filter2);
        module.addFilter(filter3);
        module.doFilter();
        assertTrue(filter1.wasDoFilterCalled());
        assertFalse(filter3.wasDoFilterCalled());
        module.doFilter();
        assertTrue(filter1.wasDoFilterCalled());
        assertFalse(filter3.wasDoFilterCalled());
    }

    public static class SkipTestFilter implements Filter
    {
        public void init(FilterConfig config) throws ServletException
        {

        }

        public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException
        {

        }

        public void destroy()
        {

        }
    }

    public static class TestFilter implements Filter
    {
        private boolean initCalled  = false;
        private boolean doFilterCalled  = false;
        private HttpServletRequestWrapper requestWrapper;
        private HttpServletResponseWrapper responseWrapper;
        private FilterChain lastChain;

        public void init(FilterConfig config) throws ServletException
        {
            initCalled = true;
        }

        public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException
        {
            doFilterCalled = true;
            lastChain = chain;
            if(null != requestWrapper)
            {
                request = requestWrapper;
            }
            if(null != responseWrapper)
            {
                response = responseWrapper;
            }
            chain.doFilter(request, response);
        }

        public void destroy()
        {

        }

        public void setRequestWrapper(HttpServletRequestWrapper requestWrapper)
        {
            this.requestWrapper = requestWrapper;
        }

        public void setResponseWrapper(HttpServletResponseWrapper responseWrapper)
        {
            this.responseWrapper = responseWrapper;
        }

        public boolean wasDoFilterCalled()
        {
            return doFilterCalled;
        }

        public boolean wasInitCalled()
        {
            return initCalled;
        }

        public FilterChain getLastFilterChain()
        {
            return lastChain;
        }

        public void reset()
        {
            initCalled  = false;
            doFilterCalled  = false;
            lastChain = null;
        }
    }

    public static class TestServlet extends HttpServlet
    {
        private static final long serialVersionUID = 5520074791804939009L;
        private boolean initCalled = false;
        private boolean doGetCalled = false;
        private boolean doPostCalled = false;
        private boolean doDeleteCalled = false;
        private boolean doOptionsCalled = false;
        private boolean doPutCalled = false;
        private boolean doTraceCalled = false;
        private boolean doHeadCalled = false;
        private ServletConfig passedServletConfig;

        public void init(ServletConfig config) throws ServletException
        {
            initCalled = true;
            passedServletConfig = config;
        }

        protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException
        {
            doGetCalled = true;
        }

        protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException
        {
            doPostCalled = true;
        }

        protected void doDelete(HttpServletRequest arg0, HttpServletResponse arg1) throws ServletException, IOException
        {
            doDeleteCalled = true;
        }

        protected void doOptions(HttpServletRequest arg0, HttpServletResponse arg1) throws ServletException, IOException
        {
            doOptionsCalled = true;
        }

        protected void doPut(HttpServletRequest arg0, HttpServletResponse arg1) throws ServletException, IOException
        {
            doPutCalled = true;
        }

        protected void doTrace(HttpServletRequest arg0, HttpServletResponse arg1) throws ServletException, IOException
        {
            doTraceCalled = true;
        }

        protected void doHead(HttpServletRequest arg0, HttpServletResponse arg1) throws ServletException, IOException
        {
            doHeadCalled = true;
        }

        public boolean wasInitCalled()
        {
            return initCalled;
        }

        public boolean wasDoDeleteCalled()
        {
            return doDeleteCalled;
        }

        public boolean wasDoGetCalled()
        {
            return doGetCalled;
        }

        public boolean wasDoOptionsCalled()
        {
            return doOptionsCalled;
        }

        public boolean wasDoPostCalled()
        {
            return doPostCalled;
        }

        public boolean wasDoPutCalled()
        {
            return doPutCalled;
        }

        public boolean wasDoTraceCalled()
        {
            return doTraceCalled;
        }

        public boolean wasDoHeadCalled()
        {
            return doHeadCalled;
        }

        public ServletConfig getPassedServletConfig()
        {
            return passedServletConfig;
        }

        public void reset()
        {
            initCalled = false;
            doGetCalled = false;
            doPostCalled = false;
            doDeleteCalled = false;
            doOptionsCalled = false;
            doPutCalled = false;
            doTraceCalled = false;
            doHeadCalled = false;
        }
    }
}
