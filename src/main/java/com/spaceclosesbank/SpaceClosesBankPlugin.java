package com.spaceclosesbank;

import com.google.inject.Provides;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.input.KeyManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;

@Slf4j
@PluginDescriptor(
	name = "Space Closes Bank",
	description = "Your trigger key (Space by default) closes the bank like Esc, and still types and confirms everywhere else",
	tags = {"bank", "space", "escape", "esc", "close", "key", "fletching", "skilling"}
)
public class SpaceClosesBankPlugin extends Plugin
{
	@Inject
	private Client client;

	@Inject
	private KeyManager keyManager;

	@Inject
	private SpaceClosesBankConfig config;

	private SpaceClosesBankListener listener;

	/** True until the "Esc closes the current interface" setting has been checked for this login. */
	private boolean escSettingCheckPending;

	@Override
	protected void startUp()
	{
		listener = new SpaceClosesBankListener(config::triggerKey, new ClientGameView(client, config));
		keyManager.registerKeyListener(listener);
		escSettingCheckPending = true;
	}

	@Override
	protected void shutDown()
	{
		keyManager.unregisterKeyListener(listener);
		listener = null;
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() == GameState.LOGIN_SCREEN)
		{
			// Check again on the next login (world hops do not pass through the login screen)
			escSettingCheckPending = true;
		}
	}

	@Subscribe
	public void onGameTick(GameTick tick)
	{
		if (!escSettingCheckPending)
		{
			return;
		}
		escSettingCheckPending = false;

		// %keybinding_esc_to_close in the game's own scripts (varbit 4681)
		if (client.getVarbitValue(VarbitID.KEYBINDING_ESC_TO_CLOSE) == 0)
		{
			client.addChatMessage(ChatMessageType.GAMEMESSAGE, "",
				"Space Closes Bank: turn on \"Esc closes the current interface\" in your keybinding settings, "
					+ "or the trigger key cannot close the bank.", null);
		}
	}

	@Provides
	SpaceClosesBankConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(SpaceClosesBankConfig.class);
	}
}
