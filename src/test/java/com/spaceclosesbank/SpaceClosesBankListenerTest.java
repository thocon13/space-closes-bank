package com.spaceclosesbank;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import java.awt.Canvas;
import java.awt.Component;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import net.runelite.client.config.Keybind;
import org.junit.Before;
import org.junit.Test;

public class SpaceClosesBankListenerTest
{
	private static final Component SOURCE = new Canvas();

	private FakeGame game;
	private Keybind trigger;
	private SpaceClosesBankListener listener;

	private static class FakeGame implements GameView
	{
		boolean interfaceOpen;
		boolean typing;

		@Override
		public boolean closeableInterfaceOpen()
		{
			return interfaceOpen;
		}

		@Override
		public boolean typing()
		{
			return typing;
		}
	}

	@Before
	public void setUp()
	{
		game = new FakeGame();
		trigger = new Keybind(KeyEvent.VK_SPACE, 0);
		listener = new SpaceClosesBankListener(() -> trigger, game);
	}

	/**
	 * Real keyboard events get their extended key code from the OS, and RuneLite's
	 * Keybind.matches reads it. Events built in Java leave it at 0, so this sets it
	 * the way the OS would. Like a real event, it keeps the physical key's code
	 * even after setKeyCode() rewrites the key code.
	 */
	private static class PhysicalKeyEvent extends KeyEvent
	{
		private final int physicalKeyCode;

		PhysicalKeyEvent(int id, int modifiers, int keyCode, char keyChar)
		{
			super(SOURCE, id, 0, modifiers, keyCode, keyChar);
			this.physicalKeyCode = keyCode;
		}

		@Override
		public int getExtendedKeyCode()
		{
			return physicalKeyCode;
		}
	}

	private static KeyEvent pressed(int keyCode, char keyChar)
	{
		return new PhysicalKeyEvent(KeyEvent.KEY_PRESSED, 0, keyCode, keyChar);
	}

	private static KeyEvent released(int keyCode, char keyChar)
	{
		return new PhysicalKeyEvent(KeyEvent.KEY_RELEASED, 0, keyCode, keyChar);
	}

	private static KeyEvent typed(char keyChar)
	{
		return new PhysicalKeyEvent(KeyEvent.KEY_TYPED, 0, KeyEvent.VK_UNDEFINED, keyChar);
	}

	/** Runs press then typed for one physical (or auto-repeat) key press, returns the press. */
	private KeyEvent pressSpace(KeyEvent[] typedOut)
	{
		KeyEvent press = pressed(KeyEvent.VK_SPACE, ' ');
		listener.keyPressed(press);
		KeyEvent type = typed(' ');
		listener.keyTyped(type);
		typedOut[0] = type;
		return press;
	}

	@Test
	public void spaceWithBankOpenBecomesEscapeAndTypesNothing()
	{
		game.interfaceOpen = true;
		KeyEvent[] typedOut = new KeyEvent[1];

		KeyEvent press = pressSpace(typedOut);
		assertEquals(KeyEvent.VK_ESCAPE, press.getKeyCode());
		assertEquals(KeyEvent.CHAR_UNDEFINED, press.getKeyChar());
		assertTrue("the space character must not reach the chatbox", typedOut[0].isConsumed());

		KeyEvent release = released(KeyEvent.VK_SPACE, ' ');
		listener.keyReleased(release);
		assertEquals(KeyEvent.VK_ESCAPE, release.getKeyCode());
	}

	@Test
	public void spaceWithBankOpenWhileTypingStaysSpace()
	{
		game.interfaceOpen = true;
		game.typing = true;
		KeyEvent[] typedOut = new KeyEvent[1];

		KeyEvent press = pressSpace(typedOut);
		assertEquals(KeyEvent.VK_SPACE, press.getKeyCode());
		assertEquals(' ', press.getKeyChar());
		assertFalse(typedOut[0].isConsumed());

		KeyEvent release = released(KeyEvent.VK_SPACE, ' ');
		listener.keyReleased(release);
		assertEquals(KeyEvent.VK_SPACE, release.getKeyCode());
	}

	@Test
	public void spaceWithNoInterfaceOpenStaysSpace()
	{
		KeyEvent[] typedOut = new KeyEvent[1];

		KeyEvent press = pressSpace(typedOut);
		assertEquals(KeyEvent.VK_SPACE, press.getKeyCode());
		assertFalse(typedOut[0].isConsumed());
	}

