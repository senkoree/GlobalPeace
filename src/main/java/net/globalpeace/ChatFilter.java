package net.globalpeace;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;

/**
 * Detects global chat lines such as {@code [Мир: Торговля] [G] _LyDer_: текст}
 * and join/leave lines such as {@code [+] Kotokon_} / {@code [-] HlegaI}.
 * <p>
 * For global chat only the bracketed tags at the very start of the line are inspected, so a
 * player who writes "[G]" inside their own message in local chat is not hidden.
 */
public final class ChatFilter {
	private static final AtomicInteger HIDDEN_THIS_SESSION = new AtomicInteger();
	private static final Pattern JOIN_LEAVE = Pattern.compile("\\[[+-]]\\s+[^\\s:]+");

	private ChatFilter() {
	}

	public static boolean shouldHide(Component message) {
		GlobalPeaceConfig config = GlobalPeaceConfig.get();
		if (!config.hideGlobalChat && !config.hideJoinLeave) {
			return false;
		}
		String text = ChatFormatting.stripFormatting(message.getString());
		if (text == null) {
			return false;
		}
		boolean hide = (config.hideGlobalChat && isGlobal(text, config.globalTag))
				|| (config.hideJoinLeave && isJoinLeave(text));
		if (hide) {
			HIDDEN_THIS_SESSION.incrementAndGet();
		}
		return hide;
	}

	public static int hiddenThisSession() {
		return HIDDEN_THIS_SESSION.get();
	}

	/** "[+] Nick" / "[-] Nick": the tag plus a single word, nothing after it. */
	static boolean isJoinLeave(String text) {
		return JOIN_LEAVE.matcher(text.strip()).matches();
	}

	/** Expects text with formatting codes already stripped. */
	static boolean isGlobal(String text, String globalTag) {
		if (globalTag == null || globalTag.isBlank()) {
			return false;
		}
		String wanted = globalTag.trim();
		int i = 0;
		int length = text.length();
		while (true) {
			while (i < length && Character.isWhitespace(text.charAt(i))) {
				i++;
			}
			if (i >= length || text.charAt(i) != '[') {
				return false;
			}
			int close = text.indexOf(']', i + 1);
			if (close < 0) {
				return false;
			}
			if (text.substring(i + 1, close).trim().equalsIgnoreCase(wanted)) {
				return true;
			}
			i = close + 1;
		}
	}
}
