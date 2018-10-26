package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.DrownedRenderer;
import net.minecraft.client.render.model.entity.DrownedModel;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.living.mob.monster.DrownedEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class DrownedOuterLayer implements EntityRenderLayer<DrownedEntity> {
    private static final Identifier TEXTURE_LOCATION = new Identifier("textures/entity/zombie/drowned_outer_layer.png");
    private final DrownedRenderer renderer;
    private final DrownedModel model = new DrownedModel(0.25F, 0.0F, 64, 64);

    public DrownedOuterLayer(DrownedRenderer drownedRenderer) {
        this.renderer = drownedRenderer;
    }

    public void render(DrownedEntity drownedEntity, float f, float g, float h, float i, float j, float k, float l) {
        if (!drownedEntity.isInvisible()) {
            this.model.copyPropertiesFrom(this.renderer.getModel());
            this.model.prepare(drownedEntity, f, g, h);
            GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
            this.renderer.bindTexture(TEXTURE_LOCATION);
            this.model.render(drownedEntity, f, g, i, j, k, l);
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return true;
    }
}

