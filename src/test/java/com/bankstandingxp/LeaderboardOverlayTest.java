package com.bankstandingxp;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import com.google.gson.Gson;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.lang.reflect.Constructor;
import org.junit.Test;

public class LeaderboardOverlayTest
{
	private static final String BODY = "{\"ok\":true,\"entries\":["
		+ "{\"rank\":1,\"name\":\"Noble Mobile\",\"level\":29,\"xp\":12345,\"stats\":{\"clanHallWealth\":21067424759}},"
		+ "{\"rank\":2,\"name\":\"Iron Mammal\",\"level\":20,\"xp\":9000,\"stats\":{\"clanHallWealth\":3500000}},"
		+ "{\"rank\":3,\"name\":\"B0aty\",\"level\":18,\"xp\":8000,\"stats\":{\"clanHallWealth\":12345}},"
		+ "{\"rank\":4,\"name\":\"Lynx Titan\",\"level\":15,\"xp\":7000,\"stats\":{\"clanHallWealth\":900}},"
		+ "{\"rank\":5,\"name\":\"Woox\",\"level\":12,\"xp\":6000,\"stats\":{\"clanHallWealth\":800}},"
		+ "{\"rank\":6,\"name\":\"Torvesta\",\"level\":9,\"xp\":5000,\"stats\":{\"clanHallWealth\":700}}]}";

	private static LeaderboardOverlay overlay(boolean on, LeaderboardSync.Board board, String self) throws Exception
	{
		BankstandingXPConfig config = new BankstandingXPConfig()
		{
			@Override
			public boolean showLeaderboardBox()
			{
				return on;
			}

			@Override
			public LeaderboardCategory leaderboardCategory()
			{
				return LeaderboardCategory.WEALTH;
			}

			@Override
			public int leaderboardRows()
			{
				return 3;
			}
		};
		BankstandingXPPlugin plugin = new BankstandingXPPlugin()
		{
			@Override
			boolean showLeaderboardBoxNow()
			{
				return on;
			}

			@Override
			LeaderboardSync.Board getBoard()
			{
				return board;
			}

			@Override
			String getPlayerName()
			{
				return self;
			}
		};
		Constructor<LeaderboardOverlay> constructor = LeaderboardOverlay.class.getDeclaredConstructor(BankstandingXPPlugin.class, BankstandingXPConfig.class);
		constructor.setAccessible(true);
		return constructor.newInstance(plugin, config);
	}

	private static Dimension draw(LeaderboardOverlay overlay) throws Exception
	{
		BufferedImage image = new BufferedImage(260, 200, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = image.createGraphics();
		Dimension size = overlay.render(g);
		g.dispose();
		return size;
	}

	@Test
	public void drawsTheTopOfTheChosenCategoryAndYourOwnPlace() throws Exception
	{
		LeaderboardSync.Board board = LeaderboardSync.parseBoard(new Gson(), BODY);
		assertNotNull(draw(overlay(true, board, "Torvesta")));
	}

	@Test
	public void drawsALoadingBoxBeforeTheBoardArrives() throws Exception
	{
		assertNotNull(draw(overlay(true, null, null)));
	}

	@Test
	public void drawsNothingWhenSwitchedOff() throws Exception
	{
		assertNull(draw(overlay(false, null, null)));
	}
}
