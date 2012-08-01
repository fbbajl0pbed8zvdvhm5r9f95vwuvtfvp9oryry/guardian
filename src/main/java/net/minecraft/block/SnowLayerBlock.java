package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.Box;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class SnowLayerBlock extends Block {
    protected SnowLayerBlock(int var1, int var2) {
        super(var1, var2, Material.SNOW_LAYER);
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public Box getCollisionShape(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockMetadata(var2, var3, var4) & 7;
        return var5 >= 3 ? Box.getPool().create(var2 + this.minX, var3 + this.minY, var4 + this.minZ, var2 + this.maxX, var3 + 0.5F, var4 + this.maxZ) : null;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public void updateShape(WorldView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockMetadata(var2, var3, var4) & 7;
        float var6 = 2 * (1 + var5) / 16.0F;
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, var6, 1.0F);
    }

    @Override
    public boolean canBePlaced(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlock(var2, var3 - 1, var4);
        return var5 != 0 && (var5 == Block.LEAVES.id || Block.BY_ID[var5].isSolidRender()) ? var1.getMaterial(var2, var3 - 1, var4).blocksMovement() : false;
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, int var5) {
        this.canBePlacedOrBreak(var1, var2, var3, var4);
    }

    private boolean canBePlacedOrBreak(World var1, int var2, int var3, int var4) {
        if (!this.canBePlaced(var1, var2, var3, var4)) {
            this.dropItems(var1, var2, var3, var4, var1.getBlockMetadata(var2, var3, var4), 0);
            var1.setBlock(var2, var3, var4, 0);
            return false;
        } else {
            return true;
        }
    }

    @Override
    public void afterMinedByPlayer(World var1, PlayerEntity var2, int var3, int var4, int var5, int var6) {
        int var7 = Item.SNOWBALL.id;
        float var8 = 0.7F;
        double var9 = var1.random.nextFloat() * var8 + (1.0F - var8) * 0.5;
        double var11 = var1.random.nextFloat() * var8 + (1.0F - var8) * 0.5;
        double var13 = var1.random.nextFloat() * var8 + (1.0F - var8) * 0.5;
        ItemEntity var15 = new ItemEntity(var1, var3 + var9, var4 + var11, var5 + var13, new ItemStack(var7, 1, 0));
        var15.pickUpDelay = 10;
        var1.addEntity(var15);
        var1.setBlock(var3, var4, var5, 0);
        var2.incrementStat(Stats.BLOCKS_MINED[this.id], 1);
    }

    @Override
    public int getDropItem(int var1, Random var2, int var3) {
        return Item.SNOWBALL.id;
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 0;
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
        if (var1.getLight(LightType.BLOCK, var2, var3, var4) > 11) {
            this.dropItems(var1, var2, var3, var4, var1.getBlockMetadata(var2, var3, var4), 0);
            var1.setBlock(var2, var3, var4, 0);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, int var2, int var3, int var4, int var5) {
        return var5 == 1 ? true : super.shouldRenderFace(var1, var2, var3, var4, var5);
    }
}

