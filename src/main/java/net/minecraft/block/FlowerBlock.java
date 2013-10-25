package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;

public class FlowerBlock extends PlantBlock {
    private static final String[][] field_7454 = new String[][]{
        {"flower_dandelion"},
        {
                "flower_rose",
                "flower_blue_orchid",
                "flower_allium",
                "flower_houstonia",
                "flower_tulip_red",
                "flower_tulip_orange",
                "flower_tulip_white",
                "flower_tulip_pink",
                "flower_oxeye_daisy"
        }
    };
    public static final String[] field_7457 = new String[]{
        "poppy", "blueOrchid", "allium", "houstonia", "tulipRed", "tulipOrange", "tulipWhite", "tulipPink", "oxeyeDaisy"
    };
    public static final String[] field_7458 = new String[]{"dandelion"};
    @Environment(EnvType.CLIENT)
    private Texture[] field_7455;
    private int field_7456;

    protected FlowerBlock(int var1) {
        super(Material.PLANT);
        this.field_7456 = var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        if (var2 >= this.field_7455.length) {
            var2 = 0;
        }

        return this.field_7455[var2];
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.field_7455 = new Texture[field_7454[this.field_7456].length];

        for (int var2 = 0; var2 < this.field_7455.length; var2++) {
            this.field_7455[var2] = var1.registerTexture(field_7454[this.field_7456][var2]);
        }
    }

    @Override
    public int method_431(int var1) {
        return var1;
    }

    public static FlowerBlock method_6486(String var0) {
        for (String var4 : field_7458) {
            if (var4.equals(var0)) {
                return Blocks.YELLOW_FLOWER;
            }
        }

        for (String var8 : field_7457) {
            if (var8.equals(var0)) {
                return Blocks.RED_FLOWER;
            }
        }

        return null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        for (int var4 = 0; var4 < this.field_7455.length; var4++) {
            var3.add(new ItemStack(var1, 1, var4));
        }
    }

    public static int method_6487(String var0) {
        for (int var1 = 0; var1 < field_7458.length; var1++) {
            if (field_7458[var1].equals(var0)) {
                return var1;
            }
        }

        for (int var2 = 0; var2 < field_7457.length; var2++) {
            if (field_7457[var2].equals(var0)) {
                return var2;
            }
        }

        return 0;
    }
}

