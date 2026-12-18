package com.spaceclosesbank;

import java.awt.event.KeyEvent;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Keybind;

@ConfigGroup(SpaceClosesBankConfig.GROUP)
public interface SpaceClosesBankConfig extends Config
{
	String GROUP = "spaceclosesbank";

	@ConfigItem(
		keyName = "triggerKey",
		name = "Trigger key",
		description = "The key that acts as Esc while one of the interfaces below is open, and as itself everywhere else",
		position = 0
	)
	default Keybind triggerKey()
	{
		return new Keybind(KeyEvent.VK_SPACE, 0);
	}

	@ConfigSection(
		name = "Interfaces",
		description = "Which open interfaces turn the trigger key into Esc",
		position = 1
	)
	String interfacesSection = "interfaces";

	@ConfigItem(
		keyName = "bank",
		name = "Bank",
		description = "The trigger key closes the bank",
		section = interfacesSection,
		position = 2
	)
	default boolean bank()
	{
		return true;
	}

	@ConfigItem(
		keyName = "depositBox",
		name = "Deposit box",
		description = "The trigger key closes the bank deposit box",
		section = interfacesSection,
		position = 3
	)
	default boolean depositBox()
	{
		return true;
	}

	@ConfigItem(
		keyName = "grandExchange",
		name = "Grand Exchange",
		description = "The trigger key closes the Grand Exchange offers window",
		section = interfacesSection,
		position = 4
	)
	default boolean grandExchange()
	{
		return false;
	}

	@ConfigItem(
		keyName = "shops",
		name = "Shops",
		description = "The trigger key closes shop windows",
		section = interfacesSection,
		position = 5
	)
	default boolean shops()
	{
		return false;
	}
}
