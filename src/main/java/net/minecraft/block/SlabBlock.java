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
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public abstract class SlabBlock extends Block {
    public static final EnumProperty HALF = EnumProperty.of("half", SlabBlock__Half.class);

    public SlabBlock(Material var1) {
        super(var1);
        if (this.isDouble()) {
            this.opaqueCube = true;
        } else {
            this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
        }

        this.setOpacity(255);
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        if (this.isDouble()) {
            this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        } else {
            BlockState var3 = var1.getBlockState(var2);
            if (var3.getBlock() == this) {
                if (var3.get(HALF) == SlabBlock__Half.TOP) {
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
    public void addCollisions(World var1, BlockPos var2, BlockState var3, Box var4, List var5, Entity var6) {
        this.updateShape(var1, var2);
        super.addCollisions(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public boolean isSolidRender() {
        return this.isDouble();
    }

    @Override
    public BlockState getPlacementState(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        BlockState var9 = super.getPlacementState(var1, var2, var3, var4, var5, var6, var7, var8).set(HALF, SlabBlock__Half.BOTTOM);
        if (this.isDouble()) {
            return var9;
        } else {
            return var3 != Direction.DOWN && (var3 == Direction.UP || !(var5 > 0.5)) ? var9 : var9.set(HALF, SlabBlock__Half.TOP);
        }
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return this.isDouble() ? 2 : 1;
    }

    @Override
    public boolean isCube() {
        return this.isDouble();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, BlockPos var2, Direction var3) {
        if (this.isDouble()) {
            return super.shouldRenderFace(var1, var2, var3);
        }

        if (var3 != Direction.UP && var3 != Direction.DOWN && !super.shouldRenderFace(var1, var2, var3)) {
            return false;
        }

        BlockPos var4 = var2.offset(var3.getOpposite());
        BlockState var5 = var1.getBlockState(var2);
        BlockState var6 = var1.getBlockState(var4);
        boolean var7 = isSingleSlab(var5.getBlock()) && var5.get(HALF) == SlabBlock__Half.TOP;
        boolean var8 = isSingleSlab(var6.getBlock()) && var6.get(HALF) == SlabBlock__Half.TOP;
        if (var8) {
            if (var3 == Direction.DOWN) {
                return true;
            } else {
                return var3 == Direction.UP && super.shouldRenderFace(var1, var2, var3) ? true : !isSingleSlab(var5.getBlock()) || !var7;
            }
        } else if (var3 == Direction.UP) {
            return true;
        } else {
            return var3 == Direction.DOWN && super.shouldRenderFace(var1, var2, var3) ? true : !isSingleSlab(var5.getBlock()) || var7;
        }
    }

    @Environment(EnvType.CLIENT)
    private static boolean isSingleSlab(Block var0) {
        return var0 == Blocks.STONE_SLAB || var0 == Blocks.WOODEN_SLAB || var0 == Blocks.RED_SANDSTONE_SLAB;
    }

    public abstract String getName(int i);

    @Override
    public int getPickItemMetadata(World var1, BlockPos var2) {
        return super.getPickItemMetadata(var1, var2) & 7;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        if (isSingleSlab(this)) {
            return Item.byBlock(this);
        } else if (this == Blocks.DOUBLE_STONE_SLAB) {
            return Item.byBlock(Blocks.STONE_SLAB);
        } else if (this == Blocks.DOUBLE_WOODEN_SLAB) {
            return Item.byBlock(Blocks.WOODEN_SLAB);
        } else {
            return this == Blocks.DOUBLE_RED_SANDSTONE_SLAB ? Item.byBlock(Blocks.RED_SANDSTONE_SLAB) : Item.byBlock(Blocks.STONE_SLAB);
        }
    }

    public abstract boolean isDouble();

    public abstract Property getVariantProperty();

    public abstract Object getVariant(ItemStack itemStack);
}

