package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.EvokerModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.mob.monster.MonsterEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class EvokerRenderer extends MobRenderer<MonsterEntity> {
    private static final Identifier EVOKER_LOCATION = new Identifier("textures/entity/illager/evoker.png");

    public EvokerRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new EvokerModel(0.0F), 0.5F);
    }

    protected Identifier getTextureLocation(MonsterEntity monsterEntity) {
        return EVOKER_LOCATION;
    }

    protected void applyScale(MonsterEntity monsterEntity, float f) {
        float g = 0.9375F;
        GlStateManager.scalef(0.9375F, 0.9375F, 0.9375F);
    }
}

