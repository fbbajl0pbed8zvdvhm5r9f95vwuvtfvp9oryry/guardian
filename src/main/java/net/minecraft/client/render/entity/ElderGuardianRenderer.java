package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.mob.monster.ElderGuardianEntity;
import net.minecraft.entity.living.mob.monster.GuardianEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class ElderGuardianRenderer extends GuardianRenderer {
    private static final Identifier ELDER_GUARDIAN_LOCATION = new Identifier("textures/entity/guardian_elder.png");

    public ElderGuardianRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, 1.2F);
    }

    protected void applyScale(GuardianEntity guardianEntity, float f) {
        GlStateManager.scale(ElderGuardianEntity.f_71597251, ElderGuardianEntity.f_71597251, ElderGuardianEntity.f_71597251);
    }

    @Override
    protected Identifier getTextureLocation(GuardianEntity guardianEntity) {
        return ELDER_GUARDIAN_LOCATION;
    }
}

