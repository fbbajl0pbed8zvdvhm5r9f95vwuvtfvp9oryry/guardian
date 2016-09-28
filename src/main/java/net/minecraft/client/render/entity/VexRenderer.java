package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.VexModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.mob.monster.illager.VexEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class VexRenderer extends UndeadMobRenderer<VexEntity> {
    private static final Identifier VEX_LOCATION = new Identifier("textures/entity/illager/vex.png");
    private static final Identifier VEX_CHARGING_LOCATION = new Identifier("textures/entity/illager/vex_charging.png");
    private int version = ((VexModel)this.model).getVersion();

    public VexRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new VexModel(), 0.3F);
    }

    protected Identifier getTextureLocation(VexEntity vexEntity) {
        return vexEntity.isCharging() ? VEX_CHARGING_LOCATION : VEX_LOCATION;
    }

    public void render(VexEntity vexEntity, double d, double e, double f, float g, float h) {
        int i = ((VexModel)this.model).getVersion();
        if (i != this.version) {
            this.model = new VexModel();
            this.version = i;
        }

        super.render(vexEntity, d, e, f, g, h);
    }

    protected void applyScale(VexEntity vexEntity, float f) {
        GlStateManager.scalef(0.4F, 0.4F, 0.4F);
    }
}

