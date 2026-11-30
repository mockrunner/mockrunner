package com.mockrunner.mock.web;

import jakarta.servlet.jsp.el.ELException;
import jakarta.servlet.jsp.el.Expression;
import jakarta.servlet.jsp.el.ExpressionEvaluator;
import jakarta.servlet.jsp.el.FunctionMapper;
import jakarta.servlet.jsp.el.VariableResolver;

/**
 * Mock implementation of <code>Expression</code>.
 */
public class MockExpression extends Expression
{
    private ExpressionEvaluator evaluator;
    private String expression;
    private Class expectedType;
    private FunctionMapper mapper;

    public MockExpression(ExpressionEvaluator evaluator, String expression, Class expectedType, FunctionMapper mapper)
    {
        this.evaluator = evaluator;
        this.expression = expression;
        this.expectedType = expectedType;
        this.mapper = mapper;
    }

    public Object evaluate(VariableResolver resolver) throws ELException
    {
        return evaluator.evaluate(expression, expectedType, resolver, mapper);
    }
}
