package com.spaceclosesbank;

import net.runelite.api.Client;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.VarClientID;
import net.runelite.api.widgets.Widget;

/**
 * Reads "which interface is open" and "is a text input in use" from the client.
 * Called from the AWT key event thread, the same way the core Key Remapping
 * plugin reads widgets and client vars.
 */
class ClientGameView implements GameView
{
	private final Client client;
	private final SpaceClosesBankConfig config;

	ClientGameView(Client client, SpaceClosesBankConfig config)
	{
		this.client = client;
		this.config = config;
	}

	@Override
	public boolean closeableInterfaceOpen()
	{
		return (config.bank() && isOpen(InterfaceID.Bankmain.UNIVERSE))
			|| (config.depositBox() && isOpen(InterfaceID.BankDepositbox.UNIVERSE))
			|| (config.grandExchange() && isOpen(InterfaceID.GeOffers.UNIVERSE))
			|| (config.shops() && isOpen(InterfaceID.Shopmain.UNIVERSE));
	}

	@Override
	public boolean typing()
	{
		// A focused input field widget (used by some newer interfaces)
		if (client.getFocusedInputFieldWidget() != null)
		{
			return true;
		}

		// Any chatbox prompt: bank search (mode 11), "Enter amount", "Enter name" and so on.
		// The game's own scripts set meslayermode to 0 when no prompt is open.
		if (client.getVarcIntValue(VarClientID.MESLAYERMODE) != 0)
		{
			return true;
		}

		// A chat message is being typed
		final String chatInput = client.getVarcStrValue(VarClientID.CHATINPUT);
		return chatInput != null && !chatInput.isEmpty();
	}

	private boolean isOpen(int componentId)
	{
		final Widget widget = client.getWidget(componentId);
		return widget != null && !widget.isSelfHidden();
	}
}
