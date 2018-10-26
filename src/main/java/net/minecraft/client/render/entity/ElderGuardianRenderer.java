package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.living.mob.monster.GuardianEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class ElderGuardianRenderer extends GuardianRenderer {
    private static final Identifier ELDER_GUARDIAN_LOCATION = new Identifier("textures/entity/guardian_elder.png");

    public ElderGuardianRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
    }

    protected void applyScale(GuardianEntity guardianEntity, float f) {
        GlStateManager.m_77345436(2.35F, 2.35F, 2.35F);
    }

    @Override
    protected Identifier getTextureLocation(GuardianEntity guardianEntity) {
        return ELDER_GUARDIAN_LOCATION;
    }
}

