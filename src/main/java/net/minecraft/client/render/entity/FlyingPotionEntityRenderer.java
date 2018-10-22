package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.entity.thrown.PotionEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

@Environment(EnvType.CLIENT)
public class FlyingPotionEntityRenderer extends FlyingItemEntityRenderer<PotionEntity> {
    public FlyingPotionEntityRenderer(EntityRenderDispatcher entityRenderDispatcher, HeldItemRenderer heldItemRenderer) {
        super(entityRenderDispatcher, Items.POTION, heldItemRenderer);
    }

    public ItemStack createStack(PotionEntity potionEntity) {
        return potionEntity.getItem();
    }
}

