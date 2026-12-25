package com.mockrunner.test.web;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.StringWriter;
import java.util.HashMap;

import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.PageContext;
import jakarta.servlet.jsp.tagext.BodyContent;
import jakarta.servlet.jsp.tagext.BodyTag;
import jakarta.servlet.jsp.tagext.Tag;

import org.junit.Before;
import org.junit.Test;

import com.mockrunner.base.BaseTestCase;
import com.mockrunner.base.NestedApplicationException;
import com.mockrunner.base.VerifyFailedException;
import com.mockrunner.mock.web.MockJspFragment;
import com.mockrunner.tag.NestedBodyTag;
import com.mockrunner.tag.NestedSimpleTag;
import com.mockrunner.tag.NestedStandardTag;
import com.mockrunner.tag.NestedTag;
import com.mockrunner.tag.RuntimeAttribute;
import com.mockrunner.tag.TagTestModule;

public class TagTestModuleTest extends BaseTestCase
{
    private TagTestModule module;

    @Before
    public void setUp() throws Exception
    {
        module = new TagTestModule(getWebMockObjectFactory());
    }

    @Test
    public void testCreateAndSetTag()
    {
        module.createTag(TestTag.class);
        assertTrue(module.getTag() instanceof TestTag);
        assertTrue(module.getNestedTag() instanceof NestedStandardTag);
        module.createWrappedTag(TestBodyTag.class);
        assertTrue(module.getTag() instanceof TestBodyTag);
        assertTrue(module.getNestedTag() instanceof NestedBodyTag);
        assertTrue(module.getNestedTag() instanceof NestedSimpleTag);
        TestTag testTag = new TestTag();
        module.setTag(testTag);
        assertSame(testTag, module.getTag());
        TestBodyTag testBodyTag = new TestBodyTag();
        module.setTag(testBodyTag);
        assertSame(testBodyTag, module.getTag());
    }

    @SuppressWarnings({ "rawtypes", "unchecked" })
    @Test
    public void testSetTagWithAttributes()
    {
        HashMap testMap = new HashMap();
        testMap.put("testString", "test");
        TestTag testTag = new TestTag();
        testTag.setTestInteger(3);
        module.setTag(testTag, testMap);
        module.populateAttributes();
        assertEquals(Integer.valueOf(3), testTag.getTestInteger());
        assertEquals("test", testTag.getTestString());
        testMap.put("testInteger", 5);
        module.setTag(testTag, testMap);
        module.populateAttributes();
        assertEquals(Integer.valueOf(5), testTag.getTestInteger());
        assertEquals("test", testTag.getTestString());
        testMap.put("testString", new TestRuntimeAttribute("anothervalue"));
        module.populateAttributes();
    }

    @SuppressWarnings({ "rawtypes", "unchecked" })
    @Test
    public void testTagWithJspFragmentAttribute()
    {
        HashMap testMap = new HashMap();
        MockJspFragment fragment = new MockJspFragment(getWebMockObjectFactory().getMockPageContext());
        fragment.addTextChild("AFragmentText");
        testMap.put("testFragment", fragment);
        module.createWrappedTag(TestFragmentTag.class, testMap);
        module.processTagLifecycle();
        module.verifyOutput("AFragmentText");
    }

    @Test
    public void testVerifyOutput()
    {
        module.createNestedTag(TestTag.class);
        module.processTagLifecycle();
        try
        {
            module.verifyOutput("testtag");
            fail();
        }
        catch(VerifyFailedException exc)
        {
            //should throw exception
        }
        module.setCaseSensitive(false);
        module.verifyOutput("testtag");
        module.verifyOutputContains("ES");
        module.verifyOutputRegularExpression("[abT].*");
        module.setCaseSensitive(true);
        try
        {
            module.verifyOutputContains("ES");
            fail();
        }
        catch(VerifyFailedException exc)
        {
            //should throw exception
        }
        try
        {
            module.verifyOutputRegularExpression("tesT.*");
            fail();
        }
        catch(VerifyFailedException exc)
        {
            //should throw exception
        }
    }