	@Test
	public void heldSpaceIsEscapeWhileBankOpenThenSpaceOnceClosed()
	{
		KeyEvent[] typedOut = new KeyEvent[1];

		// Physical press with the bank open
		game.interfaceOpen = true;
		KeyEvent first = pressSpace(typedOut);
		assertEquals(KeyEvent.VK_ESCAPE, first.getKeyCode());
		assertTrue(typedOut[0].isConsumed());

		// Bank closes; OS auto-repeat presses keep arriving with no release in between
		game.interfaceOpen = false;
		KeyEvent repeat1 = pressSpace(typedOut);
		assertEquals(KeyEvent.VK_SPACE, repeat1.getKeyCode());
		assertEquals(' ', repeat1.getKeyChar());
		assertFalse("repeats after the bank closes must type/confirm normally", typedOut[0].isConsumed());

		KeyEvent repeat2 = pressSpace(typedOut);
		assertEquals(KeyEvent.VK_SPACE, repeat2.getKeyCode());
		assertFalse(typedOut[0].isConsumed());

		// The release matches the last press, which was Space
		KeyEvent release = released(KeyEvent.VK_SPACE, ' ');
		listener.keyReleased(release);
		assertEquals(KeyEvent.VK_SPACE, release.getKeyCode());
	}

	@Test
	public void heldSpaceRepeatsAreEscapeForAsLongAsBankStaysOpen()
	{
		game.interfaceOpen = true;
		KeyEvent[] typedOut = new KeyEvent[1];

		for (int i = 0; i < 3; i++)
		{
			KeyEvent press = pressSpace(typedOut);
			assertEquals(KeyEvent.VK_ESCAPE, press.getKeyCode());
			assertTrue(typedOut[0].isConsumed());
		}
	}

	@Test
	public void otherKeysAreUntouched()
	{
		game.interfaceOpen = true;

		KeyEvent a = pressed(KeyEvent.VK_A, 'a');
		listener.keyPressed(a);
		assertEquals(KeyEvent.VK_A, a.getKeyCode());
		KeyEvent typeA = typed('a');
		listener.keyTyped(typeA);
		assertFalse(typeA.isConsumed());

		KeyEvent esc = pressed(KeyEvent.VK_ESCAPE, KeyEvent.CHAR_UNDEFINED);
		listener.keyPressed(esc);
		assertEquals(KeyEvent.VK_ESCAPE, esc.getKeyCode());
		KeyEvent escRelease = released(KeyEvent.VK_ESCAPE, KeyEvent.CHAR_UNDEFINED);
		listener.keyReleased(escRelease);
		assertEquals(KeyEvent.VK_ESCAPE, escRelease.getKeyCode());
	}

	@Test
	public void spaceWithModifierDoesNotMatchPlainSpaceTrigger()
	{
		game.interfaceOpen = true;
		KeyEvent shiftSpace = new PhysicalKeyEvent(KeyEvent.KEY_PRESSED, InputEvent.SHIFT_DOWN_MASK,
			KeyEvent.VK_SPACE, ' ');
		listener.keyPressed(shiftSpace);
		assertEquals(KeyEvent.VK_SPACE, shiftSpace.getKeyCode());
	}

	@Test
	public void customTriggerKeyWorks()
	{
		trigger = new Keybind(KeyEvent.VK_X, 0);
		game.interfaceOpen = true;

		KeyEvent x = pressed(KeyEvent.VK_X, 'x');
		listener.keyPressed(x);
		assertEquals(KeyEvent.VK_ESCAPE, x.getKeyCode());

		KeyEvent space = pressed(KeyEvent.VK_SPACE, ' ');
		listener.keyPressed(space);
		assertEquals("Space is not special once the trigger is changed", KeyEvent.VK_SPACE, space.getKeyCode());
	}

	@Test
	public void focusLostForgetsHeldState()
	{
		game.interfaceOpen = true;
		KeyEvent[] typedOut = new KeyEvent[1];
		pressSpace(typedOut);

		listener.focusLost();

		KeyEvent release = released(KeyEvent.VK_SPACE, ' ');
		listener.keyReleased(release);
		assertEquals(KeyEvent.VK_SPACE, release.getKeyCode());
		KeyEvent type = typed(' ');
		listener.keyTyped(type);
		assertFalse(type.isConsumed());
	}
}
