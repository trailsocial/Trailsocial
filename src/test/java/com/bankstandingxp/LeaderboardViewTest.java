package com.bankstandingxp;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.google.gson.Gson;
import org.junit.Test;

public class LeaderboardViewTest
{
	private static final Gson GSON = new Gson();

	private static String row(int rank, String name, long xp, long balloons, long snowballs)
	{
		return "{\"rank\":" + rank + ",\"name\":\"" + name + "\",\"level\":10,\"xp\":" + xp
			+ ",\"stats\":{\"balloons\":" + balloons + ",\"snowballs\":" + snowballs + "}}";
	}

	private static LeaderboardSync.Board board(String... rows)
	{
		return LeaderboardSync.parseBoard(GSON, "{\"ok\":true,\"entries\":[" + String.join(",", rows) + "]}");
	}

	private static final LeaderboardSync.Board BOARD = board(
		row(1, "Alpha", 900, 5, 0),
		row(2, "Bravo", 800, 50, 30),
		row(3, "Charlie", 700, 50, 10),
		row(4, "Delta", 600, 7, 0),
		row(5, "Echo", 500, 1, 99));

	@Test
	public void ranksByTheChosenCategoryMostFirst()
	{
		LeaderboardView view = LeaderboardView.build(BOARD, LeaderboardCategory.BALLOONS, 3, null);
		assertEquals(3, view.top.size());
		assertEquals("Bravo", view.top.get(0).name);
		assertEquals("a tie keeps the site's own order", "Charlie", view.top.get(1).name);
		assertEquals("Delta", view.top.get(2).name);
		assertEquals(1, view.top.get(0).place);
		assertEquals(3, view.top.get(2).place);
		assertEquals(50L, view.top.get(0).value);
		assertNull(view.you);
	}

	@Test
	public void xpFollowsTheSitesRanking()
	{
		LeaderboardView view = LeaderboardView.build(BOARD, LeaderboardCategory.XP, 5, null);
		assertEquals("Alpha", view.top.get(0).name);
		assertEquals("Echo", view.top.get(4).name);
	}

	@Test
	public void playersWithNothingInTheCategoryAreLeftOut()
	{
		LeaderboardView view = LeaderboardView.build(BOARD, LeaderboardCategory.SNOWBALLS, 5, null);
		assertEquals(3, view.top.size());
		assertEquals("Echo", view.top.get(0).name);
		assertEquals("Bravo", view.top.get(1).name);
		assertEquals("Charlie", view.top.get(2).name);

		assertTrue(LeaderboardView.build(BOARD, LeaderboardCategory.DEATHS, 5, null).top.isEmpty());
	}

	@Test
	public void yourOwnPlaceIsAddedUnderneathWhenYouAreNotInTheTop()
	{
		LeaderboardView view = LeaderboardView.build(BOARD, LeaderboardCategory.XP, 3, "ECHO");
		assertEquals(3, view.top.size());
		assertFalse(view.top.get(0).self);
		assertEquals("Echo", view.you.name);
		assertEquals(5, view.you.place);
		assertTrue(view.you.self);
	}

	@Test
	public void youAreMarkedInPlaceWhenYouAreInTheTop()
	{
		LeaderboardView view = LeaderboardView.build(BOARD, LeaderboardCategory.XP, 3, "bravo");
		assertTrue(view.top.get(1).self);
		assertNull("not listed twice", view.you);
	}

	@Test
	public void youAreNotShownInACategoryYouHaveNothingIn()
	{
		LeaderboardView view = LeaderboardView.build(BOARD, LeaderboardCategory.SNOWBALLS, 1, "Alpha");
		assertNull(view.you);
	}

	@Test
	public void nameMatchingIgnoresCaseAndUnderscores()
	{
		LeaderboardSync.Board b = board(row(1, "Noble Mobile", 5, 0, 0), row(2, "Zed", 4, 0, 0));
		assertTrue(LeaderboardView.build(b, LeaderboardCategory.XP, 5, "noble_mobile").top.get(0).self);
	}

	@Test
	public void anEmptyBoardIsFine()
	{
		LeaderboardView view = LeaderboardView.build(board(), LeaderboardCategory.XP, 5, "Alpha");
		assertTrue(view.top.isEmpty());
		assertNull(view.you);
	}

	@Test
	public void numbersAreShortEnoughForTheBox()
	{
		assertEquals("12,345", LeaderboardCategory.XP.format(12_345, DistanceUnit.MILES));
		assertEquals("41.3 h", LeaderboardCategory.TIME.format(148_500, DistanceUnit.MILES));
		assertEquals("21.07B", LeaderboardCategory.WEALTH.format(21_067_424_759L, DistanceUnit.MILES));
		assertEquals("3.50M", LeaderboardCategory.WEALTH.format(3_500_000L, DistanceUnit.MILES));
		assertEquals("12.3K", LeaderboardCategory.WEALTH.format(12_345L, DistanceUnit.MILES));
		assertEquals("9,999", LeaderboardCategory.WEALTH.format(9_999L, DistanceUnit.MILES));
		assertEquals(Distance.formatShort(5000, DistanceUnit.KILOMETRES), LeaderboardCategory.WALKED.format(5000, DistanceUnit.KILOMETRES));
		assertEquals("1,250", LeaderboardCategory.SNOWBALLS.format(1250, DistanceUnit.MILES));
	}

	@Test
	public void everyCategoryHasAReadableNameAndReadsItsOwnStat()
	{
		LeaderboardSync.Snapshot s = new LeaderboardSync.Snapshot("A", 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13);
		long[] expected = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13};
		LeaderboardCategory[] all = LeaderboardCategory.values();
		assertEquals(expected.length, all.length);
		for (int i = 0; i < all.length; i++)
		{
			assertEquals(all[i].name(), expected[i], all[i].valueOf(s));
			assertFalse(all[i].toString().isEmpty());
		}
	}
}
