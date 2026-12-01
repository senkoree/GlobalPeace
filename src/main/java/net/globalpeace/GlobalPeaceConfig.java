package net.globalpeace;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Stored in {@code config/globalpeace.json}. */
public final class GlobalPeaceConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve(GlobalPeaceClient.MOD_ID + ".json");

	private static GlobalPeaceConfig instance = new GlobalPeaceConfig();

	/** true = global chat is hidden. */
	public boolean hideGlobalChat = true;
	/** Tag that marks global chat, without brackets: "G" matches "[G]". */
	public String globalTag = "G";
	/** true = "[+] Nick" / "[-] Nick" join/leave lines are hidden. Off by default. */
	public boolean hideJoinLeave = false;

	public static GlobalPeaceConfig get() {
		return instance;
	}

	public static void load() {
		if (Files.exists(FILE)) {
			try (Reader reader = Files.newBufferedReader(FILE, StandardCharsets.UTF_8)) {
				GlobalPeaceConfig loaded = GSON.fromJson(reader, GlobalPeaceConfig.class);
				if (loaded != null) {
					if (loaded.globalTag == null || loaded.globalTag.isBlank()) {
						loaded.globalTag = "G";
					}
					instance = loaded;
				}
			} catch (IOException | JsonParseException e) {
				GlobalPeaceClient.LOGGER.warn("Could not read {}, using defaults", FILE, e);
			}
		}
		save();
	}

	public static void save() {
		try {
			Files.createDirectories(FILE.getParent());
			try (Writer writer = Files.newBufferedWriter(FILE, StandardCharsets.UTF_8)) {
				GSON.toJson(instance, writer);
			}
		} catch (IOException e) {
			GlobalPeaceClient.LOGGER.warn("Could not save {}", FILE, e);
		}
	}
}
