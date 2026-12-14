package com.compassdirection;

import com.google.inject.Provides;
import javax.inject.Inject;
import net.runelite.api.GameState;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.events.PluginChanged;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;

@PluginDescriptor(
	name = "Compass Direction",
	description = "Enhances the default compass with customizable cardinal direction indicators.",
	tags = {"compass", "direction", "north", "east", "south", "west", "navigation", "quality of life"}
)
public class CompassDirectionPlugin extends Plugin
{
	@Inject
	private ClientThread clientThread;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private CompassDirectionOverlay overlay;

	@Inject
	private CompassController controller;

	// Set when another compass plugin changed state, to check again once its queued work has run.
	private boolean recheckOnTick;

	@Provides
	CompassDirectionConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(CompassDirectionConfig.class);
	}

	@Override
	protected void startUp()
	{
		controller.start();
		overlay.updateConfig();
		overlayManager.add(overlay);
		clientThread.invoke(controller::refresh);
	}

	@Override
	protected void shutDown()
	{
		controller.stop();
		overlayManager.remove(overlay);
		recheckOnTick = false;
		clientThread.invoke(controller::restore);
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		// The client can reload its compass while loading; set ours again afterwards.
		if (event.getGameState() == GameState.LOGIN_SCREEN || event.getGameState() == GameState.LOGGED_IN)
		{
			clientThread.invoke(controller::refresh);
		}
	}

	// High priority: when another plugin takes over the compass, hand it back before that plugin's
	// own handler queues its compass image, so ours never lands on top of theirs.
	@Subscribe(priority = 10)
	public void onConfigChanged(ConfigChanged event)
	{
		if (CompassDirectionConfig.GROUP.equals(event.getGroup()))
		{
			overlay.updateConfig();
			if ("showCustomNorth".equals(event.getKey()))
			{
				// Removes or restores the game's N on the standard compass; never touches a texture pack's.
				clientThread.invoke(controller::refresh);
			}
		}
		else if (CompassCompatibility.isRelevantConfig(event.getGroup(), event.getKey()))
		{
			clientThread.invoke(controller::refresh);
			recheckOnTick = true;
		}
	}

	// Sent after another plugin has started or stopped, so a compass it restored on stop is replaced again.
	@Subscribe
	public void onPluginChanged(PluginChanged event)
	{
		if (CompassCompatibility.isWatchedPlugin(event.getPlugin().getClass().getSimpleName()))
		{
			clientThread.invoke(controller::refresh);
		}
	}

	@Subscribe
	public void onGameTick(GameTick tick)
	{
		if (recheckOnTick)
		{
			recheckOnTick = false;
			controller.refresh();
		}
	}
}
