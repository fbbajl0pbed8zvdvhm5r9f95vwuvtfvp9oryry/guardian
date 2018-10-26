package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;

@Environment(EnvType.CLIENT)
public abstract class HorseBaseRenderer<T extends HorseBaseEntity> extends MobRenderer<HorseBaseEntity> {
    private final float scale;

    public HorseBaseRenderer(EntityRenderDispatcher entityRenderDispatcher, Model model, float f) {
        super(entityRenderDispatcher, model, 0.75F);
        this.scale = f;
    }

    protected void applyScale(HorseBaseEntity horseBaseEntity, float f) {
        GlStateManager.m_77345436(this.scale, this.scale, this.scale);
        super.applyScale((T)horseBaseEntity, f);
    }
}

