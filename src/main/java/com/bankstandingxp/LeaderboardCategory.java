package com.bankstandingxp;

import java.util.Locale;
import java.util.function.ToLongFunction;

/** The things the on-screen leaderboard can rank by. Public because the settings interface exposes it. */
public enum LeaderboardCategory
{
	XP("Bankstanding XP", Kind.NUMBER, s -> s.xp),
	TIME("Time bankstanding", Kind.HOURS, s -> s.bankstandingSeconds),
	WEALTH("Clan Hall wealth", Kind.GP, s -> s.clanHallWealth),
	BALLOONS("Balloons burst", Kind.NUMBER, s -> s.balloons),
	CHAINS("Gilded chains", Kind.NUMBER, s -> s.gildedChains),
	SITTING("Time sitting", Kind.HOURS, s -> s.sittingSeconds),
	DEATHS("Deaths", Kind.NUMBER, s -> s.bossDeaths),
	GNOMES("Gnomes killed", Kind.NUMBER, s -> s.gnomesKilled),
	CANE("Time holding the cane", Kind.HOURS, s -> s.caneHeldSeconds),
	GE_IN("Time in the GE", Kind.HOURS, s -> s.geSecondsIn),
	GE_OUT("Time outside the GE", Kind.HOURS, s -> s.geSecondsOut),
	WALKED("Distance walked", Kind.DISTANCE, s -> s.tilesWalked),
	SNOWBALLS("Snowballs", Kind.NUMBER, s -> s.snowballs);

	private enum Kind
	{
		NUMBER, HOURS, GP, DISTANCE
	}

	private final String label;
	private final Kind kind;
	private final ToLongFunction<LeaderboardSync.Snapshot> value;

	LeaderboardCategory(String label, Kind kind, ToLongFunction<LeaderboardSync.Snapshot> value)
	{
		this.label = label;
		this.kind = kind;
		this.value = value;
	}

	/** This category's number for one player. */
	long valueOf(LeaderboardSync.Snapshot stats)
	{
		return value.applyAsLong(stats);
	}

	/** A number of this category, short enough for the narrow in-game box. */
	String format(long number, DistanceUnit unit)
	{
		switch (kind)
		{
			case HOURS:
				return BankstandingChatCommands.formatHours(number) + " h";
			case GP:
				return compact(number);
			case DISTANCE:
				return Distance.formatShort(number, unit);
			default:
				return BankstandingChatCommands.formatNumber(number);
		}
	}

	/** 21,067,424,759 -> "21.07B", 3,500,000 -> "3.50M", 12,345 -> "12.3K", anything smaller as it is. */
	static String compact(long number)
	{
		if (number >= 1_000_000_000L)
		{
			return String.format(Locale.US, "%.2fB", number / 1e9);
		}
		if (number >= 1_000_000L)
		{
			return String.format(Locale.US, "%.2fM", number / 1e6);
		}
		if (number >= 10_000L)
		{
			return String.format(Locale.US, "%.1fK", number / 1e3);
		}
		return BankstandingChatCommands.formatNumber(number);
	}

	@Override
	public String toString()
	{
		return label;
	}
}
