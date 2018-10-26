package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.TropicalFishRenderer;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.entity.TropicalFishModelA;
import net.minecraft.client.render.model.entity.TropicalFishModelB;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.living.mob.water.TropicalFishEntity;

@Environment(EnvType.CLIENT)
public class TropicalFishPatternLayer implements EntityRenderLayer<TropicalFishEntity> {
    private final TropicalFishRenderer renderer;
    private final TropicalFishModelA modelA;
    private final TropicalFishModelB modelB;

    public TropicalFishPatternLayer(TropicalFishRenderer tropicalFishRenderer) {
        this.renderer = tropicalFishRenderer;
        this.modelA = new TropicalFishModelA(0.008F);
        this.modelB = new TropicalFishModelB(0.008F);
    }

    public void render(TropicalFishEntity tropicalFishEntity, float f, float g, float h, float i, float j, float k, float l) {
        if (!tropicalFishEntity.isInvisible()) {
            Model model = tropicalFishEntity.m_35086981() == 0 ? this.modelA : this.modelB;
            this.renderer.bindTexture(tropicalFishEntity.m_37487871());
            float[] fs = tropicalFishEntity.m_73893010();
            GlStateManager.m_38257475(fs[0], fs[1], fs[2]);
            model.copyPropertiesFrom(this.renderer.getModel());
            model.prepare(tropicalFishEntity, f, g, h);
            model.render(tropicalFishEntity, f, g, i, j, k, l);
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return true;
    }
}

