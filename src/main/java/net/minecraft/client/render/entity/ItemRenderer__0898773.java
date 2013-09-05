package net.minecraft.client.render.entity;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
class ItemRenderer__0898773 implements Callable {
    ItemRenderer__0898773(ItemRenderer var1, ItemStack var2) {
        this.f_9346380 = var1;
        this.f_0590318 = var2;
    }

    public String call() {
        return String.valueOf(this.f_0590318.hasEnchantmentGlint());
    }
}

