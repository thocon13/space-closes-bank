package com.spaceclosesbank;

import java.awt.event.KeyEvent;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import net.runelite.client.config.Keybind;
import net.runelite.client.input.KeyListener;

/**
 * Rewrites the user's own trigger key press to Esc, one event for one event,
 * while a closeable interface is open and the player is not typing.
 *
 * Every press, including OS auto-repeat presses of a held key, is decided
 * fresh. Holding the key with the bank open therefore sends Esc first, and
 * the repeats after the bank has closed go through as the key itself.
 *
 * Release and typed events are kept consistent with the most recent press of
 * that key, following the pattern of the core Key Remapping plugin.
 */
class SpaceClosesBankListener implements KeyListener
{
	private final Supplier<Keybind> trigger;
	private final GameView game;

	/** Physical key code -> whether its most recent press was sent as Esc. */
	private final Map<Integer, Boolean> lastPressSentAsEscape = new HashMap<>();
	/** Characters whose key typed event must be dropped because the press was sent as Esc. */
	private final Set<Character> blockedChars = new HashSet<>();

	SpaceClosesBankListener(Supplier<Keybind> trigger, GameView game)
	{
		this.trigger = trigger;
		this.game = game;
	}

	@Override
	public void keyPressed(KeyEvent e)
	{
		final Keybind keybind = trigger.get();
		if (keybind == null || !keybind.matches(e))
		{
			return;
		}

		final int keyCode = e.getKeyCode();
		final char keyChar = e.getKeyChar();
		final boolean sendAsEscape = KeyDecision.sendAsEscape(true, game.closeableInterfaceOpen(), game.typing());

		lastPressSentAsEscape.put(keyCode, sendAsEscape);

		if (sendAsEscape)
		{
			e.setKeyCode(KeyEvent.VK_ESCAPE);
			// Esc has no character
			e.setKeyChar(KeyEvent.CHAR_UNDEFINED);
			if (keyChar != KeyEvent.CHAR_UNDEFINED)
			{
				// The matching key typed event (a space) follows; it must not reach the chatbox
				blockedChars.add(keyChar);
			}
		}
		else if (keyChar != KeyEvent.CHAR_UNDEFINED)
		{
			// A repeat after the bank closed: this press is the key itself, so let its character through
			blockedChars.remove(keyChar);
		}
	}

	@Override
	public void keyTyped(KeyEvent e)
	{
		final char keyChar = e.getKeyChar();
		if (keyChar != KeyEvent.CHAR_UNDEFINED && blockedChars.contains(keyChar))
		{
			e.consume();
		}
	}

	@Override
	public void keyReleased(KeyEvent e)
	{
		final char keyChar = e.getKeyChar();
		if (keyChar != KeyEvent.CHAR_UNDEFINED)
		{
			blockedChars.remove(keyChar);
		}

		final Boolean sentAsEscape = lastPressSentAsEscape.remove(e.getKeyCode());
		if (Boolean.TRUE.equals(sentAsEscape))
		{
			e.setKeyCode(KeyEvent.VK_ESCAPE);
			e.setKeyChar(KeyEvent.CHAR_UNDEFINED);
		}
	}

	@Override
	public void focusLost()
	{
		reset();
	}

	void reset()
	{
		lastPressSentAsEscape.clear();
		blockedChars.clear();
	}
}
