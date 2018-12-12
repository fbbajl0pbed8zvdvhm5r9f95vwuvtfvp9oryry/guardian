package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.EntityRenderLayerParent;
import net.minecraft.client.render.entity.layer.ItemInHandLayer;
import net.minecraft.client.render.model.entity.IllagerModel;
import net.minecraft.entity.living.mob.monster.illager.VindicatorEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_39814277;

@Environment(EnvType.CLIENT)
public class VindicatorRenderer extends C_39814277<VindicatorEntity> {
    private static final Identifier VINDICATOR_LOCATION = new Identifier("textures/entity/illager/vindicator.png");

    public VindicatorRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new IllagerModel<>(0.0F, 0.0F, 64, 64), 0.5F);
        this.addLayer(new ItemInHandLayer<VindicatorEntity, IllagerModel<VindicatorEntity>>(this) {
            public void render(VindicatorEntity vindicatorEntity, float f, float g, float h, float i, float j, float k, float l) {
                if (vindicatorEntity.isAggressive()) {
                    super.render(vindicatorEntity, f, g, h, i, j, k, l);
                }
            }
        });
    }

    protected Identifier getTextureLocation(VindicatorEntity vindicatorEntity) {
        return VINDICATOR_LOCATION;
    }
}

