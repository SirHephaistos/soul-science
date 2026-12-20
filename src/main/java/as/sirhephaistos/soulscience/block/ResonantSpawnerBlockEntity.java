package as.sirhephaistos.soulscience.block;

import as.sirhephaistos.soulscience.registry.ModBlockEntities;
import as.sirhephaistos.soulscience.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Wraps a vanilla {@link BaseSpawner}. The difference to a vanilla spawner: the spawn data always carries
 * custom spawn rules allowing every light level, which makes the spawner skip the mob's natural spawn rules
 * (grass, light), so passive and modded mobs spawn too. Settings use vanilla spawner NBT keys.
 * A redstone signal pauses it. Once unbound (see {@link #unbind()}) it runs without a player nearby.
 */
public class ResonantSpawnerBlockEntity extends BlockEntity {
	private static final String ENTITY_KEY = "SoulScienceEntity";
	private static final String UNBOUND_KEY = "SoulScienceUnbound";
	private static final String RANGE_KEY = "RequiredPlayerRange";
	/** Vanilla treats a negative player range as "a player is always near". */
	private static final short ALWAYS_NEAR = -1;

	private final BaseSpawner spawner = new BaseSpawner() {
		@Override
		public void broadcastEvent(Level level, BlockPos pos, int id) {
			level.blockEvent(pos, ModBlocks.RESONANT_SPAWNER, id, 0);
		}

		@Override
		public void setNextSpawnData(@Nullable Level level, BlockPos pos, SpawnData data) {
			super.setNextSpawnData(level, pos, data);
			if (level != null) {
				BlockState state = level.getBlockState(pos);
				level.sendBlockUpdated(pos, state, state, 4);
			}
		}
	};

	/** Entity id, kept separately so an empty spawner can be told apart without poking the spawner's internals. */
	@Nullable
	private String entityId;
	/** Unbound spawners run without a player in range, as long as their chunk is loaded and ticking. */
	private boolean unbound;

	public ResonantSpawnerBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.RESONANT_SPAWNER, pos, state);
	}

	public BaseSpawner getSpawner() {
		return spawner;
	}

	public boolean hasEntity() {
		return entityId != null;
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, ResonantSpawnerBlockEntity be) {
		if (be.hasEntity() && !level.hasNeighborSignal(pos)) be.spawner.serverTick((ServerLevel) level, pos);
	}

	public static void clientTick(Level level, BlockPos pos, BlockState state, ResonantSpawnerBlockEntity be) {
		if (be.hasEntity() && !level.hasNeighborSignal(pos)) be.spawner.clientTick(level, pos);
		if (be.unbound && level.random.nextInt(12) == 0)
			level.addParticle(net.minecraft.core.particles.ParticleTypes.END_ROD, pos.getX() + level.random.nextDouble(),
					pos.getY() + level.random.nextDouble(), pos.getZ() + level.random.nextDouble(), 0, 0.01, 0);
	}

	public boolean isUnbound() {
		return unbound;
	}

	/** Lets the spawner run with no player nearby. Returns false if it already was. */
	public boolean unbind() {
		if (unbound || level == null) return false;
		unbound = true;
		CompoundTag tag = new CompoundTag();
		spawner.save(tag);
		tag.putShort(RANGE_KEY, ALWAYS_NEAR);
		spawner.load(level, worldPosition, tag);
		setChanged();
		BlockState state = getBlockState();
		level.sendBlockUpdated(worldPosition, state, state, 3);
		return true;
	}

	/** Sets the spawned species, keeping all other spawner settings. */
	public void setEntity(EntityType<?> type) {
		if (level == null) return;
		String id = BuiltInRegistries.ENTITY_TYPE.getKey(type).toString();

		CompoundTag tag = new CompoundTag();
		spawner.save(tag);
		CompoundTag spawnData = spawnData(id);
		tag.put("SpawnData", spawnData);
		ListTag potentials = new ListTag();
		CompoundTag weighted = new CompoundTag();
		weighted.putInt("weight", 1);
		weighted.put("data", spawnData.copy());
		potentials.add(weighted);
		tag.put("SpawnPotentials", potentials);
		spawner.load(level, worldPosition, tag);

		entityId = id;
		setChanged();
		BlockState state = getBlockState();
		level.sendBlockUpdated(worldPosition, state, state, 3);
	}

	public SpawnerSettings getSettings() {
		CompoundTag tag = new CompoundTag();
		spawner.save(tag);
		return SpawnerSettings.fromTag(tag);
	}

	public void applySettings(SpawnerSettings settings) {
		if (level == null) return;
		CompoundTag tag = new CompoundTag();
		spawner.save(tag);
		settings.clamped().writeTo(tag);
		if (unbound) tag.putShort(RANGE_KEY, ALWAYS_NEAR);
		spawner.load(level, worldPosition, tag);
		setChanged();
		BlockState state = getBlockState();
		level.sendBlockUpdated(worldPosition, state, state, 3);
	}

	private static CompoundTag spawnData(String entityId) {
		CompoundTag entity = new CompoundTag();
		entity.putString("id", entityId);
		CompoundTag anyLight = new CompoundTag();
		anyLight.putInt("min_inclusive", 0);
		anyLight.putInt("max_inclusive", 15);
		CompoundTag rules = new CompoundTag();
		rules.put("block_light_limit", anyLight);
		rules.put("sky_light_limit", anyLight.copy());
		CompoundTag data = new CompoundTag();
		data.put("entity", entity);
		data.put("custom_spawn_rules", rules);
		return data;
	}

	@Override
	public void load(CompoundTag tag) {
		super.load(tag);
		spawner.load(level, worldPosition, tag);
		entityId = tag.contains(ENTITY_KEY) ? tag.getString(ENTITY_KEY) : null;
		unbound = tag.getBoolean(UNBOUND_KEY);
	}

	@Override
	protected void saveAdditional(CompoundTag tag) {
		super.saveAdditional(tag);
		spawner.save(tag);
		if (entityId != null) tag.putString(ENTITY_KEY, entityId);
		if (unbound) tag.putBoolean(UNBOUND_KEY, true);
	}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag() {
		CompoundTag tag = saveWithoutMetadata();
		tag.remove("SpawnPotentials");
		return tag;
	}

	@Override
	public boolean triggerEvent(int id, int param) {
		return level != null && spawner.onEventTriggered(level, id) || super.triggerEvent(id, param);
	}

	/** False so a mined spawner keeps its mob and settings when a survival player places it again. */
	@Override
	public boolean onlyOpCanSetNbt() {
		return false;
	}
}
