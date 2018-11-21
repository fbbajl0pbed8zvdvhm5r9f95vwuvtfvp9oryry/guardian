package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.MobRenderer;
import net.minecraft.client.render.entity.layer.WornSkullLayer;
import net.minecraft.client.render.model.entity.IllagerModel;
import net.minecraft.entity.living.mob.monster.MonsterEntity;

@Environment(EnvType.CLIENT)
public abstract class C_39814277 extends MobRenderer<MonsterEntity> {
    public C_39814277(EntityRenderDispatcher entityRenderDispatcher, IllagerModel illagerModel, float f) {
        super(entityRenderDispatcher, illagerModel, f);
        this.addLayer(new WornSkullLayer(((IllagerModel)this.model).m_16895656()));
    }

    public C_39814277(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new IllagerModel(0.0F, 0.0F, 64, 64), 0.5F);
        this.addLayer(new WornSkullLayer(((IllagerModel)this.model).m_16895656()));
    }

    protected void m_13071733(MonsterEntity monsterEntity, float f) {
        float g = 0.9375F;
        GlStateManager.scale(0.9375F, 0.9375F, 0.9375F);
    }
}

