package com.mockrunner.mock.web;

import jakarta.el.Expression;

/**
 * Mock implementation of <code>Expression</code>.
 */
public class MockExpression extends Expression
{
    private static final long serialVersionUID = -3056237246619892406L;
    private String expression;

    @Override
    public String getExpressionString() {
        return expression;
    }

    @Override
    public boolean equals(Object obj) {
        return false;
    }

    @Override
    public int hashCode() {
        return 0;
    }

    @Override
    public boolean isLiteralText() {
        return false;
    }
}
