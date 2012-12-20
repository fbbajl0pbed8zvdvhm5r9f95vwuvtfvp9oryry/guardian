package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.util.class_830;
import net.minecraft.util.math.Box;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public abstract class SlabBlock extends Block {
    private final boolean field_283;

    public SlabBlock(int var1, boolean var2, Material var3) {
        super(var1, 6, var3);
        this.field_283 = var2;
        if (var2) {
            field_493[var1] = true;
        } else {
            this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
        }

        this.method_462(255);
    }

    @Override
    public void onRender(BlockView var1, int var2, int var3, int var4) {
        if (this.field_283) {
            this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        } else {
            boolean var5 = (var1.getBlockData(var2, var3, var4) & 8) != 0;
            if (var5) {
                this.setBoundingBox(0.0F, 0.5F, 0.0F, 1.0F, 1.0F, 1.0F);
            } else {
                this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
            }
        }
    }

    @Override
    public void setBlockItemBounds() {
        if (this.field_283) {
            this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        } else {
            this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
        }
    }

    @Override
    public void appendCollisionBoxes(World var1, int var2, int var3, int var4, Box var5, List var6, Entity var7) {
        this.onRender(var1, var2, var3, var4);
        super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
    }

    @Override
    public int method_395(int var1) {
        return this.method_396(var1, 0);
    }

    @Override
    public boolean hasTransparency() {
        return this.field_283;
    }

    @Override
    public int method_4185(World var1, int var2, int var3, int var4, int var5, float var6, float var7, float var8, int var9) {
        if (this.field_283) {
            return var9;
        } else {
            return var5 != 0 && (var5 == 1 || !(var7 > 0.5)) ? var9 : var9 | 8;
        }
    }

    @Override
    public int getDropCount(Random var1) {
        return this.field_283 ? 2 : 1;
    }

    @Override
    public int method_431(int var1) {
        return var1 & 7;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return this.field_283;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderSide(BlockView var1, int var2, int var3, int var4, int var5) {
        if (this.field_283) {
            return super.shouldRenderSide(var1, var2, var3, var4, var5);
        }

        if (var5 != 1 && var5 != 0 && !super.shouldRenderSide(var1, var2, var3, var4, var5)) {
            return false;
        }

        int var6 = var2;
        int var7 = var3;
        int var8 = var4;
        var6 += class_830.field_3062[class_830.field_3061[var5]];
        var7 += class_830.field_3063[class_830.field_3061[var5]];
        var8 += class_830.field_3064[class_830.field_3061[var5]];
        boolean var9 = (var1.getBlockData(var6, var7, var8) & 8) != 0;
        if (var9) {
            if (var5 == 0) {
                return true;
            } else {
                return var5 == 1 && super.shouldRenderSide(var1, var2, var3, var4, var5)
                    ? true
                    : !method_324(var1.getBlock(var2, var3, var4)) || (var1.getBlockData(var2, var3, var4) & 8) == 0;
            }
        } else if (var5 == 1) {
            return true;
        } else {
            return var5 == 0 && super.shouldRenderSide(var1, var2, var3, var4, var5)
                ? true
                : !method_324(var1.getBlock(var2, var3, var4)) || (var1.getBlockData(var2, var3, var4) & 8) != 0;
        }
    }

    @Environment(EnvType.CLIENT)
    private static boolean method_324(int var0) {
        return var0 == Block.STONE_SLAB.id || var0 == Block.WOODEN_SLAB.id;
    }

    public abstract String getVariantTranslationKey(int slabType);

    @Override
    public int method_463(World var1, int var2, int var3, int var4) {
        return super.method_463(var1, var2, var3, var4) & 7;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_407(World var1, int var2, int var3, int var4) {
        if (method_324(this.id)) {
            return this.id;
        } else if (this.id == Block.DOUBLE_STONE_SLAB.id) {
            return Block.STONE_SLAB.id;
        } else {
            return this.id == Block.DOUBLE_WOODEN_SLAB.id ? Block.WOODEN_SLAB.id : Block.STONE_SLAB.id;
        }
    }
}

