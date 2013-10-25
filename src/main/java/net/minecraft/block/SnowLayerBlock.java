package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.Box;
import net.minecraft.world.BlockView;
import net.minecraft.world.LightType;
import net.minecraft.world.World;

public class SnowLayerBlock extends Block {
    protected SnowLayerBlock() {
        super(Material.SNOW_LAYER);
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
        this.setTickRandomly(true);
        this.setItemGroup(ItemGroup.DECORATIONS);
        this.updateBoundingBox(0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.side = var1.registerTexture("snow");
    }

    @Override
    public Box getBoundingBox(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4) & 7;
        float var6 = 0.125F;
        return Box.method_22400()
            .method_22403(
                var2 + this.boundingBoxMinX,
                var3 + this.boundingBoxMinY,
                var4 + this.boundingBoxMinZ,
                var2 + this.boundingBoxMaxX,
                var3 + var5 * var6,
                var4 + this.boundingBoxMaxZ
            );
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
    public void setBlockItemBounds() {
        this.updateBoundingBox(0);
    }

    @Override
    public void onRender(BlockView var1, int var2, int var3, int var4) {
        this.updateBoundingBox(var1.getBlockData(var2, var3, var4));
    }

    protected void updateBoundingBox(int var1) {
        int var2 = var1 & 7;
        float var3 = 2 * (1 + var2) / 16.0F;
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, var3, 1.0F);
    }

    @Override
    public boolean canPlaceBlockAt(World var1, int var2, int var3, int var4) {
        Block var5 = var1.getBlock(var2, var3 - 1, var4);
        if (var5 != Blocks.ICE && var5 != Blocks.PACKED_ICE) {
            if (var5.getMaterial() == Material.FOLIAGE) {
                return true;
            } else {
                return var5 == this && (var1.getBlockData(var2, var3 - 1, var4) & 7) == 7 ? true : var5.hasTransparency() && var5.material.blocksMovement();
            }
        } else {
            return false;
        }
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, Block var5) {
        this.method_488(var1, var2, var3, var4);
    }

    private boolean method_488(World var1, int var2, int var3, int var4) {
        if (!this.canPlaceBlockAt(var1, var2, var3, var4)) {
            this.canStayPlaced(var1, var2, var3, var4, var1.getBlockData(var2, var3, var4), 0);
            var1.method_4722(var2, var3, var4);
            return false;
        } else {
            return true;
        }
    }

    @Override
    public void method_424(World var1, PlayerEntity var2, int var3, int var4, int var5, int var6) {
        int var7 = var6 & 7;
        this.method_422(var1, var3, var4, var5, new ItemStack(Items.SNOWBALL, var7 + 1, 0));
        var1.method_4722(var3, var4, var5);
        var2.incrementStat(Stats.BLOCK_STATS[Block.getIdByBlock(this)], 1);
    }

    @Override
    public Item method_398(int var1, Random var2, int var3) {
        return Items.SNOWBALL;
    }

    @Override
    public int getDropCount(Random var1) {
        return 0;
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        if (var1.method_3667(LightType.BLOCK, var2, var3, var4) > 11) {
            this.canStayPlaced(var1, var2, var3, var4, var1.getBlockData(var2, var3, var4), 0);
            var1.method_4722(var2, var3, var4);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderSide(BlockView var1, int var2, int var3, int var4, int var5) {
        return var5 == 1 ? true : super.shouldRenderSide(var1, var2, var3, var4, var5);
    }
}

