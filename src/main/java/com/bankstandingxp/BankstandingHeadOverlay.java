package com.bankstandingxp;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.api.Player;
import net.runelite.api.Point;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayUtil;

/** Draws a player's Bankstanding level above their head, for everyone who is on the TrailSocial leaderboard. */
public class BankstandingHeadOverlay extends Overlay
{
	private static final Color COLOR = new Color(255, 215, 0);
	/** How far above the top of the character the text starts, so it clears the player name, chat bubbles and the overhead icons. */
	private static final int HEIGHT_OFFSET = 80;

	private final BankstandingXPPlugin plugin;

	@Inject
	private BankstandingHeadOverlay(BankstandingXPPlugin plugin)
	{
		this.plugin = plugin;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
		setPriority(PRIORITY_LOW);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!plugin.showHeadLevelsNow())
		{
			return null;
		}

		for (Player player : plugin.getVisiblePlayers())
		{
			int level = plugin.headLevel(player);
			if (level < 0)
			{
				continue;
			}
			String text = HeadLevels.label(level);
			Point at = player.getCanvasTextLocation(graphics, text, player.getLogicalHeight() + HEIGHT_OFFSET);
			if (at != null)
			{
				OverlayUtil.renderTextLocation(graphics, at, text, COLOR);
			}
		}
		return null;
	}
}
