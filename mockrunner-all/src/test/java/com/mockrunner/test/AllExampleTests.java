package com.mockrunner.test;

import org.junit.runner.RunWith;
import org.junit.runners.Suite;

import com.mockrunner.example.connector.AccountDAOTest;
import com.mockrunner.example.connector.PersonSearchDAOTest;
import com.mockrunner.example.ejb.BillManagerSessionTest;
import com.mockrunner.example.ejb.DBStatefulTest;
import com.mockrunner.example.ejb.PaySessionTest;
import com.mockrunner.example.ejb.UserLoginSessionTest;
import com.mockrunner.example.jdbc.BankTest;
import com.mockrunner.example.jdbc.BookstoreTest;
import com.mockrunner.example.jdbc.OrderDBTest;
import com.mockrunner.example.jms.NewsSubscriberTest;
import com.mockrunner.example.jms.PrintMessageServletTest;
import com.mockrunner.example.jms.PrintSessionBeanTest;
import com.mockrunner.example.jms.StockQuotePublisherTest;
import com.mockrunner.example.servlet.ImageButtonFilterTest;

@RunWith(Suite.class)
@Suite.SuiteClasses({
	ImageButtonFilterTest.class, BankTest.class, BookstoreTest.class,
	OrderDBTest.class, PaySessionTest.class, DBStatefulTest.class,
	BillManagerSessionTest.class, PrintMessageServletTest.class, StockQuotePublisherTest.class,
	PrintSessionBeanTest.class, NewsSubscriberTest.class, UserLoginSessionTest.class,
	PersonSearchDAOTest.class, AccountDAOTest.class
})
public class AllExampleTests
{
}
