package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.World;

public class Leaves2Block extends LeavesBlock {
    public static final String[][] field_7466 = new String[][]{{"leaves_acacia", "leaves_big_oak"}, {"leaves_acacia_opaque", "leaves_big_oak_opaque"}};
    public static final String[] field_7467 = new String[]{"acacia", "big_oak"};

    @Override
    protected void method_6492(World var1, int var2, int var3, int var4, int var5, int var6) {
        if ((var5 & 3) == 1 && var1.random.nextInt(var6) == 0) {
            this.method_422(var1, var2, var3, var4, new ItemStack(Items.APPLE, 1, 0));
        }
    }

    @Override
    public int method_431(int var1) {
        return super.method_431(var1) + 4;
    }

    @Override
    public int method_463(World var1, int var2, int var3, int var4) {
        return var1.getBlockData(var2, var3, var4) & 3;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        return (var2 & 3) == 1 ? this.field_7460[this.fancyIndex][1] : this.field_7460[this.fancyIndex][0];
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        for (int var2 = 0; var2 < field_7466.length; var2++) {
            this.field_7460[var2] = new Texture[field_7466[var2].length];

            for (int var3 = 0; var3 < field_7466[var2].length; var3++) {
                this.field_7460[var2][var3] = var1.registerTexture(field_7466[var2][var3]);
            }
        }
    }

    @Override
    public String[] method_6493() {
        return field_7467;
    }
}

