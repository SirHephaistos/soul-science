package as.sirhephaistos.soulscience.block;

import as.sirhephaistos.soulscience.config.SoulConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.Mth;

/** The six spawner values the Resonance Configurator edits, stored under vanilla spawner NBT keys. */
public record SpawnerSettings(int minDelay, int maxDelay, int spawnCount, int maxNearby, int playerRange, int spawnRange) {
	public static final String[] KEYS = {"MinSpawnDelay", "MaxSpawnDelay", "SpawnCount", "MaxNearbyEntities",
			"RequiredPlayerRange", "SpawnRange"};

	public static SpawnerSettings fromTag(CompoundTag tag) {
		return new SpawnerSettings(tag.getShort(KEYS[0]), tag.getShort(KEYS[1]), tag.getShort(KEYS[2]),
				tag.getShort(KEYS[3]), tag.getShort(KEYS[4]), tag.getShort(KEYS[5]));
	}

	public void writeTo(CompoundTag tag) {
		tag.putShort(KEYS[0], (short) minDelay);
		tag.putShort(KEYS[1], (short) maxDelay);
		tag.putShort(KEYS[2], (short) spawnCount);
		tag.putShort(KEYS[3], (short) maxNearby);
		tag.putShort(KEYS[4], (short) playerRange);
		tag.putShort(KEYS[5], (short) spawnRange);
	}

	/** Clamps every value to the server config bounds and keeps maxDelay >= minDelay. */
	public SpawnerSettings clamped() {
		SoulConfig.Bounds b = SoulConfig.get().configuratorBounds;
		int min = Mth.clamp(minDelay, b.minDelayTicks, b.maxDelayTicks);
		int max = Mth.clamp(maxDelay, min, b.maxDelayTicks);
		return new SpawnerSettings(min, max,
				Mth.clamp(spawnCount, 1, b.maxSpawnCount),
				Mth.clamp(maxNearby, 1, b.maxNearbyEntities),
				Mth.clamp(playerRange, b.minPlayerRange, b.maxPlayerRange),
				Mth.clamp(spawnRange, 1, b.maxSpawnRange));
	}

	public void write(FriendlyByteBuf buf) {
		buf.writeVarInt(minDelay).writeVarInt(maxDelay).writeVarInt(spawnCount);
		buf.writeVarInt(maxNearby).writeVarInt(playerRange).writeVarInt(spawnRange);
	}

	public static SpawnerSettings read(FriendlyByteBuf buf) {
		return new SpawnerSettings(buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
				buf.readVarInt(), buf.readVarInt());
	}
}
