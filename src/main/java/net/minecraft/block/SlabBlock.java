package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public abstract class SlabBlock extends Block {
    public static final EnumProperty HALF = EnumProperty.of("half", SlabBlock__Half.class);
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
    public void updateShape(WorldView var1, BlockPos var2) {
        if (this.doubleSlab) {
            this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        } else {
            boolean var3 = (var1.getBlockMetadata(var2) & 8) != 0;
            if (var3) {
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
    public void addCollisions(World var1, BlockPos var2, Box var3, List var4, Entity var5) {
        this.updateShape(var1, var2);
        super.addCollisions(var1, var2, var3, var4, var5);
    }

    @Override
    public boolean isSolidRender() {
        return this.doubleSlab;
    }

    @Override
    public int getRenderType() {
        return 3;
    }

    @Override
    public int getPlacementMetadata(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7) {
        if (this.doubleSlab) {
            return var7;
        } else {
            return var3 != Direction.DOWN && (var3 == Direction.UP || !(var5 > 0.5)) ? var7 : var7 | 8;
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
    public boolean shouldRenderFace(WorldView var1, BlockPos var2, Direction var3) {
        if (this.doubleSlab) {
            return super.shouldRenderFace(var1, var2, var3);
        }

        if (var3 != Direction.UP && var3 != Direction.DOWN && !super.shouldRenderFace(var1, var2, var3)) {
            return false;
        }

        BlockPos var4 = var2.offset(var3.getOpposite());
        boolean var5 = (var1.getBlockMetadata(var4) & 8) != 0;
        if (var5) {
            if (var3 == Direction.DOWN) {
                return true;
            } else {
                return var3 == Direction.UP && super.shouldRenderFace(var1, var2, var3)
                    ? true
                    : !isSingleSlab(var1.getBlock(var2)) || (var1.getBlockMetadata(var2) & 8) == 0;
            }
        } else if (var3 == Direction.UP) {
            return true;
        } else {
            return var3 == Direction.DOWN && super.shouldRenderFace(var1, var2, var3)
                ? true
                : !isSingleSlab(var1.getBlock(var2)) || (var1.getBlockMetadata(var2) & 8) != 0;
        }
    }

    @Environment(EnvType.CLIENT)
    private static boolean isSingleSlab(Block var0) {
        return var0 == Blocks.STONE_SLAB || var0 == Blocks.WOODEN_SLAB;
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
        } else {
            return this == Blocks.DOUBLE_WOODEN_SLAB ? Item.byBlock(Blocks.WOODEN_SLAB) : Item.byBlock(Blocks.STONE_SLAB);
        }
    }
}

