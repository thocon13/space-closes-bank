package com.spaceclosesbank;

/**
 * The whole rule in one place. No inventory, skill, or progress state is
 * involved: only which interface is open and whether the player is typing.
 */
final class KeyDecision
{
	private KeyDecision()
	{
	}

	/**
	 * @param isTriggerKey the physical key pressed is the configured trigger key
	 * @param closeableInterfaceOpen an interface enabled in the config is open
	 * @param typing the player is typing into a text input
	 * @return true if this key press should be sent to the game as Esc
	 */
	static boolean sendAsEscape(boolean isTriggerKey, boolean closeableInterfaceOpen, boolean typing)
	{
		return isTriggerKey && closeableInterfaceOpen && !typing;
	}
}
