package com.compassdirection;

import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.gameval.SpriteID;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginManager;

/**
 * Detects plugins that change the compass. RuneLite has no way to read the compass image that
 * is currently shown, so a customized compass can only be recognised by who sets it:
 * <ul>
 * <li>Resource Packs (Plugin Hub) sets its pack's compass with {@code Client.setCompass}.</li>
 * <li>Interface Styles (core) sets the 2005 compass with {@code Client.setCompass}.</li>
 * <li>Compass Quadrants (Plugin Hub) erases the N itself and draws its own four letters.</li>
 * <li>Any plugin that puts the compass in the sprite override map.</li>
 * </ul>
 */
@Singleton
class CompassCompatibility
{
	static final String RESOURCE_PACKS = "ResourcePacksPlugin";
	static final String INTERFACE_STYLES = "InterfaceStylesPlugin";
	static final String COMPASS_QUADRANTS = "CompassQuadrantsPlugin";

	private static final String RUNELITE_GROUP = "runelite";
	private static final String INTERFACE_STYLES_GROUP = "interfaceStyles";
	private static final String INTERFACE_STYLES_SKIN = "gameframe";
	// The only Interface Styles skin that replaces the compass.
	private static final String SKIN_WITH_COMPASS = "AROUND_2005";
	private static final String QUADRANTS_GROUP = "compass-quadrants";
	private static final String QUADRANTS_LETTERS = "showCompassLetters";

	private final Client client;
	private final PluginManager pluginManager;
	private final ConfigManager configManager;

	@Inject
	CompassCompatibility(Client client, PluginManager pluginManager, ConfigManager configManager)
	{
		this.client = client;
		this.pluginManager = pluginManager;
		this.configManager = configManager;
	}

	/** Call on the client thread; reads plugin and config state, so only on events, never per frame. */
	CompassMode detect()
	{
		boolean quadrantsLetters = isEnabled(COMPASS_QUADRANTS)
			&& !"false".equals(configManager.getConfiguration(QUADRANTS_GROUP, QUADRANTS_LETTERS));
		boolean customTexture = isEnabled(RESOURCE_PACKS)
			|| (isEnabled(INTERFACE_STYLES) && SKIN_WITH_COMPASS.equals(configManager.getConfiguration(INTERFACE_STYLES_GROUP, INTERFACE_STYLES_SKIN)))
			|| client.getSpriteOverrides().containsKey(SpriteID.COMPASS);
		return CompassMode.decide(quadrantsLetters, customTexture);
	}

	/** Whether a config change can change what {@link #detect()} returns. */
	static boolean isRelevantConfig(String group, String key)
	{
		if (RUNELITE_GROUP.equals(group))
		{
			return isWatchedPlugin(key);
		}
		return (INTERFACE_STYLES_GROUP.equals(group) && INTERFACE_STYLES_SKIN.equals(key))
			|| (QUADRANTS_GROUP.equals(group) && QUADRANTS_LETTERS.equals(key));
	}

	/** @param name a plugin's class name, or its enabled-state config key (the lowercase class name) */
	static boolean isWatchedPlugin(String name)
	{
		return RESOURCE_PACKS.equalsIgnoreCase(name)
			|| INTERFACE_STYLES.equalsIgnoreCase(name)
			|| COMPASS_QUADRANTS.equalsIgnoreCase(name);
	}

	private boolean isEnabled(String simpleClassName)
	{
		for (Plugin plugin : pluginManager.getPlugins())
		{
			if (plugin.getClass().getSimpleName().equals(simpleClassName))
			{
				return pluginManager.isPluginEnabled(plugin);
			}
		}
		return false;
	}
}
