package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.living.mob.monster.ZombieEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class HuskRenderer extends ZombieRenderer {
    private static final Identifier HUSK_LOCATION = new Identifier("textures/entity/zombie/husk.png");

    public HuskRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
    }

    protected void applyScale(ZombieEntity zombieEntity, float f) {
        float g = 1.0625F;
        GlStateManager.m_77345436(1.0625F, 1.0625F, 1.0625F);
        super.applyScale(zombieEntity, f);
    }

    @Override
    protected Identifier getTextureLocation(ZombieEntity zombieEntity) {
        return HUSK_LOCATION;
    }
}

