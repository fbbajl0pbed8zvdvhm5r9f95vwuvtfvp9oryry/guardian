package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2192;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Property;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public abstract class SlabBlock extends Block {
    public static final EnumProperty HALF = EnumProperty.of("half", class_2192.class);

    public SlabBlock(Material var1) {
        super(var1);
        if (this.isDoubleSlab()) {
            this.fullBlock = true;
        } else {
            this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
        }

        this.setOpacity(255);
    }

    @Override
    protected boolean requiresSilkTouch() {
        return false;
    }

    @Override
    public void setBoundingBox(BlockView var1, BlockPos var2) {
        if (this.isDoubleSlab()) {
            this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        } else {
            BlockState var3 = var1.getBlockState(var2);
            if (var3.getBlock() == this) {
                if (var3.get(HALF) == class_2192.TOP) {
                    this.setBoundingBox(0.0F, 0.5F, 0.0F, 1.0F, 1.0F, 1.0F);
                } else {
                    this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
                }
            }
        }
    }

    @Override
    public void setBlockItemBounds() {
        if (this.isDoubleSlab()) {
            this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        } else {
            this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
        }
    }

    @Override
    public void appendCollisionBoxes(World var1, BlockPos var2, BlockState var3, Box var4, List var5, Entity var6) {
        this.setBoundingBox(var1, var2);
        super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public boolean hasTransparency() {
        return this.isDoubleSlab();
    }

    @Override
    public BlockState getStateFromData(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        BlockState var9 = super.getStateFromData(var1, var2, var3, var4, var5, var6, var7, var8).with(HALF, class_2192.BOTTOM);
        if (this.isDoubleSlab()) {
            return var9;
        } else {
            return var3 != Direction.DOWN && (var3 == Direction.UP || !(var5 > 0.5)) ? var9 : var9.with(HALF, class_2192.TOP);
        }
    }

    @Override
    public int getDropCount(Random var1) {
        return this.isDoubleSlab() ? 2 : 1;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return this.isDoubleSlab();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isSideInvisible(BlockView var1, BlockPos var2, Direction var3) {
        if (this.isDoubleSlab()) {
            return super.isSideInvisible(var1, var2, var3);
        }

        if (var3 != Direction.UP && var3 != Direction.DOWN && !super.isSideInvisible(var1, var2, var3)) {
            return false;
        }

        BlockPos var4 = var2.offset(var3.getOpposite());
        BlockState var5 = var1.getBlockState(var2);
        BlockState var6 = var1.getBlockState(var4);
        boolean var7 = isSlab(var5.getBlock()) && var5.get(HALF) == class_2192.TOP;
        boolean var8 = isSlab(var6.getBlock()) && var6.get(HALF) == class_2192.TOP;
        if (var8) {
            if (var3 == Direction.DOWN) {
                return true;
            } else {
                return var3 == Direction.UP && super.isSideInvisible(var1, var2, var3) ? true : !isSlab(var5.getBlock()) || !var7;
            }
        } else if (var3 == Direction.UP) {
            return true;
        } else {
            return var3 == Direction.DOWN && super.isSideInvisible(var1, var2, var3) ? true : !isSlab(var5.getBlock()) || var7;
        }
    }

    @Environment(EnvType.CLIENT)
    protected static boolean isSlab(Block var0) {
        return var0 == Blocks.STONE_SLAB || var0 == Blocks.WOODEN_SLAB || var0 == Blocks.STONE_SLAB2;
    }

    public abstract String getVariantTranslationKey(int slabType);

    @Override
    public int getMeta(World var1, BlockPos var2) {
        return super.getMeta(var1, var2) & 7;
    }

    public abstract boolean isDoubleSlab();

    public abstract Property getSlabProperty();

    public abstract Object getSlabType(ItemStack stack);
}

