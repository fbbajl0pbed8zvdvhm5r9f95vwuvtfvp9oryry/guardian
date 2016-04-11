package net.minecraft.item;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.sound.BlockSounds;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;

public class BlockItem extends Item {
    protected final Block block;

    public BlockItem(Block block) {
        this.block = block;
    }

    public BlockItem setKey(String string) {
        super.setKey(string);
        return this;
    }

    @Override
    public InteractionResult useOn(
        ItemStack itemStack,
        PlayerEntity playerEntity,
        World world,
        BlockPos blockPos,
        InteractionHand interactionHand,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        BlockState blockState = world.getBlockState(blockPos);
        Block block = blockState.getBlock();
        if (!block.canBeReplaced(world, blockPos)) {
            blockPos = blockPos.offset(direction);
        }

        if (itemStack.size != 0
            && playerEntity.canUseItemOn(blockPos, direction, itemStack)
            && world.canPlace(this.block, blockPos, false, direction, null, itemStack)) {
            int i = this.getBlockMetadata(itemStack.getMetadata());
            BlockState blockState2 = this.block.getPlacementState(world, blockPos, direction, f, g, h, i, playerEntity);
            if (world.setBlockState(blockPos, blockState2, 11)) {
                blockState2 = world.getBlockState(blockPos);
                if (blockState2.getBlock() == this.block) {
                    setBlockNbt(world, playerEntity, blockPos, itemStack);
                    this.block.onPlaced(world, blockPos, blockState2, playerEntity, itemStack);
                }

                BlockSounds blockSounds = this.block.getSounds();
                world.playSound(
                    playerEntity,
                    blockPos,
                    blockSounds.getPlacing(),
                    SoundCategory.BLOCKS,
                    (blockSounds.getVolume() + 1.0F) / 2.0F,
                    blockSounds.getPitch() * 0.8F
                );
                itemStack.size--;
            }

            return InteractionResult.SUCCESS;
        } else {
            return InteractionResult.FAIL;
        }
    }

    public static boolean setBlockNbt(World world, @Nullable PlayerEntity playerEntity, BlockPos blockPos, ItemStack itemStack) {
        MinecraftServer minecraftServer = world.getServer();
        if (minecraftServer == null) {
            return false;
        }

        if (itemStack.hasNbt() && itemStack.getNbt().contains("BlockEntityTag", 10)) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity != null) {
                if (!world.isClient
                    && blockEntity.requireOpForPlacingWithNbt()
                    && (playerEntity == null || !minecraftServer.getPlayerManager().isOp(playerEntity.getGameProfile()))) {
                    return false;
                }

                NbtCompound nbtCompound = new NbtCompound();
                NbtCompound nbtCompound2 = (NbtCompound)nbtCompound.copy();
                blockEntity.writeNbt(nbtCompound);
                NbtCompound nbtCompound3 = (NbtCompound)itemStack.getNbt().get("BlockEntityTag");
                nbtCompound.merge(nbtCompound3);
                nbtCompound.putInt("x", blockPos.getX());
                nbtCompound.putInt("y", blockPos.getY());
                nbtCompound.putInt("z", blockPos.getZ());
                if (!nbtCompound.equals(nbtCompound2)) {
                    blockEntity.readNbt(nbtCompound);
                    blockEntity.markDirty();
                    return true;
                }
            }
        }

        return false;
    }

    @Environment(EnvType.CLIENT)
    public boolean onPlace(World world, BlockPos blockPos, Direction direction, PlayerEntity playerEntity, ItemStack itemStack) {
        Block block = world.getBlockState(blockPos).getBlock();
        if (block == Blocks.SNOW_LAYER) {
            direction = Direction.UP;
        } else if (!block.canBeReplaced(world, blockPos)) {
            blockPos = blockPos.offset(direction);
        }

        return world.canPlace(this.block, blockPos, false, direction, null, itemStack);
    }

    @Override
    public String getTranslationKey(ItemStack itemStack) {
        return this.block.getTranslationKey();
    }

    @Override
    public String getTranslationKey() {
        return this.block.getTranslationKey();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public CreativeModeTab getCreativeModeTab() {
        return this.block.getCreativeModeTab();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item item, CreativeModeTab creativeModeTab, List<ItemStack> list) {
        this.block.addToCreativeMenu(item, creativeModeTab, list);
    }

    public Block getBlock() {
        return this.block;
    }
}

