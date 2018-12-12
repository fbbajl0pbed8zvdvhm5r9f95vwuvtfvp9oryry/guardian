package net.minecraft.client.render.entity.layer;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.entity.TropicalFishModelA;
import net.minecraft.client.render.model.entity.TropicalFishModelB;
import net.minecraft.entity.living.mob.water.TropicalFishEntity;

@Environment(EnvType.CLIENT)
public class TropicalFishPatternLayer extends EntityRenderLayer<TropicalFishEntity, Model<TropicalFishEntity>> {
    private final TropicalFishModelA<TropicalFishEntity> f_95424440 = new TropicalFishModelA<>(0.008F);
    private final TropicalFishModelB<TropicalFishEntity> modelB = new TropicalFishModelB<>(0.008F);

    public TropicalFishPatternLayer(EntityRenderLayerParent<TropicalFishEntity, Model<TropicalFishEntity>> entityRenderLayerParent) {
        super(entityRenderLayerParent);
    }

    public void render(TropicalFishEntity tropicalFishEntity, float f, float g, float h, float i, float j, float k, float l) {
        if (!tropicalFishEntity.isInvisible()) {
            Model<TropicalFishEntity> model = tropicalFishEntity.m_35086981() == 0 ? this.f_95424440 : this.modelB;
            this.bindTexture(tropicalFishEntity.m_37487871());
            float[] fs = tropicalFishEntity.m_73893010();
            GlStateManager.color(fs[0], fs[1], fs[2]);
            this.getModel().m_95427286(model);
            model.prepare(tropicalFishEntity, f, g, h);
            model.render(tropicalFishEntity, f, g, i, j, k, l);
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return true;
    }
}