    @Test
    public void testSetDoReleaseCalled()
    {
        try
        {
            module.setDoRelease(true);
            fail();
        }
        catch(RuntimeException exc)
        {
            //should throw exception
        }
        try
        {
            module.setDoReleaseRecursive(true);
            fail();
        }
        catch(RuntimeException exc)
        {
            //should throw exception
        }
        TestTag tag = (TestTag)module.createTag(TestTag.class);
        module.setDoRelease(true);
        module.processTagLifecycle();
        assertTrue(tag.wasReleaseCalled());
        tag = (TestTag)module.createTag(TestTag.class);
        module.setDoReleaseRecursive(true);
        module.processTagLifecycle();
        assertTrue(tag.wasReleaseCalled());
    }

    @Test
    public void testSetBody() throws Exception
    {
        try
        {
            module.setBody("body");
            fail();
        }
        catch(RuntimeException exc)
        {
            //should throw exception
        }
        NestedTag tag = module.createNestedTag(TestTag.class);
        tag.addTagChild(TestTag.class);
        assertTrue(tag.getChild(0) instanceof NestedTag);
        module.setBody("body");
        assertTrue(tag.getChild(0) instanceof String);
        module.setBody("body");
        assertTrue(tag.getChild(0) instanceof String);
        MockJspFragment fragment = (MockJspFragment)((NestedSimpleTag)tag).getJspBody();
        assertTrue(fragment.getChild(0) instanceof String);
        StringWriter writer = new StringWriter();
        fragment.invoke(writer);
        assertEquals("body", writer.toString());
    }

    @Test
    public void testNullTag()
    {
        try
        {
            module.populateAttributes();
            fail();
        }
        catch(RuntimeException exc)
        {
            //should throw exception
        }
        try
        {
            module.doInitBody();
            fail();
        }
        catch(RuntimeException exc)
        {
            //should throw exception
        }
        try
        {
            module.doStartTag();
            fail();
        }
        catch(RuntimeException exc)
        {
            //should throw exception
        }
        try
        {
            module.doEndTag();
            fail();
        }
        catch(RuntimeException exc)
        {
            //should throw exception
        }
        try
        {
            module.doAfterBody();
            fail();
        }
        catch(RuntimeException exc)
        {
            //should throw exception
        }
        try
        {
            module.processTagLifecycle();
            fail();
        }
        catch(RuntimeException exc)
        {
            //should throw exception
        }
    }

    @Test
    public void testDoMethodsCalled()
    {
        TestBodyTag bodyTag = (TestBodyTag)module.createTag(TestBodyTag.class);
        module.doInitBody();
        assertTrue(bodyTag.wasDoInitBodyCalled());
        module.doStartTag();
        assertTrue(bodyTag.wasDoStartTagCalled());
        module.doEndTag();
        assertTrue(bodyTag.wasDoEndTagCalled());
        module.doAfterBody();
        assertTrue(bodyTag.wasDoAfterBodyCalled());
        bodyTag = (TestBodyTag)module.createTag(TestBodyTag.class);
        module.processTagLifecycle();
        assertTrue(bodyTag.wasDoStartTagCalled());
    }

    @SuppressWarnings("rawtypes")
    @Test
    public void testCreateInvalidParameter()
    {
        try
        {
            module.createTag(String.class);
            fail();
        }
        catch(IllegalArgumentException exc)
        {
            //should throw exception
        }
        try
        {
            module.createTag(AnotherTag.class);
            fail();
        }
        catch(IllegalArgumentException exc)
        {
            //should throw exception
        }
        module.createWrappedTag(AnotherTag.class, new HashMap());
        try
        {
            module.createWrappedTag(String.class);
            fail();
        }
        catch(IllegalArgumentException exc)
        {
            //should throw exception
        }
        try
        {
            module.createNestedTag(String.class);
            fail();
        }
        catch(IllegalArgumentException exc)
        {
            //should throw exception
        }
    }

