package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.Property;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;

public class SlabItem extends BlockItem {
    private final SlabBlock singleSlab;
    private final SlabBlock doubleSlab;

    public SlabItem(Block block, SlabBlock slabBlock, SlabBlock slabBlock2) {
        super(block);
        this.singleSlab = slabBlock;
        this.doubleSlab = slabBlock2;
        this.setMaxDamage(0);
        this.setHasCustomData(true);
    }

    @Override
    public int getBlockMetadata(int i) {
        return i;
    }

    @Override
    public String getTranslationKey(ItemStack itemStack) {
        return this.singleSlab.getName(itemStack.getMetadata());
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
        if (itemStack.size != 0 && playerEntity.canUseItemOn(blockPos.offset(direction), direction, itemStack)) {
            Object object = this.singleSlab.getVariant(itemStack);
            BlockState blockState = world.getBlockState(blockPos);
            if (blockState.getBlock() == this.singleSlab) {
                Property property = this.singleSlab.getVariantProperty();
                Comparable comparable = blockState.get(property);
                SlabBlock.Half half = blockState.get(SlabBlock.HALF);
                if ((direction == Direction.UP && half == SlabBlock.Half.BOTTOM || direction == Direction.DOWN && half == SlabBlock.Half.TOP)
                    && comparable == object) {
                    BlockState blockState2 = this.doubleSlab.defaultState().set(property, comparable);
                    Box box = blockState2.getCollisionShape(world, blockPos);
                    if (box != Block.EMPTY_BLOCK_SHAPE && world.isUnobstructed(box.move(blockPos)) && world.setBlockState(blockPos, blockState2, 11)) {
                        world.playSound(
                            blockPos.getX() + 0.5F,
                            blockPos.getY() + 0.5F,
                            blockPos.getZ() + 0.5F,
                            this.doubleSlab.sounds.getPlacing(),
                            (this.doubleSlab.sounds.getVolume() + 1.0F) / 2.0F,
                            this.doubleSlab.sounds.getPitch() * 0.8F
                        );
                        itemStack.size--;
                    }

                    return InteractionResult.SUCCESS;
                }
            }

            return this.combineSlabs(itemStack, world, blockPos.offset(direction), object)
                ? InteractionResult.SUCCESS
                : super.useOn(itemStack, playerEntity, world, blockPos, interactionHand, direction, f, g, h);
        } else {
            return InteractionResult.FAIL;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean onPlace(World world, BlockPos blockPos, Direction direction, PlayerEntity playerEntity, ItemStack itemStack) {
        BlockPos blockPos2 = blockPos;
        Property property = this.singleSlab.getVariantProperty();
        Object object = this.singleSlab.getVariant(itemStack);
        BlockState blockState = world.getBlockState(blockPos);
        if (blockState.getBlock() == this.singleSlab) {
            boolean bl = blockState.get(SlabBlock.HALF) == SlabBlock.Half.TOP;
            if ((direction == Direction.UP && !bl || direction == Direction.DOWN && bl) && object == blockState.get(property)) {
                return true;
            }
        }

        blockPos = blockPos.offset(direction);
        BlockState blockState2 = world.getBlockState(blockPos);
        return blockState2.getBlock() == this.singleSlab && object == blockState2.get(property)
            ? true
            : super.onPlace(world, blockPos2, direction, playerEntity, itemStack);
    }

    private boolean combineSlabs(ItemStack itemStack, World world, BlockPos blockPos, Object object) {
        BlockState blockState = world.getBlockState(blockPos);
        if (blockState.getBlock() == this.singleSlab) {
            Comparable comparable = blockState.get((Property<Comparable>)this.singleSlab.getVariantProperty());
            if (comparable == object) {
                BlockState blockState2 = this.doubleSlab.defaultState().set(this.singleSlab.getVariantProperty(), comparable);
                Box box = blockState2.getCollisionShape(world, blockPos);
                if (box != Block.EMPTY_BLOCK_SHAPE && world.isUnobstructed(box.move(blockPos)) && world.setBlockState(blockPos, blockState2, 11)) {
                    world.playSound(
                        blockPos.getX() + 0.5F,
                        blockPos.getY() + 0.5F,
                        blockPos.getZ() + 0.5F,
                        this.doubleSlab.sounds.getPlacing(),
                        (this.doubleSlab.sounds.getVolume() + 1.0F) / 2.0F,
                        this.doubleSlab.sounds.getPitch() * 0.8F
                    );
                    itemStack.size--;
                }

                return true;
            }
        }

        return false;
    }
}

