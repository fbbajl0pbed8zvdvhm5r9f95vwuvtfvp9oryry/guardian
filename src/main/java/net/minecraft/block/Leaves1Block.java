package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.client.color.world.FoliageColors;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class Leaves1Block extends LeavesBlock {
    public static final String[][] field_7469 = new String[][]{
        {"leaves_oak", "leaves_spruce", "leaves_birch", "leaves_jungle"},
        {"leaves_oak_opaque", "leaves_spruce_opaque", "leaves_birch_opaque", "leaves_jungle_opaque"}
    };
    public static final String[] field_7470 = new String[]{"oak", "spruce", "birch", "jungle"};

    @Environment(EnvType.CLIENT)
    @Override
    public int method_459(int var1) {
        if ((var1 & 3) == 1) {
            return FoliageColors.getSpruceColor();
        } else {
            return (var1 & 3) == 2 ? FoliageColors.getBirchColor() : super.method_459(var1);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getTint(BlockView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4);
        if ((var5 & 3) == 1) {
            return FoliageColors.getSpruceColor();
        } else {
            return (var5 & 3) == 2 ? FoliageColors.getBirchColor() : super.getTint(var1, var2, var3, var4);
        }
    }

    @Override
    protected void method_6492(World var1, int var2, int var3, int var4, int var5, int var6) {
        if ((var5 & 3) == 0 && var1.random.nextInt(var6) == 0) {
            this.method_422(var1, var2, var3, var4, new ItemStack(Items.APPLE, 1, 0));
        }
    }

    @Override
    protected int method_6491(int var1) {
        int var2 = super.method_6491(var1);
        if ((var1 & 3) == 3) {
            var2 = 40;
        }

        return var2;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        if ((var2 & 3) == 1) {
            return this.field_7460[this.fancyIndex][1];
        } else if ((var2 & 3) == 3) {
            return this.field_7460[this.fancyIndex][3];
        } else {
            return (var2 & 3) == 2 ? this.field_7460[this.fancyIndex][2] : this.field_7460[this.fancyIndex][0];
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
        var3.add(new ItemStack(var1, 1, 2));
        var3.add(new ItemStack(var1, 1, 3));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        for (int var2 = 0; var2 < field_7469.length; var2++) {
            this.field_7460[var2] = new Texture[field_7469[var2].length];

            for (int var3 = 0; var3 < field_7469[var2].length; var3++) {
                this.field_7460[var2][var3] = var1.registerTexture(field_7469[var2][var3]);
            }
        }
    }

    @Override
    public String[] method_6493() {
        return field_7470;
    }
}

