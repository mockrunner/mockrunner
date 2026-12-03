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
	MapMessageResourcesTest.class,
	MockModuleConfigTest.class,
	MockFunctionMapperTest.class,
	MockActionForwardTest.class,
	HTMLOutputModuleTest.class,
	MockActionMappingTest.class,
	TagUtilTest.class,
	MockJspFragmentTest.class,
	MockJspWriterTest.class,
	MockFilterChainTest.class,
	WebTestModuleTest.class,
	ActionMockObjectFactoryTest.class,
	BasicActionTestCaseAdapterTest.class,
	BasicServletTestCaseAdapterTest.class,
	BasicTagTestCaseAdapterTest.class,
	DynamicMockProxyGeneratorTest.class,
	ActionMappingProxyGeneratorTest.class,
	MockServletConfigTest.class,
	MockFilterConfigTest.class,
	JasperJspFactoryTest.class
	})
public class AllWebTests
{
}
