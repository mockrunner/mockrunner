package com.mockrunner.mock.web;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;

import com.mockrunner.base.NestedApplicationException;

/**
 * Mock implementation of <code>ServletOutputStream</code>.
 */
public class MockServletOutputStream extends ServletOutputStream
{
    private ByteArrayOutputStream buffer;
    private String encoding;

    public MockServletOutputStream()
    {
        this("ISO-8859-1");
    }

    public MockServletOutputStream(String encoding)
    {
        buffer = new ByteArrayOutputStream();
        this.encoding = encoding;
    }

    public void setEncoding(String encoding)
    {
        this.encoding = encoding;
    }

    public void write(int value) throws IOException
    {
        buffer.write(value);
    }

    public String getContent()
    {
        try
        {
            buffer.flush();
            return buffer.toString(encoding);
        }
        catch(IOException exc)
        {
            throw new NestedApplicationException(exc);
        }
    }

    public byte[] getBinaryContent()
    {
        try
        {
            buffer.flush();
            return buffer.toByteArray();
        }
        catch(IOException exc)
        {
            throw new NestedApplicationException(exc);
        }
    }

    public void clearContent()
    {
        buffer = new ByteArrayOutputStream();
    }

    @Override
    public boolean isReady() {
        return true;
    }

    @Override
    public void setWriteListener(WriteListener writeListener) {
        // No-op
    }
}
