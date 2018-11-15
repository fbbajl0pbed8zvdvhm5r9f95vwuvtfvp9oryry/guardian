package net.minecraft.block;

import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.stat.Stats;
import net.minecraft.util.HttpUtil;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public class BeaconBlock extends BlockWithBlockEntity {
    public BeaconBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity createBlockEntity(BlockView blockView) {
        return new BeaconBlockEntity();
    }

    @Override
    public boolean use(
        BlockState blockState,
        World world,
        BlockPos blockPos,
        PlayerEntity playerEntity,
        InteractionHand interactionHand,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        if (world.isClient) {
            return true;
        }

        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof BeaconBlockEntity) {
            playerEntity.openChestMenu((BeaconBlockEntity)blockEntity);
            playerEntity.incrementStat(Stats.BEACON_INTERACTIONS);
        }

        return true;
    }

    @Override
    public boolean isSolid(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return false;
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.MODEL;
    }

    @Override
    public void onPlaced(World world, BlockPos blockPos, BlockState blockState, LivingEntity livingEntity, ItemStack itemStack) {
        if (itemStack.hasCustomHoverName()) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof BeaconBlockEntity) {
                ((BeaconBlockEntity)blockEntity).setCustomName(itemStack.getHoverName());
            }
        }
    }

    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    public static void updateBeam(World world, BlockPos blockPos) {
        HttpUtil.DOWNLOAD_THREAD_FACTORY.submit(() -> {
            for (int i = blockPos.getY() - 1; i >= 0; i--) {
                BlockPos blockPos2 = new BlockPos(blockPos.getX(), i, blockPos.getZ());
                if (!world.hasSkyAccess(blockPos2)) {
                    break;
                }

                BlockState blockState = world.getBlockState(blockPos2);
                if (blockState.getBlock() == Blocks.BEACON) {
                    world.getServer().submitAsync(() -> {
                        BlockEntity blockEntity = world.getBlockEntity(blockPos2);
                        if (blockEntity instanceof BeaconBlockEntity) {
                            ((BeaconBlockEntity)blockEntity).update();
                            world.addBlockEvent(blockPos2, Blocks.BEACON, 1, 0);
                        }
                    });
                }
            }
        });
    }
}

