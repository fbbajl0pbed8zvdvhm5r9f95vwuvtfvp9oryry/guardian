package net.minecraft.block;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.stat.Stats;
import net.minecraft.util.HttpUtil;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;

public class BeaconBlock extends BlockWithBlockEntity {
    public BeaconBlock() {
        super(Material.GLASS, MapColor.DIAMOND);
        this.setStrength(3.0F);
        this.setCreativeModeTab(CreativeModeTab.MISC);
    }

    @Override
    public BlockEntity createBlockEntity(World world, int i) {
        return new BeaconBlockEntity();
    }

    @Override
    public boolean use(
        World world,
        BlockPos blockPos,
        BlockState blockState,
        PlayerEntity playerEntity,
        InteractionHand interactionHand,
        @Nullable ItemStack itemStack,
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
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.MODEL;
    }

    @Override
    public void onPlaced(World world, BlockPos blockPos, BlockState blockState, LivingEntity livingEntity, ItemStack itemStack) {
        super.onPlaced(world, blockPos, blockState, livingEntity, itemStack);
        if (itemStack.hasCustomHoverName()) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof BeaconBlockEntity) {
                ((BeaconBlockEntity)blockEntity).setCustomName(itemStack.getHoverName());
            }
        }
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block) {
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof BeaconBlockEntity) {
            ((BeaconBlockEntity)blockEntity).update();
            world.addBlockEvent(blockPos, this, 1, 0);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    public static void updateBeam(final World world, final BlockPos blockPos) {
        HttpUtil.DOWNLOAD_THREAD_FACTORY.submit(new Runnable() {
            @Override
            public void run() {
                WorldChunk worldChunk = world.getChunk(blockPos);

                for (int i = blockPos.getY() - 1; i >= 0; i--) {
                    final BlockPos blockPosx = new BlockPos(blockPos.getX(), i, blockPos.getZ());
                    if (!worldChunk.hasSkyAccess(blockPosx)) {
                        break;
                    }

                    BlockState blockState = world.getBlockState(blockPosx);
                    if (blockState.getBlock() == Blocks.BEACON) {
                        ((ServerWorld)world).executeTask(new Runnable() {
                            @Override
                            public void run() {
                                BlockEntity blockEntity = world.getBlockEntity(blockPos);
                                if (blockEntity instanceof BeaconBlockEntity) {
                                    ((BeaconBlockEntity)blockEntity).update();
                                    world.addBlockEvent(blockPos, Blocks.BEACON, 1, 0);
                                }
                            }
                        });
                    }
                }
            }
        });
    }
}

