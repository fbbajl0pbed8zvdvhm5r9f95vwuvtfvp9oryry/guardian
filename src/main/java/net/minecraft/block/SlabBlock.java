package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.block.state.property.Property;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public abstract class SlabBlock extends Block {
    public static final EnumProperty<SlabBlock.Half> HALF = EnumProperty.of("half", SlabBlock.Half.class);

    public SlabBlock(Material material) {
        super(material);
        if (this.isDouble()) {
            this.opaqueCube = true;
        } else {
            this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
        }

        this.setOpacity(255);
    }

    @Override
    protected boolean hasSilkTouchDrops() {
        return false;
    }

    @Override
    public void updateShape(WorldView worldView, BlockPos blockPos) {
        if (this.isDouble()) {
            this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        } else {
            BlockState blockState = worldView.getBlockState(blockPos);
            if (blockState.getBlock() == this) {
                if (blockState.get(HALF) == SlabBlock.Half.TOP) {
                    this.setShape(0.0F, 0.5F, 0.0F, 1.0F, 1.0F, 1.0F);
                } else {
                    this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
                }
            }
        }
    }

    @Override
    public void resetShape() {
        if (this.isDouble()) {
            this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        } else {
            this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
        }
    }

    @Override
    public void addCollisions(World world, BlockPos blockPos, BlockState blockState, Box box, List<Box> list, Entity entity) {
        this.updateShape(world, blockPos);
        super.addCollisions(world, blockPos, blockState, box, list, entity);
    }

    @Override
    public boolean isSolidRender() {
        return this.isDouble();
    }

    @Override
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        BlockState blockState = super.getPlacementState(world, blockPos, direction, f, g, h, i, livingEntity).set(HALF, SlabBlock.Half.BOTTOM);
        if (this.isDouble()) {
            return blockState;
        } else {
            return direction != Direction.DOWN && (direction == Direction.UP || !(g > 0.5)) ? blockState : blockState.set(HALF, SlabBlock.Half.TOP);
        }
    }

    @Override
    public int getBaseDropCount(Random random) {
        return this.isDouble() ? 2 : 1;
    }

    @Override
    public boolean isCube() {
        return this.isDouble();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView worldView, BlockPos blockPos, Direction direction) {
        if (this.isDouble()) {
            return super.shouldRenderFace(worldView, blockPos, direction);
        }

        if (direction != Direction.UP && direction != Direction.DOWN && !super.shouldRenderFace(worldView, blockPos, direction)) {
            return false;
        }

        BlockPos blockPos2 = blockPos.offset(direction.getOpposite());
        BlockState blockState = worldView.getBlockState(blockPos);
        BlockState blockState2 = worldView.getBlockState(blockPos2);
        boolean bl = isSingleSlab(blockState.getBlock()) && blockState.get(HALF) == SlabBlock.Half.TOP;
        boolean bl2 = isSingleSlab(blockState2.getBlock()) && blockState2.get(HALF) == SlabBlock.Half.TOP;
        if (bl2) {
            if (direction == Direction.DOWN) {
                return true;
            } else {
                return direction == Direction.UP && super.shouldRenderFace(worldView, blockPos, direction) ? true : !isSingleSlab(blockState.getBlock()) || !bl;
            }
        } else if (direction == Direction.UP) {
            return true;
        } else {
            return direction == Direction.DOWN && super.shouldRenderFace(worldView, blockPos, direction) ? true : !isSingleSlab(blockState.getBlock()) || bl;
        }
    }

    @Environment(EnvType.CLIENT)
    protected static boolean isSingleSlab(Block block) {
        return block == Blocks.STONE_SLAB || block == Blocks.WOODEN_SLAB || block == Blocks.RED_SANDSTONE_SLAB || block == Blocks.PURPUR_SLAB;
    }

    public abstract String getName(int i);

    @Override
    public int getPickItemMetadata(World world, BlockPos blockPos) {
        return super.getPickItemMetadata(world, blockPos) & 7;
    }

    public abstract boolean isDouble();

    public abstract Property<?> getVariantProperty();

    public abstract Object getVariant(ItemStack itemStack);

    public enum Half implements StringSerializable {
        TOP("top"),
        BOTTOM("bottom");

        private final String key;

        Half(String string) {
            this.key = string;
        }

        @Override
        public String toString() {
            return this.key;
        }

        @Override
        public String serializeToString() {
            return this.key;
        }
    }
}

