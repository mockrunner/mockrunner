package com.mockrunner.mock.web;

import jakarta.servlet.http.HttpUpgradeHandler;
import jakarta.servlet.http.WebConnection;

public class MockHttpUpgradeHandler implements HttpUpgradeHandler {

	@Override
	public void init(WebConnection wc) {
		// No-op
	}

	@Override
	public void destroy() {
		// No-op
	}

}
