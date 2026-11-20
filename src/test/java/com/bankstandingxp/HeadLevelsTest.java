package com.bankstandingxp;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import net.runelite.client.config.ConfigItem;
import org.junit.Test;

public class HeadLevelsTest
{
	private final BankstandingXPConfig config = new BankstandingXPConfig()
	{
	};

	@Test
	public void byDefaultTheyShowAtBanksAndTheGrandExchangeOnly()
	{
		assertTrue(config.showHeadLevels());
		assertTrue(config.headLevelsOnlyAtBank());
		assertTrue(HeadLevels.shouldShow(true, true, true, false));
		assertTrue(HeadLevels.shouldShow(true, true, false, true));
		assertFalse(HeadLevels.shouldShow(true, true, false, false));
	}

	@Test
	public void turningOffTheBankLimitShowsThemEverywhere()
	{
		assertTrue(HeadLevels.shouldShow(true, false, false, false));
	}

	@Test
	public void theMainSwitchTurnsThemOffWhateverElseIsSet()
	{
		assertFalse(HeadLevels.shouldShow(false, true, true, true));
		assertFalse(HeadLevels.shouldShow(false, false, true, true));
	}

	@Test
	public void theLabelNamesTheSkill()
	{
		assertEquals("Bankstanding 42", HeadLevels.label(42));
	}

	@Test
	public void bothSwitchesLiveInTheInterfaceSection() throws Exception
	{
		for (String name : new String[] {"showHeadLevels", "headLevelsOnlyAtBank"})
		{
			ConfigItem item = BankstandingXPConfig.class.getMethod(name).getAnnotation(ConfigItem.class);
			assertEquals("interface", item.section());
		}
	}
}
