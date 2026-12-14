package com.compassdirection;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

/**
 * Development client launcher (gradlew run). Not a unit test: it has no @Test methods.
 */
public class CompassDirectionPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(CompassDirectionPlugin.class);
		RuneLite.main(args);
	}
}
