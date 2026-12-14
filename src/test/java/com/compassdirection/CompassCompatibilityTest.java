package com.compassdirection;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.runelite.api.Client;
import net.runelite.api.SpritePixels;
import net.runelite.api.gameval.SpriteID;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginManager;
import org.junit.Before;
import org.junit.Test;

public class CompassCompatibilityTest
{
	// Stand-ins with the same class names as the real plugins.
	static class ResourcePacksPlugin extends Plugin
	{
	}

	static class InterfaceStylesPlugin extends Plugin
	{
	}

	static class CompassQuadrantsPlugin extends Plugin
	{
	}

	private final Plugin resourcePacks = new ResourcePacksPlugin();
	private final Plugin interfaceStyles = new InterfaceStylesPlugin();
	private final Plugin quadrants = new CompassQuadrantsPlugin();

	private Client client;
	private PluginManager pluginManager;
	private ConfigManager configManager;
	private final Map<Integer, SpritePixels> overrides = new HashMap<>();
	private CompassCompatibility compatibility;

	@Before
	public void setUp()
	{
		client = mock(Client.class);
		when(client.getSpriteOverrides()).thenReturn(overrides);
		pluginManager = mock(PluginManager.class);
		List<Plugin> plugins = new ArrayList<>(List.of(resourcePacks, interfaceStyles, quadrants));
		when(pluginManager.getPlugins()).thenReturn(plugins);
		configManager = mock(ConfigManager.class);
		compatibility = new CompassCompatibility(client, pluginManager, configManager);
	}

	@Test
	public void standardCompassWhenNothingCustomizesIt()
	{
		assertEquals(CompassMode.REPLACE_N, compatibility.detect());
	}

	@Test
	public void resourcePacksKeepsTexture()
	{
		when(pluginManager.isPluginEnabled(resourcePacks)).thenReturn(true);
		assertEquals(CompassMode.KEEP_TEXTURE, compatibility.detect());
	}

	@Test
	public void interfaceStylesOnlyWith2005Skin()
	{
		when(pluginManager.isPluginEnabled(interfaceStyles)).thenReturn(true);
		when(configManager.getConfiguration("interfaceStyles", "gameframe")).thenReturn("AROUND_2006");
		assertEquals(CompassMode.REPLACE_N, compatibility.detect());
		when(configManager.getConfiguration("interfaceStyles", "gameframe")).thenReturn("AROUND_2005");
		assertEquals(CompassMode.KEEP_TEXTURE, compatibility.detect());
	}

	@Test
	public void compassInSpriteOverrideMapKeepsTexture()
	{
		overrides.put(SpriteID.COMPASS, mock(SpritePixels.class));
		assertEquals(CompassMode.KEEP_TEXTURE, compatibility.detect());
	}

	@Test
	public void compassQuadrantsLettersTakePriority()
	{
		when(pluginManager.isPluginEnabled(quadrants)).thenReturn(true);
		when(pluginManager.isPluginEnabled(resourcePacks)).thenReturn(true);
		assertEquals("letters on by default", CompassMode.LETTERS_BY_OTHER, compatibility.detect());
		when(configManager.getConfiguration("compass-quadrants", "showCompassLetters")).thenReturn("false");
		assertEquals(CompassMode.KEEP_TEXTURE, compatibility.detect());
	}

	@Test
	public void disabledPluginsAreIgnored()
	{
		when(configManager.getConfiguration("interfaceStyles", "gameframe")).thenReturn("AROUND_2005");
		assertEquals(CompassMode.REPLACE_N, compatibility.detect());
	}

	@Test
	public void relevantConfigChanges()
	{
		assertTrue(CompassCompatibility.isRelevantConfig("runelite", "resourcepacksplugin"));
		assertTrue(CompassCompatibility.isRelevantConfig("runelite", "interfacestylesplugin"));
		assertTrue(CompassCompatibility.isRelevantConfig("runelite", "compassquadrantsplugin"));
		assertTrue(CompassCompatibility.isRelevantConfig("interfaceStyles", "gameframe"));
		assertTrue(CompassCompatibility.isRelevantConfig("compass-quadrants", "showCompassLetters"));
		assertFalse(CompassCompatibility.isRelevantConfig("runelite", "xpglobesplugin"));
		assertFalse(CompassCompatibility.isRelevantConfig("interfaceStyles", "hdMenu"));
		assertFalse(CompassCompatibility.isRelevantConfig("compassdirection", "northColor"));
	}

	@Test
	public void modeDecisionAndLetters()
	{
		assertEquals(CompassMode.REPLACE_N, CompassMode.decide(false, false));
		assertEquals(CompassMode.KEEP_TEXTURE, CompassMode.decide(false, true));
		assertEquals(CompassMode.LETTERS_BY_OTHER, CompassMode.decide(true, true));
		for (int d = 0; d < 4; d++)
		{
			assertTrue(CompassMode.REPLACE_N.draws(d, true));
			assertTrue("custom N over a texture's N", CompassMode.KEEP_TEXTURE.draws(d, true));
			assertEquals(d != 0, CompassMode.KEEP_TEXTURE.draws(d, false));
			assertEquals(d != 0, CompassMode.REPLACE_N.draws(d, false));
			assertFalse(CompassMode.LETTERS_BY_OTHER.draws(d, true));
			assertFalse(CompassMode.LETTERS_BY_OTHER.draws(d, false));
		}
	}
}
