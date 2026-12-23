package com.mockrunner.test.web;

import org.junit.runner.RunWith;
import org.junit.runners.Suite;

@RunWith(Suite.class)
@Suite.SuiteClasses({ 
	MockHttpSessionTest.class,
	MockHttpServletRequestTest.class,
	MockHttpServletResponseTest.class,
	MockServletContextTest.class,
	TagLifecycleTest.class,
	ServletTestModuleTest.class,
	TagTestModuleTest.class,
	WebMockObjectFactoryTest.class,
	MockFunctionMapperTest.class,
	TagUtilTest.class,
	MockJspFragmentTest.class,
	MockJspWriterTest.class,
	MockFilterChainTest.class,
	WebTestModuleTest.class,
	BasicServletTestCaseAdapterTest.class,
	BasicTagTestCaseAdapterTest.class,
	MockServletConfigTest.class,
	MockFilterConfigTest.class,
	JasperJspFactoryTest.class
	})
public class AllWebTests
{
}
