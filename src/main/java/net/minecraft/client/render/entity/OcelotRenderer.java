package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.OcelotModel;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.living.mob.passive.animal.tameable.OcelotEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class OcelotRenderer extends MobRenderer<OcelotEntity> {
    private static final Identifier BLACK_CAT_LOCATION = new Identifier("textures/entity/cat/black.png");
    private static final Identifier OCELOT_LOCATION = new Identifier("textures/entity/cat/ocelot.png");
    private static final Identifier RED_CAT_LOCATION = new Identifier("textures/entity/cat/red.png");
    private static final Identifier SIAMESE_CAT_LOCATION = new Identifier("textures/entity/cat/siamese.png");

    public OcelotRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new OcelotModel(), 0.4F);
    }

    protected Identifier getTextureLocation(OcelotEntity ocelotEntity) {
        switch (ocelotEntity.getVariant()) {
            case 0:
            default:
                return OCELOT_LOCATION;
            case 1:
                return BLACK_CAT_LOCATION;
            case 2:
                return RED_CAT_LOCATION;
            case 3:
                return SIAMESE_CAT_LOCATION;
        }
    }

    protected void applyScale(OcelotEntity ocelotEntity, float f) {
        super.applyScale(ocelotEntity, f);
        if (ocelotEntity.isTamed()) {
            GlStateManager.m_77345436(0.8F, 0.8F, 0.8F);
        }
    }
}

