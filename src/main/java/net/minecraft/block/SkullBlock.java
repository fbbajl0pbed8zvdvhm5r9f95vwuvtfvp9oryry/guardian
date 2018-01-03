package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public abstract class SkullBlock extends BlockWithBlockEntity {
    private final FloorSkullBlock.Type type;

    public SkullBlock(FloorSkullBlock.Type type) {
        super(Material.DECORATION);
        this.type = type;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasCustomMiningProgress(BlockState blockState) {
        return true;
    }

    @Override
    public BlockEntity createBlockEntity(World world) {
        return new SkullBlockEntity();
    }

    @Override
    public void dropItems(BlockState blockState, World world, BlockPos blockPos, float f, int i) {
    }

    @Override
    public void beforeMinedByPlayer(World world, BlockPos blockPos, BlockState blockState, PlayerEntity playerEntity) {
        if (!world.isClient && playerEntity.abilities.creativeMode) {
            SkullBlockEntity.doNotDrop(world, blockPos);
        }

        super.beforeMinedByPlayer(world, blockPos, blockState, playerEntity);
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }

    @Override
    public void onRemoved(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
        if (blockState.getBlock() != blockState2.getBlock() && !world.isClient) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof SkullBlockEntity) {
                SkullBlockEntity skullBlockEntity = (SkullBlockEntity)blockEntity;
                if (skullBlockEntity.shouldDropWhenMined()) {
                    ItemStack itemStack = this.getPickItem(world, blockPos, blockState);
                    Block block = skullBlockEntity.getBlockState().getBlock();
                    if ((block == Blocks.PLAYER_HEAD || block == Blocks.PLAYER_WALL_HEAD) && skullBlockEntity.getProfile() != null) {
                        NbtCompound nbtCompound = new NbtCompound();
                        NbtUtils.writeProfile(nbtCompound, skullBlockEntity.getProfile());
                        itemStack.getOrCreateNbt().put("SkullOwner", nbtCompound);
                    }

                    dropItem(world, blockPos, itemStack);
                }
            }

            super.onRemoved(blockState, world, blockPos, blockState2);
        }
    }

    @Environment(EnvType.CLIENT)
    public FloorSkullBlock.Type getType() {
        return this.type;
    }
}

