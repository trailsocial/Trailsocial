package com.bankstandingxp;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class XpScalingTest
{
	private static final double HOUR = 3600;

	@Test
	public void noTimeMeansNoBonus()
	{
		assertEquals(0.0, XpScaling.bonus(0), 1e-9);
		assertEquals(0.0, XpScaling.bonus(-500), 1e-9);
		assertEquals(1.0, XpScaling.multiplier(1, 0), 1e-9);
	}

	@Test
	public void theBonusClimbsSteadilyToFourExtraAtAThousandHours()
	{
		assertEquals(2.0, XpScaling.bonus(500 * HOUR), 1e-9);
		assertEquals(1.0, XpScaling.bonus(250 * HOUR), 1e-9);
		assertEquals(0.004, XpScaling.bonus(1 * HOUR), 1e-9);
		assertEquals(4.0, XpScaling.bonus(1000 * HOUR), 1e-9);
	}

	@Test
	public void itStopsAtTheCap()
	{
		assertEquals(4.0, XpScaling.bonus(5000 * HOUR), 1e-9);
		assertEquals(4.0, XpScaling.bonus(Double.MAX_VALUE), 1e-9);
	}

	@Test
	public void aPlainPlayerEndsAtFiveTimesAndAnOutfitWearerAtNineTimes()
	{
		assertEquals(5.0, XpScaling.multiplier(1, 1000 * HOUR), 1e-9);
		assertEquals(9.0, XpScaling.multiplier(5, 1000 * HOUR), 1e-9);
		assertEquals(5.0, XpScaling.multiplier(5, 0), 1e-9);
		assertEquals(7.0, XpScaling.multiplier(5, 500 * HOUR), 1e-9);
	}

	@Test
	public void theHighestRateStaysUnderTheLeaderboardLimit()
	{
		// the leaderboard rejects growth above 4050 xp/hour (MAX_XP_PER_HOUR in bankstanding.js)
		double top = 300 * XpScaling.multiplier(TrailSocialOutfit.XP_MULTIPLIER, XpScaling.FULL_SCALE_HOURS * HOUR * 10);
		assertEquals(2700.0, top, 1e-9);
		assertTrue(top < 4050);
	}
}
