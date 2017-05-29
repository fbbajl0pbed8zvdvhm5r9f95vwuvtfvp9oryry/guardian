package net.minecraft.item;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.sound.BlockSounds;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.DefaultedList;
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

    @Override
    public InteractionResult useOn(
        PlayerEntity playerEntity, World world, BlockPos blockPos, InteractionHand interactionHand, Direction direction, float f, float g, float h
    ) {
        BlockState blockState = world.getBlockState(blockPos);
        Block block = blockState.getBlock();
        if (!block.canBeReplaced(world, blockPos)) {
            blockPos = blockPos.offset(direction);
        }

        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (!itemStack.isEmpty() && playerEntity.canUseItemOn(blockPos, direction, itemStack) && world.canPlace(this.block, blockPos, false, direction, null)) {
            int i = this.getBlockMetadata(itemStack.getMetadata());
            BlockState blockState2 = this.block.getPlacementState(world, blockPos, direction, f, g, h, i, playerEntity);
            if (world.setBlockState(blockPos, blockState2, 11)) {
                blockState2 = world.getBlockState(blockPos);
                if (blockState2.getBlock() == this.block) {
                    setBlockNbt(world, playerEntity, blockPos, itemStack);
                    this.block.onPlaced(world, blockPos, blockState2, playerEntity, itemStack);
                    if (playerEntity instanceof ServerPlayerEntity) {
                        CriterionTriggers.PLACED_BLOCK.run((ServerPlayerEntity)playerEntity, blockPos, itemStack);
                    }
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
                itemStack.decrease(1);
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

        NbtCompound nbtCompound = itemStack.getNbt("BlockEntityTag");
        if (nbtCompound != null) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity != null) {
                if (!world.isClient && blockEntity.requireOpForPlacingWithNbt() && (playerEntity == null || !playerEntity.canUseMasterBlocks())) {
                    return false;
                }

                NbtCompound nbtCompound2 = blockEntity.writeNbt(new NbtCompound());
                NbtCompound nbtCompound3 = nbtCompound2.copy();
                nbtCompound2.merge(nbtCompound);
                nbtCompound2.putInt("x", blockPos.getX());
                nbtCompound2.putInt("y", blockPos.getY());
                nbtCompound2.putInt("z", blockPos.getZ());
                if (!nbtCompound2.equals(nbtCompound3)) {
                    blockEntity.readNbt(nbtCompound2);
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

        return world.canPlace(this.block, blockPos, false, direction, null);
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
    public void addToCreativeMenu(CreativeModeTab creativeModeTab, DefaultedList<ItemStack> defaultedList) {
        if (this.isInCreativeModeTab(creativeModeTab)) {
            this.block.addToCreativeMenu(creativeModeTab, defaultedList);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addHoverText(ItemStack itemStack, @Nullable World world, List<String> list, TooltipFlag tooltipFlag) {
        super.addHoverText(itemStack, world, list, tooltipFlag);
        this.block.addHoverText(itemStack, world, list, tooltipFlag);
    }

    public Block getBlock() {
        return this.block;
    }
}

