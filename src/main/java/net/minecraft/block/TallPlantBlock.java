package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.client.color.world.GrassColors;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.stat.Stats;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class TallPlantBlock extends PlantBlock implements Growable {
    private static final String[] field_5604 = new String[]{"deadbush", "tallgrass", "fern"};
    @Environment(EnvType.CLIENT)
    private Texture[] field_5605;

    protected TallPlantBlock() {
        super(Material.REPLACEABLE_PLANT);
        float var1 = 0.4F;
        this.setBoundingBox(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, 0.8F, 0.5F + var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        if (var2 >= this.field_5605.length) {
            var2 = 0;
        }

        return this.field_5605[var2];
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor() {
        double var1 = 0.5;
        double var3 = 1.0;
        return GrassColors.getColor(var1, var3);
    }

    @Override
    public boolean canStayPlaced(World var1, int var2, int var3, int var4) {
        return this.canPlantOnTop(var1.getBlock(var2, var3 - 1, var4));
    }

    @Override
    public Item method_398(int var1, Random var2, int var3) {
        return var2.nextInt(8) == 0 ? Items.WHEAT_SEEDS : null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_459(int var1) {
        return var1 == 0 ? 16777215 : GrassColors.getColor(0.5, 1.0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getTint(BlockView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4);
        return var5 == 0 ? 16777215 : var1.getBiome(var2, var4).method_6425(var2, var3, var4);
    }

    @Override
    public int getBonusDrops(int var1, Random var2) {
        return 1 + var2.nextInt(var1 * 2 + 1);
    }

    @Override
    public void method_424(World var1, PlayerEntity var2, int var3, int var4, int var5, int var6) {
        if (!var1.isClient && var2.getMainHandStack() != null && var2.getMainHandStack().getItem() == Items.SHEARS) {
            var2.incrementStat(Stats.BLOCK_STATS[Block.getIdByBlock(this)], 1);
            this.method_422(var1, var3, var4, var5, new ItemStack(Blocks.TALLGRASS, 1, var6));
        } else {
            super.method_424(var1, var2, var3, var4, var5, var6);
        }
    }

    @Override
    public int method_463(World var1, int var2, int var3, int var4) {
        return var1.getBlockData(var2, var3, var4);
    }

    @Override
    public boolean method_6460(World var1, int var2, int var3, int var4, boolean var5) {
        int var6 = var1.getBlockData(var2, var3, var4);
        return var6 != 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        for (int var4 = 1; var4 < 3; var4++) {
            var3.add(new ItemStack(var1, 1, var4));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.field_5605 = new Texture[field_5604.length];

        for (int var2 = 0; var2 < this.field_5605.length; var2++) {
            this.field_5605[var2] = var1.registerTexture(field_5604[var2]);
        }
    }

    @Override
    public boolean method_6461(World var1, Random var2, int var3, int var4, int var5) {
        return true;
    }

    @Override
    public void method_6462(World var1, Random var2, int var3, int var4, int var5) {
        int var6 = var1.getBlockData(var3, var4, var5);
        byte var7 = 2;
        if (var6 == 2) {
            var7 = 3;
        }

        if (Blocks.DOUBLE_PLANT.canPlaceBlockAt(var1, var3, var4, var5)) {
            Blocks.DOUBLE_PLANT.method_6476(var1, var3, var4, var5, var7, 2);
        }
    }
}

