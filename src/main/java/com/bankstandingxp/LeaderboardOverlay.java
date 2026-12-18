package com.bankstandingxp;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;

/** The TrailSocial leaderboard on screen, for the category chosen in the settings. Off unless switched on. */
public class LeaderboardOverlay extends OverlayPanel
{
	private static final Color YOU = new Color(120, 255, 120);

	private final BankstandingXPPlugin plugin;
	private final BankstandingXPConfig config;

	// The ranking only changes when a new board arrives or a setting does, so it isn't redone every frame.
	private LeaderboardSync.Board viewBoard;
	private LeaderboardCategory viewCategory;
	private int viewRows;
	private String viewSelf;
	private LeaderboardView view;

	@Inject
	private LeaderboardOverlay(BankstandingXPPlugin plugin, BankstandingXPConfig config)
	{
		this.plugin = plugin;
		this.config = config;
		setPosition(OverlayPosition.TOP_LEFT);
		setPreferredSize(new Dimension(210, 0));
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!plugin.showLeaderboardBoxNow())
		{
			return null;
		}

		LeaderboardCategory category = config.leaderboardCategory();
		panelComponent.getChildren().clear();
		panelComponent.getChildren().add(TitleComponent.builder()
			.text("Leaderboard: " + category)
			.color(new Color(255, 215, 0))
			.build());

		LeaderboardSync.Board board = plugin.getBoard();
		if (board == null)
		{
			panelComponent.getChildren().add(LineComponent.builder().left("Loading...").build());
			return super.render(graphics);
		}

		LeaderboardView current = viewOf(board, category);
		if (current.top.isEmpty())
		{
			panelComponent.getChildren().add(LineComponent.builder().left("Nobody yet").build());
		}
		for (LeaderboardView.Line line : current.top)
		{
			add(line, category);
		}
		if (current.you != null)
		{
			panelComponent.getChildren().add(LineComponent.builder().left("...").build());
			add(current.you, category);
		}
		return super.render(graphics);
	}

	private LeaderboardView viewOf(LeaderboardSync.Board board, LeaderboardCategory category)
	{
		int rows = config.leaderboardRows();
		String self = plugin.getPlayerName();
		if (view == null || board != viewBoard || category != viewCategory || rows != viewRows
			|| (self == null ? viewSelf != null : !self.equals(viewSelf)))
		{
			view = LeaderboardView.build(board, category, rows, self);
			viewBoard = board;
			viewCategory = category;
			viewRows = rows;
			viewSelf = self;
		}
		return view;
	}

	private void add(LeaderboardView.Line line, LeaderboardCategory category)
	{
		Color color = line.self ? YOU : Color.WHITE;
		panelComponent.getChildren().add(LineComponent.builder()
			.left(line.place + ". " + line.name)
			.right(category.format(line.value, config.distanceUnit()))
			.leftColor(color)
			.rightColor(color)
			.build());
	}
}
