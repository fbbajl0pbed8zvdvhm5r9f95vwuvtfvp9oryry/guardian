package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.projectile.PotionEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

@Environment(EnvType.CLIENT)
public class PotionRenderer extends ItemSpriteRenderer<PotionEntity> {
    public PotionRenderer(EntityRenderDispatcher entityRenderDispatcher, ItemRenderer itemRenderer) {
        super(entityRenderDispatcher, Items.POTION, itemRenderer);
    }

    public ItemStack asItem(PotionEntity potionEntity) {
        return new ItemStack(this.item, 1, potionEntity.getStatusEffect());
    }
}

