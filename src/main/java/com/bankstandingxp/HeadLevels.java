package com.bankstandingxp;

/** The rules for the Bankstanding level shown above other players' heads. */
final class HeadLevels
{
	private HeadLevels()
	{
	}

	/**
	 * @param enabled the main switch in the settings
	 * @param onlyAtBank whether levels are limited to banks and the Grand Exchange
	 * @return whether levels should be drawn right now
	 */
	static boolean shouldShow(boolean enabled, boolean onlyAtBank, boolean nearBank, boolean inGrandExchange)
	{
		return enabled && (!onlyAtBank || nearBank || inGrandExchange);
	}

	static String label(int level)
	{
		return "Bankstanding " + level;
	}
}
