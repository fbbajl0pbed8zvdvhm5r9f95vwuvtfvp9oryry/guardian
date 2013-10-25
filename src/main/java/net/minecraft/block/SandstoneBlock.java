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

public class SandstoneBlock extends Block {
    public static final String[] VARIANTS = new String[]{"default", "chiseled", "smooth"};
    private static final String[] TEXTURE_NAMES = new String[]{"normal", "carved", "smooth"};
    @Environment(EnvType.CLIENT)
    private Texture[] sides;
    @Environment(EnvType.CLIENT)
    private Texture top;
    @Environment(EnvType.CLIENT)
    private Texture bottom;

    public SandstoneBlock() {
        super(Material.STONE);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        if (var1 != 1 && (var1 != 0 || var2 != 1 && var2 != 2)) {
            if (var1 == 0) {
                return this.bottom;
            }

            if (var2 < 0 || var2 >= this.sides.length) {
                var2 = 0;
            }

            return this.sides[var2];
        } else {
            return this.top;
        }
    }

    @Override
    public int method_431(int var1) {
        return var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
        var3.add(new ItemStack(var1, 1, 2));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.sides = new Texture[TEXTURE_NAMES.length];

        for (int var2 = 0; var2 < this.sides.length; var2++) {
            this.sides[var2] = var1.registerTexture(this.getTextureName() + "_" + TEXTURE_NAMES[var2]);
        }

        this.top = var1.registerTexture(this.getTextureName() + "_top");
        this.bottom = var1.registerTexture(this.getTextureName() + "_bottom");
    }
}

