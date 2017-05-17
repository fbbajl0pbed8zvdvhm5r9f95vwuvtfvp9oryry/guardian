package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BedBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.sound.BlockSounds;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;

public class BedItem extends Item {
    public BedItem() {
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
        this.setMaxDamage(0);
        this.setHasCustomData(true);
    }

    @Override
    public InteractionResult useOn(
        PlayerEntity playerEntity, World world, BlockPos blockPos, InteractionHand interactionHand, Direction direction, float f, float g, float h
    ) {
        if (world.isClient) {
            return InteractionResult.SUCCESS;
        }

        if (direction != Direction.UP) {
            return InteractionResult.FAIL;
        }

        BlockState blockState = world.getBlockState(blockPos);
        Block block = blockState.getBlock();
        boolean bl = block.canBeReplaced(world, blockPos);
        if (!bl) {
            blockPos = blockPos.up();
        }

        int i = MathHelper.floor(playerEntity.yaw * 4.0F / 360.0F + 0.5) & 3;
        Direction direction2 = Direction.byIdHorizontal(i);
        BlockPos blockPos2 = blockPos.offset(direction2);
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (playerEntity.canUseItemOn(blockPos, direction, itemStack) && playerEntity.canUseItemOn(blockPos2, direction, itemStack)) {
            BlockState blockState2 = world.getBlockState(blockPos2);
            boolean bl2 = blockState2.getBlock().canBeReplaced(world, blockPos2);
            boolean bl3 = bl || world.isAir(blockPos);
            boolean bl4 = bl2 || world.isAir(blockPos2);
            if (bl3 && bl4 && world.getBlockState(blockPos.down()).isFullBlock() && world.getBlockState(blockPos2.down()).isFullBlock()) {
                BlockState blockState3 = Blocks.BED
                    .defaultState()
                    .set(BedBlock.OCCUPIED, false)
                    .set(BedBlock.FACING, direction2)
                    .set(BedBlock.PART, BedBlock.Part.FOOT);
                world.setBlockState(blockPos, blockState3, 10);
                world.setBlockState(blockPos2, blockState3.set(BedBlock.PART, BedBlock.Part.HEAD), 10);
                BlockSounds blockSounds = blockState3.getBlock().getSounds();
                world.playSound(
                    null, blockPos, blockSounds.getPlacing(), SoundCategory.BLOCKS, (blockSounds.getVolume() + 1.0F) / 2.0F, blockSounds.getPitch() * 0.8F
                );
                BlockEntity blockEntity = world.getBlockEntity(blockPos2);
                if (blockEntity instanceof BedBlockEntity) {
                    ((BedBlockEntity)blockEntity).setColor(itemStack);
                }

                BlockEntity blockEntity2 = world.getBlockEntity(blockPos);
                if (blockEntity2 instanceof BedBlockEntity) {
                    ((BedBlockEntity)blockEntity2).setColor(itemStack);
                }

                world.onBlockChanged(blockPos, block, false);
                world.onBlockChanged(blockPos2, blockState2.getBlock(), false);
                if (playerEntity instanceof ServerPlayerEntity) {
                    CriterionTriggers.PLACED_BLOCK.run((ServerPlayerEntity)playerEntity, blockPos, itemStack);
                }

                itemStack.decrease(1);
                return InteractionResult.SUCCESS;
            } else {
                return InteractionResult.FAIL;
            }
        } else {
            return InteractionResult.FAIL;
        }
    }

    @Override
    public String getTranslationKey(ItemStack itemStack) {
        return super.getTranslationKey() + "." + DyeColor.byId(itemStack.getMetadata()).getName();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(CreativeModeTab creativeModeTab, DefaultedList<ItemStack> defaultedList) {
        if (this.isInCreativeModeTab(creativeModeTab)) {
            for (int i = 0; i < 16; i++) {
                defaultedList.add(new ItemStack(this, 1, i));
            }
        }
    }
}

