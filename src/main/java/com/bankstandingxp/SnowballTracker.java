package com.bankstandingxp;

import net.runelite.api.MenuAction;

/**
 * Works out which new snowballs were actually gathered from the snow. Only a rise in the number carried (inventory and
 * worn together) counts, and only after "Take" was clicked on Snow with nothing else in the world clicked since. So a
 * bank withdrawal, a trade, picking dropped snowballs back up, or taking them out of the weapon slot adds nothing.
 */
final class SnowballTracker
{
	static final String ITEM_NAME = "Snowball";
	private static final String SNOW = "Snow";

	private boolean gathering;
	private long lastTotal = -1;

	/** @param target the menu target with its colour tags already removed */
	void onClick(MenuAction action, String option, String target)
	{
		if ("Take".equalsIgnoreCase(option) && target != null && SNOW.equalsIgnoreCase(target.trim()))
		{
			gathering = true;
		}
		else if (isSomethingElse(action, option))
		{
			gathering = false;
		}
	}

	// Walking or using something in the world ends the gathering. Opening tabs, examining and the like do not.
	private static boolean isSomethingElse(MenuAction action, String option)
	{
		if (option != null && option.toLowerCase().contains("trade"))
		{
			return true;
		}
		if (action == null)
		{
			return false;
		}
		String name = action.name();
		return action == MenuAction.WALK
			|| name.startsWith("GAME_OBJECT_")
			|| name.startsWith("NPC_")
			|| name.startsWith("GROUND_ITEM_")
			|| name.startsWith("PLAYER_")
			|| name.startsWith("WIDGET_TARGET_ON_");
	}

	/**
	 * Call once a tick with the number of snowballs carried.
	 *
	 * @param bankOpen whether the bank is on screen, where any rise is a withdrawal
	 * @return how many of them were just gathered
	 */
	long update(long total, boolean bankOpen)
	{
		long gained = gathering && !bankOpen && lastTotal >= 0 ? Math.max(0, total - lastTotal) : 0;
		lastTotal = total;
		return gained;
	}

	/** Forget everything, for a logout or a world hop; the next count only records what is carried. */
	void reset()
	{
		gathering = false;
		lastTotal = -1;
	}
}
