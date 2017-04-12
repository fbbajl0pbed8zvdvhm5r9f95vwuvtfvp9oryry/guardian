package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.block.state.property.Property;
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
    protected static final Box BOTTOM_SHAPE = new Box(0.0, 0.0, 0.0, 1.0, 0.5, 1.0);
    protected static final Box TOP_SHAPE = new Box(0.0, 0.5, 0.0, 1.0, 1.0, 1.0);

    public SlabBlock(Material material) {
        this(material, material.getColor());
    }

    public SlabBlock(Material material, MapColor mapColor) {
        super(material, mapColor);
        this.opaqueCube = this.isDouble();
        this.setOpacity(255);
    }

    @Override
    protected boolean hasSilkTouchDrops() {
        return false;
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        if (this.isDouble()) {
            return FULL_BLOCK_SHAPE;
        } else {
            return blockState.get(HALF) == SlabBlock.Half.TOP ? TOP_SHAPE : BOTTOM_SHAPE;
        }
    }

    @Override
    public boolean isFullBlock(BlockState blockState) {
        return ((SlabBlock)blockState.getBlock()).isDouble() || blockState.get(HALF) == SlabBlock.Half.TOP;
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        if (((SlabBlock)blockState.getBlock()).isDouble()) {
            return FaceShape.SOLID;
        } else if (direction == Direction.UP && blockState.get(HALF) == SlabBlock.Half.TOP) {
            return FaceShape.SOLID;
        } else {
            return direction == Direction.DOWN && blockState.get(HALF) == SlabBlock.Half.BOTTOM ? FaceShape.SOLID : FaceShape.UNDEFINED;
        }
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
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
    public boolean isCube(BlockState blockState) {
        return this.isDouble();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        if (this.isDouble()) {
            return super.shouldRenderFace(blockState, worldView, blockPos, direction);
        }

        if (direction != Direction.UP && direction != Direction.DOWN && !super.shouldRenderFace(blockState, worldView, blockPos, direction)) {
            return false;
        }

        BlockState blockState2 = worldView.getBlockState(blockPos.offset(direction));
        boolean bl = isSingleSlab(blockState2) && blockState2.get(HALF) == SlabBlock.Half.TOP;
        boolean bl2 = isSingleSlab(blockState) && blockState.get(HALF) == SlabBlock.Half.TOP;
        if (bl2) {
            if (direction == Direction.DOWN) {
                return true;
            } else {
                return direction == Direction.UP && super.shouldRenderFace(blockState, worldView, blockPos, direction)
                    ? true
                    : !isSingleSlab(blockState2) || !bl;
            }
        } else if (direction == Direction.UP) {
            return true;
        } else {
            return direction == Direction.DOWN && super.shouldRenderFace(blockState, worldView, blockPos, direction) ? true : !isSingleSlab(blockState2) || bl;
        }
    }

    @Environment(EnvType.CLIENT)
    protected static boolean isSingleSlab(BlockState blockState) {
        Block block = blockState.getBlock();
        return block == Blocks.STONE_SLAB || block == Blocks.WOODEN_SLAB || block == Blocks.RED_SANDSTONE_SLAB || block == Blocks.PURPUR_SLAB;
    }

    public abstract String getName(int i);

    public abstract boolean isDouble();

    public abstract Property<?> getVariantProperty();

    public abstract Comparable<?> getVariant(ItemStack itemStack);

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

