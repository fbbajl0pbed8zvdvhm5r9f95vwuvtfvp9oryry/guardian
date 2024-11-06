package net.minecraft.client.renderer.item;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

@Environment(EnvType.CLIENT)
public class MissingItemModel implements ItemModel {
    private final BakedModel model;

    public MissingItemModel(BakedModel bakedModel) {
        this.model = bakedModel;
    }

    @Override
    public void update(
        ItemStackRenderState itemStackRenderState,
        ItemStack itemStack,
        ItemModelResolver itemModelResolver,
        ItemDisplayContext itemDisplayContext,
        @Nullable ClientLevel clientLevel,
        @Nullable LivingEntity livingEntity,
        int i
    ) {
        itemStackRenderState.newLayer().setupBlockModel(this.model, Sheets.cutoutBlockSheet());
    }
}

