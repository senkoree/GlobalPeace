package net.globalpeace;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class GlobalPeaceClient implements ClientModInitializer {
	public static final String MOD_ID = "globalpeace";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitializeClient() {
		GlobalPeaceConfig.load();

		// Server/plugin chat lines (the "[System] [CHAT]" ones in the log) arrive as game messages.
		ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) ->
				overlay || !ChatFilter.shouldHide(message));

		// Some servers send chat as signed player messages instead, so filter those too.
		ClientReceiveMessageEvents.ALLOW_CHAT.register((message, signedMessage, sender, params, receptionTimestamp) ->
				!ChatFilter.shouldHide(message));
	}
}
