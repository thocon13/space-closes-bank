package com.spaceclosesbank;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class KeyDecisionTest
{
	@Test
	public void triggerWithInterfaceOpenAndNotTypingIsEscape()
	{
		assertTrue(KeyDecision.sendAsEscape(true, true, false));
	}

	@Test
	public void triggerWhileTypingIsNotEscape()
	{
		assertFalse(KeyDecision.sendAsEscape(true, true, true));
	}

	@Test
	public void triggerWithNoInterfaceOpenIsNotEscape()
	{
		assertFalse(KeyDecision.sendAsEscape(true, false, false));
		assertFalse(KeyDecision.sendAsEscape(true, false, true));
	}

	@Test
	public void otherKeysAreNeverEscape()
	{
		assertFalse(KeyDecision.sendAsEscape(false, true, false));
		assertFalse(KeyDecision.sendAsEscape(false, true, true));
		assertFalse(KeyDecision.sendAsEscape(false, false, false));
		assertFalse(KeyDecision.sendAsEscape(false, false, true));
	}
}
