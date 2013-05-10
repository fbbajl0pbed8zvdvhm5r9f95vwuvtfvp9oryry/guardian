package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;

public class CoalItem extends Item {
    @Environment(EnvType.CLIENT)
    private Sprite sprite;

    public CoalItem(int var1) {
        super(var1);
        this.setHasCustomData(true);
        this.setMaxDamage(0);
        this.setCreativeModeTab(CreativeModeTab.MATERIALS);
    }

    @Override
    public String getTranslationKey(ItemStack var1) {
        return var1.getMetadata() == 1 ? "item.charcoal" : "item.coal";
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(int var1, CreativeModeTab var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1) {
        return var1 == 1 ? this.sprite : super.getSprite(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        super.registerSprites(var1);
        this.sprite = var1.registerSprite("charcoal");
    }
}

