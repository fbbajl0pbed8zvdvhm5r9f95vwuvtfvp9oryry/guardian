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

public class StoneBrickBlock extends Block {
    public static final String[] field_7491 = new String[]{"default", "mossy", "cracked", "chiseled"};
    public static final String[] field_5600 = new String[]{null, "mossy", "cracked", "carved"};
    @Environment(EnvType.CLIENT)
    private Texture[] field_5601;

    public StoneBrickBlock() {
        super(Material.STONE);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        if (var2 < 0 || var2 >= field_5600.length) {
            var2 = 0;
        }

        return this.field_5601[var2];
    }

    @Override
    public int method_431(int var1) {
        return var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        for (int var4 = 0; var4 < 4; var4++) {
            var3.add(new ItemStack(var1, 1, var4));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.field_5601 = new Texture[field_5600.length];

        for (int var2 = 0; var2 < this.field_5601.length; var2++) {
            String var3 = this.getTextureName();
            if (field_5600[var2] != null) {
                var3 = var3 + "_" + field_5600[var2];
            }

            this.field_5601[var2] = var1.registerTexture(var3);
        }
    }
}

