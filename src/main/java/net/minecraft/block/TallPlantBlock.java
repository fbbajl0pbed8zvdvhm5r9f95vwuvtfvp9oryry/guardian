package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.client.world.color.GrassColors;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.stat.Stats;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class TallPlantBlock extends PlantBlock implements Fertilizable {
    private static final String[] SPRITE_NAMES = new String[]{"deadbush", "tallgrass", "fern"};
    @Environment(EnvType.CLIENT)
    private Sprite[] sprites;

    protected TallPlantBlock() {
        super(Material.REPLACEABLE_PLANT);
        float var1 = 0.4F;
        this.setShape(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, 0.8F, 0.5F + var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        if (var2 >= this.sprites.length) {
            var2 = 0;
        }

        return this.sprites[var2];
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor() {
        double var1 = 0.5;
        double var3 = 1.0;
        return GrassColors.getColor(var1, var3);
    }

    @Override
    public boolean canSurvive(World var1, int var2, int var3, int var4) {
        return this.canBePlacedOn(var1.getBlock(var2, var3 - 1, var4));
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return var2.nextInt(8) == 0 ? Items.WHEAT_SEEDS : null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(int var1) {
        return var1 == 0 ? 16777215 : GrassColors.getColor(0.5, 1.0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(WorldView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockMetadata(var2, var3, var4);
        return var5 == 0 ? 16777215 : var1.getBiome(var2, var4).getGrassColor(var2, var3, var4);
    }

    @Override
    public int getDropCount(int var1, Random var2) {
        return 1 + var2.nextInt(var1 * 2 + 1);
    }

    @Override
    public void afterMinedByPlayer(World var1, PlayerEntity var2, int var3, int var4, int var5, int var6) {
        if (!var1.isMultiplayer && var2.getItemInHand() != null && var2.getItemInHand().getItem() == Items.SHEARS) {
            var2.incrementStat(Stats.BLOCKS_MINED[Block.getId(this)], 1);
            this.dropItem(var1, var3, var4, var5, new ItemStack(Blocks.TALLGRASS, 1, var6));
        } else {
            super.afterMinedByPlayer(var1, var2, var3, var4, var5, var6);
        }
    }

    @Override
    public int getPickItemMetadata(World var1, int var2, int var3, int var4) {
        return var1.getBlockMetadata(var2, var3, var4);
    }

    @Override
    public boolean canGrow(World var1, int var2, int var3, int var4, boolean var5) {
        int var6 = var1.getBlockMetadata(var2, var3, var4);
        return var6 != 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        for (int var4 = 1; var4 < 3; var4++) {
            var3.add(new ItemStack(var1, 1, var4));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprites = new Sprite[SPRITE_NAMES.length];

        for (int var2 = 0; var2 < this.sprites.length; var2++) {
            this.sprites[var2] = var1.registerSprite(SPRITE_NAMES[var2]);
        }
    }

    @Override
    public boolean canBeFertilized(World var1, Random var2, int var3, int var4, int var5) {
        return true;
    }

    @Override
    public void grow(World var1, Random var2, int var3, int var4, int var5) {
        int var6 = var1.getBlockMetadata(var3, var4, var5);
        byte var7 = 2;
        if (var6 == 2) {
            var7 = 3;
        }

        if (Blocks.DOUBLE_PLANT.canBePlaced(var1, var3, var4, var5)) {
            Blocks.DOUBLE_PLANT.place(var1, var3, var4, var5, var7, 2);
        }
    }
}

