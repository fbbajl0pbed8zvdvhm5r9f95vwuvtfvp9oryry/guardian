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
public abstract class C_8380747 extends MobRenderer<MonsterEntity> {
    public C_8380747(EntityRenderDispatcher entityRenderDispatcher, IllagerModel illagerModel, float f) {
        super(entityRenderDispatcher, illagerModel, f);
        this.addLayer(new WornSkullLayer(((IllagerModel)this.model).m_1668060()));
    }

    public C_8380747(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new IllagerModel(0.0F, 0.0F, 64, 64), 0.5F);
        this.addLayer(new WornSkullLayer(((IllagerModel)this.model).m_1668060()));
    }

    protected void applyScale(MonsterEntity monsterEntity, float f) {
        float g = 0.9375F;
        GlStateManager.scalef(0.9375F, 0.9375F, 0.9375F);
    }
}

