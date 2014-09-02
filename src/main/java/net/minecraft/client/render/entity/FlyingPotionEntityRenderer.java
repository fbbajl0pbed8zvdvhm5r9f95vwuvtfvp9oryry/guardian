package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.entity.thrown.PotionEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

@Environment(EnvType.CLIENT)
public class FlyingPotionEntityRenderer extends FlyingItemEntityRenderer {
    public FlyingPotionEntityRenderer(EntityRenderDispatcher var1, ItemRenderer var2) {
        super(var1, Items.POTION, var2);
    }

    public ItemStack createStack(PotionEntity var1) {
        return new ItemStack(this.item, 1, var1.method_3237());
    }
}

