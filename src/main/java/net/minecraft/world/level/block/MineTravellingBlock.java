package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.MineTravellingBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class MineTravellingBlock extends BaseEntityBlock {
    public static final MapCodec<MineTravellingBlock> CODEC = simpleCodec(MineTravellingBlock::new);
    private static final VoxelShape SHAPE = Block.cube(12.0);

    @Override
    public MapCodec<MineTravellingBlock> codec() {
        return CODEC;
    }

    protected MineTravellingBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new MineTravellingBlockEntity(blockPos, blockState);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState blockState, BlockEntityType<T> blockEntityType) {
        return createTickerHelper(
            blockEntityType,
            BlockEntityType.MINE_TRAVELLING_BLOCK_ENTITY,
            level.isClientSide ? MineTravellingBlockEntity::gatewayAnimationTick : MineTravellingBlockEntity::portalTick
        );
    }

    @Override
    public void animateTick(BlockState blockState, Level level, BlockPos blockPos, RandomSource randomSource) {
        if (level.getBlockEntity(blockPos) instanceof MineTravellingBlockEntity mineTravellingBlockEntity) {
            int i = mineTravellingBlockEntity.getParticleAmount() * 2;

            for (int j = 0; j < i; j++) {
                double d = blockPos.getX() + randomSource.nextDouble();
                double e = blockPos.getY() + randomSource.nextDouble();
                double f = blockPos.getZ() + randomSource.nextDouble();
                double g = (randomSource.nextDouble() - 0.5) * 0.5;
                double h = (randomSource.nextDouble() - 0.5) * 0.5;
                double k = (randomSource.nextDouble() - 0.5) * 0.5;
                int l = randomSource.nextInt(2) * 2 - 1;
                if (randomSource.nextBoolean()) {
                    f = blockPos.getZ() + 0.5 + 0.25 * l;
                    k = randomSource.nextFloat() * 2.0F * l;
                } else {
                    d = blockPos.getX() + 0.5 + 0.25 * l;
                    g = randomSource.nextFloat() * 2.0F * l;
                }

                level.addParticle(ParticleTypes.MINE_TRAVEL, d, e, f, g, h, k);
            }
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState blockState, Level level, BlockPos blockPos, Player player, BlockHitResult blockHitResult) {
        BlockEntity blockEntity = level.getBlockEntity(blockPos);
        if (player instanceof ServerPlayer serverPlayer
            && level instanceof ServerLevel serverLevel
            && blockEntity instanceof MineTravellingBlockEntity mineTravellingBlockEntity) {
            if (mineTravellingBlockEntity.isRevisitBlock() && !serverLevel.isMine()) {
                serverLevel.leaveForMine(blockPos, true, Optional.of(serverPlayer.getUUID()));
            } else if (serverLevel.isMine() && serverPlayer.isRevisiting()) {
                serverLevel.respawnPlayerIntoHub(serverPlayer, serverPlayerx -> serverPlayerx.getInventory().clearContent());
            } else {
                serverLevel.toggledMineTravellingBlock(blockPos);
            }
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader levelReader, BlockPos blockPos, BlockState blockState, boolean bl) {
        return ItemStack.EMPTY;
    }

    @Override
    protected boolean canBeReplaced(BlockState blockState, Fluid fluid) {
        return false;
    }

    @Override
    protected VoxelShape getShape(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, CollisionContext collisionContext) {
        return SHAPE;
    }

    @Override
    protected RenderShape getRenderShape(BlockState blockState) {
        return RenderShape.INVISIBLE;
    }

    public static void createBlock(Level level, BlockPos blockPos, ResourceKey<LevelStem> resourceKey, boolean bl) {
        level.destroyBlock(blockPos, true, null);
        if (level.setBlock(blockPos, Blocks.MINE_TRAVELLING_BLOCK.defaultBlockState(), 2)
            && level.getBlockEntity(blockPos) instanceof MineTravellingBlockEntity mineTravellingBlockEntity) {
            mineTravellingBlockEntity.setDimension(resourceKey);
            mineTravellingBlockEntity.setRevisitBlock(bl);
        }

        level.globalLevelEvent(1038, blockPos, 0);
    }
}

