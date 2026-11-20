package com.bankstandingxp;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class BankstandingXPPanelTest
{
	@Test
	public void textFromTheServerCannotInjectHtml()
	{
		String shown = BankstandingXPPanel.wrap("<b>Raid night</b> <img src='http://example.com/x.png'> & more");
		assertFalse(shown.contains("<b>"));
		assertFalse(shown.contains("<img"));
		assertTrue(shown.contains("&lt;b&gt;Raid night&lt;/b&gt;"));
		assertTrue(shown.contains("&amp; more"));
	}

	@Test
	public void ourOwnWrappingIsKept()
	{
		assertEquals("<html><div style='width:150px'>Walked: 3 miles</div></html>", BankstandingXPPanel.wrap("Walked: 3 miles"));
	}
}
