package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.Box;
import net.minecraft.world.BlockView;
import net.minecraft.world.LightType;
import net.minecraft.world.World;

public class SnowLayerBlock extends Block {
    protected SnowLayerBlock(int var1, int var2) {
        super(var1, var2, Material.SNOW_LAYER);
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
        this.setTickRandomly(true);
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    @Override
    public Box getBoundingBox(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4) & 7;
        return var5 >= 3
            ? Box.getLocalPool()
                .getOrCreate(
                    var2 + this.boundingBoxMinX,
                    var3 + this.boundingBoxMinY,
                    var4 + this.boundingBoxMinZ,
                    var2 + this.boundingBoxMaxX,
                    var3 + 0.5F,
                    var4 + this.boundingBoxMaxZ
                )
            : null;
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public void onRender(BlockView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4) & 7;
        float var6 = 2 * (1 + var5) / 16.0F;
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, var6, 1.0F);
    }

    @Override
    public boolean canPlaceBlockAt(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlock(var2, var3 - 1, var4);
        return var5 != 0 && (var5 == Block.LEAVES.id || Block.BLOCKS[var5].hasTransparency()) ? var1.getMaterial(var2, var3 - 1, var4).blocksMovement() : false;
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, int var5) {
        this.method_488(var1, var2, var3, var4);
    }

    private boolean method_488(World var1, int var2, int var3, int var4) {
        if (!this.canPlaceBlockAt(var1, var2, var3, var4)) {
            this.canStayPlaced(var1, var2, var3, var4, var1.getBlockData(var2, var3, var4), 0);
            var1.method_3690(var2, var3, var4, 0);
            return false;
        } else {
            return true;
        }
    }

    @Override
    public void method_424(World var1, PlayerEntity var2, int var3, int var4, int var5, int var6) {
        int var7 = Item.SNOWBALL.id;
        float var8 = 0.7F;
        double var9 = var1.random.nextFloat() * var8 + (1.0F - var8) * 0.5;
        double var11 = var1.random.nextFloat() * var8 + (1.0F - var8) * 0.5;
        double var13 = var1.random.nextFloat() * var8 + (1.0F - var8) * 0.5;
        ItemEntity var15 = new ItemEntity(var1, var3 + var9, var4 + var11, var5 + var13, new ItemStack(var7, 1, 0));
        var15.pickupDelay = 10;
        var1.spawnEntity(var15);
        var1.method_3690(var3, var4, var5, 0);
        var2.incrementStat(Stats.BLOCK_STATS[this.id], 1);
    }

    @Override
    public int method_398(int var1, Random var2, int var3) {
        return Item.SNOWBALL.id;
    }

    @Override
    public int getDropCount(Random var1) {
        return 0;
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        if (var1.method_3667(LightType.BLOCK, var2, var3, var4) > 11) {
            this.canStayPlaced(var1, var2, var3, var4, var1.getBlockData(var2, var3, var4), 0);
            var1.method_3690(var2, var3, var4, 0);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderSide(BlockView var1, int var2, int var3, int var4, int var5) {
        return var5 == 1 ? true : super.shouldRenderSide(var1, var2, var3, var4, var5);
    }
}

