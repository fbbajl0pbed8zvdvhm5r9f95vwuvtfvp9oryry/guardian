package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.VexModel;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.living.mob.monster.illager.VexEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class VexRenderer extends UndeadMobRenderer<VexEntity> {
    private static final Identifier VEX_LOCATION = new Identifier("textures/entity/illager/vex.png");
    private static final Identifier VEX_CHARGING_LOCATION = new Identifier("textures/entity/illager/vex_charging.png");

    public VexRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new VexModel(), 0.3F);
    }

    protected Identifier getTextureLocation(VexEntity vexEntity) {
        return vexEntity.isCharging() ? VEX_CHARGING_LOCATION : VEX_LOCATION;
    }

    protected void applyScale(VexEntity vexEntity, float f) {
        GlStateManager.m_77345436(0.4F, 0.4F, 0.4F);
    }
}