    @Test
    public void testDoTagInvalidParameter()
    {
        module.doTag();
        try
        {
            module.doStartTag();
            fail();
        }
        catch(RuntimeException exc)
        {
            //should throw exception
        }
        try
        {
            module.doEndTag();
            fail();
        }
        catch(RuntimeException exc)
        {
            //should throw exception
        }
        try
        {
            module.doInitBody();
            fail();
        }
        catch(RuntimeException exc)
        {
            //should throw exception
        }
        try
        {
            module.doAfterBody();
            fail();
        }
        catch(RuntimeException exc)
        {
            //should throw exception
        }
        module.createWrappedTag(TestTag.class);
        try
        {
            module.doTag();
            fail();
        }
        catch(RuntimeException exc)
        {
            //should throw exception
        }
        try
        {
            module.doInitBody();
            fail();
        }
        catch(RuntimeException exc)
        {
            //should throw exception
        }
        module.doStartTag();
        module.doEndTag();
        module.doAfterBody();
        module.createWrappedTag(TestBodyTag.class);
        try
        {
            module.doTag();
            fail();
        }
        catch(RuntimeException exc)
        {
            //should throw exception
        }
        module.doStartTag();
        module.doEndTag();
        module.doAfterBody();
        module.doInitBody();
        module.createWrappedTag(AnotherTag.class);
        try
        {
            module.doTag();
            fail();
        }
        catch(RuntimeException exc)
        {
            //should throw exception
        }
        try
        {
            module.doInitBody();
            fail();
        }
        catch(RuntimeException exc)
        {
            //should throw exception
        }
        try
        {
            module.doAfterBody();
            fail();
        }
        catch(RuntimeException exc)
        {
            //should throw exception
        }
        module.doStartTag();
        module.doEndTag();
    }

    @Test
    public void testDoTagThrowsException()
    {
        module.createWrappedTag(ErrorTag.class);
        try
        {
            module.doStartTag();
            fail();
        }
        catch(NestedApplicationException exc)
        {
            //should throw exception
        }
        try
        {
            module.doEndTag();
            fail();
        }
        catch(NestedApplicationException exc)
        {
            //should throw exception
        }
        try
        {
            module.doInitBody();
            fail();
        }
        catch(NestedApplicationException exc)
        {
            //should throw exception
        }
        try
        {
            module.doAfterBody();
            fail();
        }
        catch(NestedApplicationException exc)
        {
            //should throw exception
        }
        try
        {
            module.processTagLifecycle();
            fail();
        }
        catch(NestedApplicationException exc)
        {
            //should throw exception
        }
    }

    private class TestRuntimeAttribute implements RuntimeAttribute
    {
        private Object value;

        public TestRuntimeAttribute(Object value)
        {
            this.value = value;
        }

        public Object evaluate()
        {
            return value;
        }
    }

    public static class AnotherTag implements Tag
    {
        public int doEndTag() throws JspException
        {
            return 0;
        }

        public int doStartTag() throws JspException
        {
            return 0;
        }

        public Tag getParent()
        {
            return null;
        }

        public void release()
        {

        }

        public void setPageContext(PageContext pageContext)
        {

        }

        public void setParent(Tag parent)
        {

        }
    }

    public static class ErrorTag implements BodyTag
    {
        public void doInitBody() throws JspException
        {
            throw new JspException("ErrorTag doInitBody");
        }

        public void setBodyContent(BodyContent arg0)
        {

        }

        public int doAfterBody() throws JspException
        {
            throw new JspException("ErrorTag doAfterBody");
        }

        public int doEndTag() throws JspException
        {
            throw new JspException("ErrorTag doEndTag");
        }

        public int doStartTag() throws JspException
        {
            throw new JspException("ErrorTag doStartTag");
        }

        public Tag getParent()
        {
            return null;
        }

        public void release()
        {

        }

        public void setPageContext(PageContext pageContext)
        {

        }

        public void setParent(Tag tag)
        {

        }
    }
}
