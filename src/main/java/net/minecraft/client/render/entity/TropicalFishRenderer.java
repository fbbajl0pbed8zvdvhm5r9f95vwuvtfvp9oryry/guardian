package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.TropicalFishPatternLayer;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.entity.TropicalFishModelA;
import net.minecraft.client.render.model.entity.TropicalFishModelB;
import net.minecraft.entity.living.mob.water.TropicalFishEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class TropicalFishRenderer extends MobRenderer<TropicalFishEntity, Model<TropicalFishEntity>> {
    private final TropicalFishModelA<TropicalFishEntity> modelA = new TropicalFishModelA<>();
    private final TropicalFishModelB<TropicalFishEntity> modelB = new TropicalFishModelB<>();

    public TropicalFishRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new TropicalFishModelA<>(), 0.15F);
        this.addLayer(new TropicalFishPatternLayer(this));
    }

    @Nullable
    protected Identifier getTextureLocation(TropicalFishEntity tropicalFishEntity) {
        return tropicalFishEntity.m_3933280();
    }

    public void render(TropicalFishEntity tropicalFishEntity, double d, double e, double f, float g, float h) {
        this.model = tropicalFishEntity.m_4999705() == 0 ? this.modelA : this.modelB;
        float[] fs = tropicalFishEntity.m_5858654();
        GlStateManager.color3f(fs[0], fs[1], fs[2]);
        super.render(tropicalFishEntity, d, e, f, g, h);
    }

    protected void applyRotation(TropicalFishEntity tropicalFishEntity, float f, float g, float h) {
        super.applyRotation(tropicalFishEntity, f, g, h);
        float i = 4.3F * MathHelper.sin(0.6F * f);
        GlStateManager.rotatef(i, 0.0F, 1.0F, 0.0F);
        if (!tropicalFishEntity.isInWater()) {
            GlStateManager.translatef(0.2F, 0.1F, 0.0F);
            GlStateManager.rotatef(90.0F, 0.0F, 0.0F, 1.0F);
        }
    }
}

