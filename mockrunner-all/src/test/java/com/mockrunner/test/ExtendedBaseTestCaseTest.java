package com.mockrunner.test;

import static org.junit.Assert.assertSame;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import com.mockrunner.base.BaseTestCase;
import com.mockrunner.mock.connector.cci.ConnectorMockObjectFactory;
import com.mockrunner.mock.ejb.EJBMockObjectFactory;
import com.mockrunner.mock.jdbc.JDBCMockObjectFactory;
import com.mockrunner.mock.jms.JMSMockObjectFactory;

public class ExtendedBaseTestCaseTest extends BaseTestCase
{
    private JDBCMockObjectFactory jdbcMockFactory;
    private EJBMockObjectFactory ejbMockFactory;
    private ConnectorMockObjectFactory connectorMockFactory;
    private JMSMockObjectFactory jmsMockFactory;

    @Before
    public void setUp() throws Exception
    {
        jdbcMockFactory = new JDBCMockObjectFactory() {};
        ejbMockFactory = new EJBMockObjectFactory() {};
        connectorMockFactory = new ConnectorMockObjectFactory() {};
        jmsMockFactory = new JMSMockObjectFactory() {};
    }

    @After
    public void tearDown() throws Exception
    {
        super.tearDown();
        jdbcMockFactory = null;
        ejbMockFactory = null;
        connectorMockFactory = null;
        jmsMockFactory = null;
    }
    
    @Test
    public void testGetFactories()
    {
        assertSame(jdbcMockFactory, getJDBCMockObjectFactory());
        assertSame(ejbMockFactory, getEJBMockObjectFactory());
        assertSame(connectorMockFactory, getConnectorMockObjectFactory());
        assertSame(jmsMockFactory, getJMSMockObjectFactory());
    }

    protected ConnectorMockObjectFactory createConnectorMockObjectFactory()
    {
        return connectorMockFactory;
    }

    protected EJBMockObjectFactory createEJBMockObjectFactory()
    {
        return ejbMockFactory;
    }

    protected JDBCMockObjectFactory createJDBCMockObjectFactory()
    {
        return jdbcMockFactory;
    }

    protected JMSMockObjectFactory createJMSMockObjectFactory()
    {
        return jmsMockFactory;
    }
}
