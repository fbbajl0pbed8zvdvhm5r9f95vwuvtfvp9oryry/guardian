package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.MobRenderer;
import net.minecraft.client.render.entity.layer.WornSkullLayer;
import net.minecraft.client.render.model.entity.IllagerModel;
import net.minecraft.entity.living.mob.monster.illager.IllagerEntity;

@Environment(EnvType.CLIENT)
public abstract class C_8380747<T extends IllagerEntity> extends MobRenderer<T, IllagerModel<T>> {
    protected C_8380747(EntityRenderDispatcher entityRenderDispatcher, IllagerModel<T> illagerModel, float f) {
        super(entityRenderDispatcher, illagerModel, f);
        this.addLayer(new WornSkullLayer<>(this));
    }

    public C_8380747(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new IllagerModel<>(0.0F, 0.0F, 64, 64), 0.5F);
        this.addLayer(new WornSkullLayer<>(this));
    }

    protected void applyScale(T illagerEntity, float f) {
        float g = 0.9375F;
        GlStateManager.scalef(0.9375F, 0.9375F, 0.9375F);
    }
}

