package as.sirhephaistos.soulscience.machine;

import as.sirhephaistos.soulscience.registry.ModBlockEntities;
import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;

/** Anima Restructurator: powered by a vertical shaft from below, needs 64 RPM. */
public class RestructuratorBlock extends KineticBlock implements IBE<RestructuratorBlockEntity> {
	public RestructuratorBlock(Properties properties) {
		super(properties);
	}

	@Override
	public Direction.Axis getRotationAxis(BlockState state) {
		return Direction.Axis.Y;
	}

	@Override
	public boolean hasShaftTowards(LevelReader level, BlockPos pos, BlockState state, Direction face) {
		return face == Direction.DOWN;
	}

	@Override
	public SpeedLevel getMinimumRequiredSpeedLevel() {
		return SpeedLevel.MEDIUM;
	}

	@Override
	public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		return onBlockEntityUse(level, pos, be -> be.onUse(player, hand));
	}

	@Override
	public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
		if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof RestructuratorBlockEntity be) {
			Containers.dropContents(level, pos, be.inputs);
			Containers.dropContents(level, pos, be.output);
		}
		super.onRemove(state, level, pos, newState, moving);
	}

	@Override
	public boolean isPathfindable(BlockState state, BlockGetter level, BlockPos pos, PathComputationType type) {
		return false;
	}

	@Override
	public Class<RestructuratorBlockEntity> getBlockEntityClass() {
		return RestructuratorBlockEntity.class;
	}

	@Override
	public BlockEntityType<? extends RestructuratorBlockEntity> getBlockEntityType() {
		return ModBlockEntities.RESTRUCTURATOR;
	}
}
