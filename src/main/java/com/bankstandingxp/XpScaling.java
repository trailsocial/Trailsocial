package com.bankstandingxp;

/**
 * The Bankstanding XP bonus that grows with time spent holding the Trailblazer cane: nothing at first, then a
 * steady climb to {@link #MAX_BONUS} extra at {@link #FULL_SCALE_HOURS} hours. It is added to whatever the player
 * already earns, so a plain player tops out at 5x and one in the full outfit at 9x.
 */
final class XpScaling
{
	static final double FULL_SCALE_HOURS = 1000;
	static final double MAX_BONUS = 4;

	private XpScaling()
	{
	}

	/** The extra multiplier after this many seconds of progress: 0 at the start, {@link #MAX_BONUS} from 1000 hours on. */
	static double bonus(double progressSeconds)
	{
		double hours = Math.max(0, progressSeconds) / 3600.0;
		return MAX_BONUS * Math.min(hours, FULL_SCALE_HOURS) / FULL_SCALE_HOURS;
	}

	/** The XP multiplier to apply: {@code base} (1, or 5 in the full outfit) plus the time bonus. */
	static double multiplier(int base, double progressSeconds)
	{
		return base + bonus(progressSeconds);
	}
}
