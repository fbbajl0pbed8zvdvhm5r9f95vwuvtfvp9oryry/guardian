package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Directions;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public abstract class SlabBlock extends Block {
    protected final boolean doubleSlab;

    public SlabBlock(boolean var1, Material var2) {
        super(var2);
        this.doubleSlab = var1;
        if (var1) {
            this.opaqueCube = true;
        } else {
            this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
        }

        this.setOpacity(255);
    }

    @Override
    public void updateShape(WorldView var1, int var2, int var3, int var4) {
        if (this.doubleSlab) {
            this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        } else {
            boolean var5 = (var1.getBlockMetadata(var2, var3, var4) & 8) != 0;
            if (var5) {
                this.setShape(0.0F, 0.5F, 0.0F, 1.0F, 1.0F, 1.0F);
            } else {
                this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
            }
        }
    }

    @Override
    public void resetShape() {
        if (this.doubleSlab) {
            this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        } else {
            this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
        }
    }

    @Override
    public void addCollisions(World var1, int var2, int var3, int var4, Box var5, List var6, Entity var7) {
        this.updateShape(var1, var2, var3, var4);
        super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
    }

    @Override
    public boolean isSolidRender() {
        return this.doubleSlab;
    }

    @Override
    public int getPlacementMetadata(World var1, int var2, int var3, int var4, int var5, float var6, float var7, float var8, int var9) {
        if (this.doubleSlab) {
            return var9;
        } else {
            return var5 != 0 && (var5 == 1 || !(var7 > 0.5)) ? var9 : var9 | 8;
        }
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return this.doubleSlab ? 2 : 1;
    }

    @Override
    public int getDropItemMetadata(int var1) {
        return var1 & 7;
    }

    @Override
    public boolean isCube() {
        return this.doubleSlab;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, int var2, int var3, int var4, int var5) {
        if (this.doubleSlab) {
            return super.shouldRenderFace(var1, var2, var3, var4, var5);
        }

        if (var5 != 1 && var5 != 0 && !super.shouldRenderFace(var1, var2, var3, var4, var5)) {
            return false;
        }

        int var6 = var2;
        int var7 = var3;
        int var8 = var4;
        var6 += Directions.X_OFFSET[Directions.OPPOSITE[var5]];
        var7 += Directions.Y_OFFSET[Directions.OPPOSITE[var5]];
        var8 += Directions.Z_OFFSET[Directions.OPPOSITE[var5]];
        boolean var9 = (var1.getBlockMetadata(var6, var7, var8) & 8) != 0;
        if (var9) {
            if (var5 == 0) {
                return true;
            } else {
                return var5 == 1 && super.shouldRenderFace(var1, var2, var3, var4, var5)
                    ? true
                    : !isSingleSlab(var1.getBlock(var2, var3, var4)) || (var1.getBlockMetadata(var2, var3, var4) & 8) == 0;
            }
        } else if (var5 == 1) {
            return true;
        } else {
            return var5 == 0 && super.shouldRenderFace(var1, var2, var3, var4, var5)
                ? true
                : !isSingleSlab(var1.getBlock(var2, var3, var4)) || (var1.getBlockMetadata(var2, var3, var4) & 8) != 0;
        }
    }

    @Environment(EnvType.CLIENT)
    private static boolean isSingleSlab(Block var0) {
        return var0 == Blocks.STONE_SLAB || var0 == Blocks.WOODEN_SLAB;
    }

    public abstract String getName(int i);

    @Override
    public int getPickItemMetadata(World var1, int var2, int var3, int var4) {
        return super.getPickItemMetadata(var1, var2, var3, var4) & 7;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, int var2, int var3, int var4) {
        if (isSingleSlab(this)) {
            return Item.byBlock(this);
        } else if (this == Blocks.DOUBLE_STONE_SLAB) {
            return Item.byBlock(Blocks.STONE_SLAB);
        } else {
            return this == Blocks.DOUBLE_WOODEN_SLAB ? Item.byBlock(Blocks.WOODEN_SLAB) : Item.byBlock(Blocks.STONE_SLAB);
        }
    }
}

