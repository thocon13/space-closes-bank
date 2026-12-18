package com.spaceclosesbank;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

/**
 * Launches a development RuneLite client with this plugin loaded (gradlew run).
 */
public class SpaceClosesBankPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(SpaceClosesBankPlugin.class);
		RuneLite.main(args);
	}
}
