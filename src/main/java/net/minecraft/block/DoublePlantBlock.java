package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class DoublePlantBlock extends PlantBlock implements Fertilizable {
    public static final String[] TEXTURES = new String[]{"sunflower", "syringa", "grass", "fern", "rose", "paeonia"};
    @Environment(EnvType.CLIENT)
    private Sprite[] bottomSprites;
    @Environment(EnvType.CLIENT)
    private Sprite[] topSprites;
    @Environment(EnvType.CLIENT)
    public Sprite[] sunflowerSprite;

    public DoublePlantBlock() {
        super(Material.PLANT);
        this.setStrength(0.0F);
        this.setSounds(GRASS_SOUNDS);
        this.setKey("doublePlant");
    }

    @Override
    public int getRenderType() {
        return 40;
    }

    @Override
    public void updateShape(WorldView var1, int var2, int var3, int var4) {
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    public int getVariant(WorldView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockMetadata(var2, var3, var4);
        return !isBottomHalf(var5) ? var5 & 7 : var1.getBlockMetadata(var2, var3 - 1, var4) & 7;
    }

    @Override
    public boolean canBePlaced(World var1, int var2, int var3, int var4) {
        return super.canBePlaced(var1, var2, var3, var4) && var1.isAir(var2, var3 + 1, var4);
    }

    @Override
    protected void canSurviveOrBreak(World var1, int var2, int var3, int var4) {
        if (!this.canSurvive(var1, var2, var3, var4)) {
            int var5 = var1.getBlockMetadata(var2, var3, var4);
            if (!isBottomHalf(var5)) {
                this.dropItems(var1, var2, var3, var4, var5, 0);
                if (var1.getBlock(var2, var3 + 1, var4) == this) {
                    var1.setBlockWithMetadata(var2, var3 + 1, var4, Block.byId(0), 0, 2);
                }
            }

            var1.setBlockWithMetadata(var2, var3, var4, Block.byId(0), 0, 2);
        }
    }

    @Override
    public boolean canSurvive(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockMetadata(var2, var3, var4);
        return isBottomHalf(var5)
            ? var1.getBlock(var2, var3 - 1, var4) == this
            : var1.getBlock(var2, var3 + 1, var4) == this && super.canSurvive(var1, var2, var3, var4);
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        if (isBottomHalf(var1)) {
            return null;
        }

        int var4 = getVariant(var1);
        return var4 != 3 && var4 != 2 ? Item.byBlock(this) : null;
    }

    @Override
    public int getDropItemMetadata(int var1) {
        return isBottomHalf(var1) ? 0 : var1 & 7;
    }

    public static boolean isBottomHalf(int var0) {
        return (var0 & 8) != 0;
    }

    public static int getVariant(int var0) {
        return var0 & 7;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        return isBottomHalf(var2) ? this.bottomSprites[0] : this.bottomSprites[var2 & 7];
    }

    @Environment(EnvType.CLIENT)
    public Sprite getSprite(boolean var1, int var2) {
        return var1 ? this.topSprites[var2] : this.bottomSprites[var2];
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(WorldView var1, int var2, int var3, int var4) {
        int var5 = this.getVariant(var1, var2, var3, var4);
        return var5 != 2 && var5 != 3 ? 16777215 : var1.getBiome(var2, var4).getGrassColor(var2, var3, var4);
    }

    public void place(World var1, int var2, int var3, int var4, int var5, int var6) {
        var1.setBlockWithMetadata(var2, var3, var4, this, var5, var6);
        var1.setBlockWithMetadata(var2, var3 + 1, var4, this, 8, var6);
    }

    @Override
    public void onPlaced(World var1, int var2, int var3, int var4, LivingEntity var5, ItemStack var6) {
        int var7 = ((MathHelper.floor(var5.yaw * 4.0F / 360.0F + 0.5) & 3) + 2) % 4;
        var1.setBlockWithMetadata(var2, var3 + 1, var4, this, 8 | var7, 2);
    }

    @Override
    public void afterMinedByPlayer(World var1, PlayerEntity var2, int var3, int var4, int var5, int var6) {
        if (var1.isMultiplayer
            || var2.getItemInHand() == null
            || var2.getItemInHand().getItem() != Items.SHEARS
            || isBottomHalf(var6)
            || !this.onMinedByPlayer(var1, var3, var4, var5, var6, var2)) {
            super.afterMinedByPlayer(var1, var2, var3, var4, var5, var6);
        }
    }

    @Override
    public void beforeMinedByPlayer(World var1, int var2, int var3, int var4, int var5, PlayerEntity var6) {
        if (isBottomHalf(var5)) {
            if (var1.getBlock(var2, var3 - 1, var4) == this) {
                if (!var6.abilities.creativeMode) {
                    int var7 = var1.getBlockMetadata(var2, var3 - 1, var4);
                    int var8 = getVariant(var7);
                    if (var8 != 3 && var8 != 2) {
                        var1.breakBlock(var2, var3 - 1, var4, true);
                    } else {
                        if (!var1.isMultiplayer && var6.getItemInHand() != null && var6.getItemInHand().getItem() == Items.SHEARS) {
                            this.onMinedByPlayer(var1, var2, var3, var4, var7, var6);
                        }

                        var1.removeBlock(var2, var3 - 1, var4);
                    }
                } else {
                    var1.removeBlock(var2, var3 - 1, var4);
                }
            }
        } else if (var6.abilities.creativeMode && var1.getBlock(var2, var3 + 1, var4) == this) {
            var1.setBlockWithMetadata(var2, var3 + 1, var4, Block.byId(0), 0, 2);
        }

        super.beforeMinedByPlayer(var1, var2, var3, var4, var5, var6);
    }

    private boolean onMinedByPlayer(World var1, int var2, int var3, int var4, int var5, PlayerEntity var6) {
        int var7 = getVariant(var5);
        if (var7 != 3 && var7 != 2) {
            return false;
        }

        var6.incrementStat(Stats.BLOCKS_MINED[Block.getId(this)], 1);
        byte var8 = 1;
        if (var7 == 3) {
            var8 = 2;
        }

        this.dropItem(var1, var2, var3, var4, new ItemStack(Blocks.TALLGRASS, 2, var8));
        return true;
    }

    @Override
    public int getPickItemMetadata(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockMetadata(var2, var3, var4);
        return isBottomHalf(var5) ? getVariant(var1.getBlockMetadata(var2, var3 - 1, var4)) : getVariant(var5);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.bottomSprites = new Sprite[TEXTURES.length];
        this.topSprites = new Sprite[TEXTURES.length];

        for (int var2 = 0; var2 < this.bottomSprites.length; var2++) {
            this.bottomSprites[var2] = var1.registerSprite("doublePlant_" + TEXTURES[var2] + "_bottom");
            this.topSprites[var2] = var1.registerSprite("doublePlant_" + TEXTURES[var2] + "_top");
        }

        this.sunflowerSprite = new Sprite[2];
        this.sunflowerSprite[0] = var1.registerSprite("doublePlant_sunflower_front");
        this.sunflowerSprite[1] = var1.registerSprite("doublePlant_sunflower_back");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        for (int var4 = 0; var4 < this.bottomSprites.length; var4++) {
            var3.add(new ItemStack(var1, 1, var4));
        }
    }

    @Override
    public boolean canGrow(World var1, int var2, int var3, int var4, boolean var5) {
        int var6 = this.getVariant(var1, var2, var3, var4);
        return var6 != 2 && var6 != 3;
    }

    @Override
    public boolean canBeFertilized(World var1, Random var2, int var3, int var4, int var5) {
        return true;
    }

    @Override
    public void grow(World var1, Random var2, int var3, int var4, int var5) {
        int var6 = this.getVariant(var1, var3, var4, var5);
        this.dropItem(var1, var3, var4, var5, new ItemStack(this, 1, var6));
    }
}

