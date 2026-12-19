package as.sirhephaistos.soulscience.config;

import as.sirhephaistos.soulscience.SoulScience;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Plain JSON config in config/soulscience.json. Missing keys fall back to defaults; the file is rewritten on load. */
public final class SoulConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("soulscience.json");

	private static Data data = new Data();

	public static final class Data {
		/** Kills of one species needed to complete a strand. */
		public int defaultKillsPerStrand = 20;
		/** Per-mob overrides, e.g. "minecraft:cow": 10. */
		public Map<String, Integer> killsPerStrandOverrides = new LinkedHashMap<>();
		/** When true a Soul Siphon also works from the main inventory, not only the charm slot. */
		public boolean siphonWorksFromInventory = true;
		/** Strands the basic and advanced siphon can track at once. */
		public int basicSiphonStrands = 1;
		public int advancedSiphonStrands = 5;
	}

	private SoulConfig() {}

	public static Data get() {
		return data;
	}

	public static int killsFor(EntityType<?> type) {
		String key = BuiltInRegistries.ENTITY_TYPE.getKey(type).toString();
		Integer override = data.killsPerStrandOverrides.get(key);
		return Math.max(1, override != null ? override : data.defaultKillsPerStrand);
	}

	public static void load() {
		try {
			if (Files.exists(FILE)) {
				try (Reader r = Files.newBufferedReader(FILE)) {
					Data read = GSON.fromJson(r, Data.class);
					if (read != null) data = read;
				}
			}
			if (data.killsPerStrandOverrides == null) data.killsPerStrandOverrides = new LinkedHashMap<>();
			try (Writer w = Files.newBufferedWriter(FILE)) {
				GSON.toJson(data, w);
			}
		} catch (IOException | RuntimeException e) {
			SoulScience.LOGGER.error("Could not read config/soulscience.json, using defaults", e);
			data = new Data();
		}
	}
}
