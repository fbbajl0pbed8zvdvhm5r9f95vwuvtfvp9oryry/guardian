package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.item.itemgroup.ItemGroup;

public class CoalItem extends Item {
    @Environment(EnvType.CLIENT)
    private Texture field_6938;

    public CoalItem(int var1) {
        super(var1);
        this.setUnbreakable(true);
        this.setMaxDamage(0);
        this.setItemGroup(ItemGroup.MATERIALS);
    }

    @Override
    public String getTranslationKey(ItemStack var1) {
        return var1.getData() == 1 ? "item.charcoal" : "item.coal";
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void method_3345(int var1, ItemGroup var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1) {
        return var1 == 1 ? this.field_6938 : super.getTexture(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        super.registerTextures(var1);
        this.field_6938 = var1.registerTexture("charcoal");
    }
}

