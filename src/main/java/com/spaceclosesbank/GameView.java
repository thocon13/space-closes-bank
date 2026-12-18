package com.spaceclosesbank;

/**
 * The only game state the plugin reads. Kept as an interface so the key
 * handling can be unit tested without a running client.
 */
interface GameView
{
	/**
	 * @return true if one of the interfaces enabled in the config is open
	 */
	boolean closeableInterfaceOpen();

	/**
	 * @return true if the player is typing into a text input: a chat message,
	 * bank search, an "Enter amount" style prompt, or any focused input field
	 */
	boolean typing();
}
