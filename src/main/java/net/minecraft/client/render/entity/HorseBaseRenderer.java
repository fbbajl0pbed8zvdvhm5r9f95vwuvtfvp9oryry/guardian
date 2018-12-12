package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.HorseModel;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;

@Environment(EnvType.CLIENT)
public abstract class HorseBaseRenderer<T extends HorseBaseEntity, M extends HorseModel<T>> extends MobRenderer<T, M> {
    private final float scale;

    public HorseBaseRenderer(EntityRenderDispatcher entityRenderDispatcher, M horseModel, float f) {
        super(entityRenderDispatcher, horseModel, 0.75F);
        this.scale = f;
    }

    protected void applyScale(T horseBaseEntity, float f) {
        GlStateManager.scalef(this.scale, this.scale, this.scale);
        super.applyScale(horseBaseEntity, f);
    }
}

