package dev.pearlcolors.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

/** Saved to config/pearlcolors.json */
public class PearlConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("pearlcolors.json");
	private static PearlConfig instance;

	public boolean enabled = true;
	public boolean colorOwn = true;
	public boolean colorEnemy = true;
	public boolean glow = true;
	public boolean trail = true;
	public int ownColor = 0x00FF40;   // green
	public int enemyColor = 0xFF1A1A; // red

	public static PearlConfig get() {
		if (instance == null) load();
		return instance;
	}

	public static void load() {
		try {
			if (Files.exists(FILE)) instance = GSON.fromJson(Files.readString(FILE), PearlConfig.class);
		} catch (Exception ignored) {}
		if (instance == null) instance = new PearlConfig();
	}

	public static void save() {
		try {
			Files.writeString(FILE, GSON.toJson(get()));
		} catch (Exception ignored) {}
	}

	public void reset() {
		PearlConfig d = new PearlConfig();
		enabled = d.enabled; colorOwn = d.colorOwn; colorEnemy = d.colorEnemy;
		glow = d.glow; trail = d.trail; ownColor = d.ownColor; enemyColor = d.enemyColor;
	}
}
