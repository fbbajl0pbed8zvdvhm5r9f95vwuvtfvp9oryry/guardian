package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.world.color.FoliageColors;
import net.minecraft.client.world.color.GrassColors;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stat.Stats;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class TallPlantBlock extends PlantBlock {
    protected TallPlantBlock(int var1, int var2) {
        super(var1, var2, Material.REPLACEABLE_PLANT);
        float var3 = 0.4F;
        this.setShape(0.5F - var3, 0.0F, 0.5F - var3, 0.5F + var3, 0.8F, 0.5F + var3);
    }

    @Override
    public int getSprite(int var1, int var2) {
        if (var2 == 1) {
            return this.sprite;
        } else if (var2 == 2) {
            return this.sprite + 16 + 1;
        } else {
            return var2 == 0 ? this.sprite + 16 : this.sprite;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor() {
        double var1 = 0.5;
        double var3 = 1.0;
        return GrassColors.getColor(var1, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(int var1) {
        return var1 == 0 ? 16777215 : FoliageColors.getDefaultColor();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(WorldView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockMetadata(var2, var3, var4);
        return var5 == 0 ? 16777215 : var1.getBiome(var2, var4).getGrassColor();
    }

    @Override
    public int getDropItem(int var1, Random var2, int var3) {
        return var2.nextInt(8) == 0 ? Item.WHEAT_SEEDS.id : -1;
    }

    @Override
    public int getDropCount(int var1, Random var2) {
        return 1 + var2.nextInt(var1 * 2 + 1);
    }

    @Override
    public void afterMinedByPlayer(World var1, PlayerEntity var2, int var3, int var4, int var5, int var6) {
        if (!var1.isMultiplayer && var2.getItemInHand() != null && var2.getItemInHand().id == Item.SHEARS.id) {
            var2.incrementStat(Stats.BLOCKS_MINED[this.id], 1);
            this.dropItem(var1, var3, var4, var5, new ItemStack(Block.TALLGRASS, 1, var6));
        } else {
            super.afterMinedByPlayer(var1, var2, var3, var4, var5, var6);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getPickItemMetadata(World var1, int var2, int var3, int var4) {
        return var1.getBlockMetadata(var2, var3, var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(int var1, CreativeModeTab var2, List var3) {
        for (int var4 = 1; var4 < 3; var4++) {
            var3.add(new ItemStack(var1, 1, var4));
        }
    }
}

