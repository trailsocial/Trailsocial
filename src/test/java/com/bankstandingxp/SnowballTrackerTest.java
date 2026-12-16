package com.bankstandingxp;

import static org.junit.Assert.assertEquals;

import net.runelite.api.MenuAction;
import org.junit.Test;

public class SnowballTrackerTest
{
	private final SnowballTracker tracker = new SnowballTracker();

	private void takeSnow()
	{
		tracker.onClick(MenuAction.GAME_OBJECT_FIRST_OPTION, "Take", "Snow");
	}

	@Test
	public void snowballsGatheredFromTheSnowCount()
	{
		tracker.update(0, false);
		takeSnow();
		assertEquals(1, tracker.update(1, false));
		assertEquals(0, tracker.update(1, false));
		assertEquals(4, tracker.update(5, false));
	}

	@Test
	public void withdrawingFromTheBankDoesNotCount()
	{
		tracker.update(0, false);
		takeSnow();
		tracker.onClick(MenuAction.GAME_OBJECT_SECOND_OPTION, "Bank", "Bank booth");
		assertEquals(0, tracker.update(500, true));
		// nor afterwards, once the bank is closed, until the snow is clicked again
		assertEquals(0, tracker.update(600, false));
	}

	@Test
	public void theBankBeingOpenIsEnoughOnItsOwn()
	{
		tracker.update(0, false);
		takeSnow();
		assertEquals(0, tracker.update(100, true));
		assertEquals("the withdrawn ones are not counted later either", 0, tracker.update(100, false));
	}

	@Test
	public void pickingUpDroppedSnowballsDoesNotCount()
	{
		takeSnow();
		tracker.update(10, false);
		tracker.onClick(MenuAction.GROUND_ITEM_THIRD_OPTION, "Take", "Snowball");
		assertEquals(0, tracker.update(20, false));
	}

	@Test
	public void walkingOrTradingEndsTheGathering()
	{
		tracker.update(0, false);
		takeSnow();
		tracker.onClick(MenuAction.WALK, "Walk here", "");
		assertEquals(0, tracker.update(3, false));
		takeSnow();
		tracker.onClick(MenuAction.CC_OP, "Accept trade", "Someone");
		assertEquals(0, tracker.update(9, false));
	}

	@Test
	public void tabsAndExaminingDoNotInterrupt()
	{
		tracker.update(0, false);
		takeSnow();
		tracker.onClick(MenuAction.CC_OP, "Inventory", "");
		tracker.onClick(MenuAction.EXAMINE_OBJECT, "Examine", "Crate");
		assertEquals(1, tracker.update(1, false));
	}

	@Test
	public void snowballsAlreadyCarriedAtLoginDoNotCount()
	{
		takeSnow();
		assertEquals(0, tracker.update(250, false));
		tracker.reset();
		takeSnow();
		assertEquals(0, tracker.update(300, false));
		assertEquals(1, tracker.update(301, false));
	}
}
