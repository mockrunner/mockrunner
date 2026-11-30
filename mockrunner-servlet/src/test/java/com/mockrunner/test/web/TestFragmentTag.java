package com.mockrunner.test.web;

import java.io.IOException;
import java.io.StringWriter;

import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.tagext.JspFragment;
import jakarta.servlet.jsp.tagext.TagSupport;

public class TestFragmentTag extends TagSupport
{
    private static final long serialVersionUID = -423825397076113310L;
    private JspFragment testFragment;

    public void setTestFragment(JspFragment testFragment)
    {
        this.testFragment = testFragment;
    }

    public int doStartTag() throws JspException
    {
        try
        {
            StringWriter writer = new StringWriter();
            testFragment.invoke(writer);
            pageContext.getOut().print(writer.toString());
        }
        catch(IOException exc)
        {
            throw new RuntimeException(exc.getMessage());
        }
        return EVAL_BODY_INCLUDE;
    }


}
