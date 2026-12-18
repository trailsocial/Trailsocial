package com.bankstandingxp;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * What the on-screen leaderboard shows: the top few players for one category, and the viewer's own place
 * underneath when they are not in that top few. Players with nothing in the category are left out.
 */
final class LeaderboardView
{
	static final class Line
	{
		final int place;
		final String name;
		final long value;
		final boolean self;

		Line(int place, String name, long value, boolean self)
		{
			this.place = place;
			this.name = name;
			this.value = value;
			this.self = self;
		}
	}

	/** The best players, best first. Empty when nobody has anything in the category yet. */
	final List<Line> top;
	/** The viewer's own place, only when they rank but are not among {@link #top}; otherwise null. */
	final Line you;

	private LeaderboardView(List<Line> top, Line you)
	{
		this.top = top;
		this.you = you;
	}

	/**
	 * @param rows how many players to list
	 * @param self the viewer's in-game name, or null when it isn't known
	 */
	static LeaderboardView build(LeaderboardSync.Board board, LeaderboardCategory category, int rows, String self)
	{
		List<LeaderboardSync.BoardRow> ranked = new ArrayList<>();
		for (LeaderboardSync.BoardRow row : board.rows())
		{
			if (category.valueOf(row.stats) > 0)
			{
				ranked.add(row);
			}
		}
		// Most first; players level on the number keep their order on the site's own (XP) ranking.
		ranked.sort(Comparator
			.comparingLong((LeaderboardSync.BoardRow r) -> category.valueOf(r.stats)).reversed()
			.thenComparingInt(r -> r.rank > 0 ? r.rank : Integer.MAX_VALUE)
			.thenComparing(r -> r.name));

		String me = self == null ? null : LeaderboardSync.normalizeName(self);
		List<Line> top = new ArrayList<>();
		Line you = null;
		for (int i = 0; i < ranked.size(); i++)
		{
			LeaderboardSync.BoardRow row = ranked.get(i);
			boolean mine = me != null && me.equals(LeaderboardSync.normalizeName(row.name));
			Line line = new Line(i + 1, row.name, category.valueOf(row.stats), mine);
			if (i < rows)
			{
				top.add(line);
			}
			else if (mine)
			{
				you = line;
			}
		}
		return new LeaderboardView(top, you);
	}
}
