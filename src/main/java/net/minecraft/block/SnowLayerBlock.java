package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.Box;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class SnowLayerBlock extends Block {
    protected SnowLayerBlock() {
        super(Material.SNOW_LAYER);
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
        this.updateShape(0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite("snow");
    }

    @Override
    public Box getCollisionShape(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockMetadata(var2, var3, var4) & 7;
        float var6 = 0.125F;
        return Box.getPool().create(var2 + this.minX, var3 + this.minY, var4 + this.minZ, var2 + this.maxX, var3 + var5 * var6, var4 + this.maxZ);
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
    public void resetShape() {
        this.updateShape(0);
    }

    @Override
    public void updateShape(WorldView var1, int var2, int var3, int var4) {
        this.updateShape(var1.getBlockMetadata(var2, var3, var4));
    }

    protected void updateShape(int var1) {
        int var2 = var1 & 7;
        float var3 = 2 * (1 + var2) / 16.0F;
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, var3, 1.0F);
    }

    @Override
    public boolean canBePlaced(World var1, int var2, int var3, int var4) {
        Block var5 = var1.getBlock(var2, var3 - 1, var4);
        if (var5 != Blocks.ICE && var5 != Blocks.PACKED_ICE) {
            if (var5.getMaterial() == Material.LEAVES) {
                return true;
            } else {
                return var5 == this && (var1.getBlockMetadata(var2, var3 - 1, var4) & 7) == 7 ? true : var5.isSolidRender() && var5.material.blocksMovement();
            }
        } else {
            return false;
        }
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, Block var5) {
        this.canBePlacedOrBreak(var1, var2, var3, var4);
    }

    private boolean canBePlacedOrBreak(World var1, int var2, int var3, int var4) {
        if (!this.canBePlaced(var1, var2, var3, var4)) {
            this.dropItems(var1, var2, var3, var4, var1.getBlockMetadata(var2, var3, var4), 0);
            var1.removeBlock(var2, var3, var4);
            return false;
        } else {
            return true;
        }
    }

    @Override
    public void afterMinedByPlayer(World var1, PlayerEntity var2, int var3, int var4, int var5, int var6) {
        int var7 = var6 & 7;
        this.dropItem(var1, var3, var4, var5, new ItemStack(Items.SNOWBALL, var7 + 1, 0));
        var1.removeBlock(var3, var4, var5);
        var2.incrementStat(Stats.BLOCKS_MINED[Block.getId(this)], 1);
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return Items.SNOWBALL;
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 0;
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
        if (var1.getLight(LightType.BLOCK, var2, var3, var4) > 11) {
            this.dropItems(var1, var2, var3, var4, var1.getBlockMetadata(var2, var3, var4), 0);
            var1.removeBlock(var2, var3, var4);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, int var2, int var3, int var4, int var5) {
        return var5 == 1 ? true : super.shouldRenderFace(var1, var2, var3, var4, var5);
    }
}

