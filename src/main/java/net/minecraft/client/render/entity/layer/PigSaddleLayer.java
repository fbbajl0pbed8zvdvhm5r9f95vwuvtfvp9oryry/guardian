package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.PigModel;
import net.minecraft.entity.living.mob.passive.animal.PigEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class PigSaddleLayer extends EntityRenderLayer<PigEntity, PigModel<PigEntity>> {
    private static final Identifier PIG_SADDLE_LOCATION = new Identifier("textures/entity/pig/pig_saddle.png");
    private final PigModel<PigEntity> model = new PigModel<>(0.5F);

    public PigSaddleLayer(EntityRenderLayerParent<PigEntity, PigModel<PigEntity>> entityRenderLayerParent) {
        super(entityRenderLayerParent);
    }

    public void render(PigEntity pigEntity, float f, float g, float h, float i, float j, float k, float l) {
        if (pigEntity.isSaddled()) {
            this.bindTexture(PIG_SADDLE_LOCATION);
            this.getModel().m_95427286(this.model);
            this.model.render(pigEntity, f, g, i, j, k, l);
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

