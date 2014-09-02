package net.minecraft.client.render.entity.feature;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.PigEntityRenderer;
import net.minecraft.client.render.entity.model.PigEntityModel;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class PigSaddleFeatureRenderer implements FeatureRenderer {
    private static final Identifier TEXTURE = new Identifier("textures/entity/pig/pig_saddle.png");
    private final PigEntityRenderer pigRenderer;
    private final PigEntityModel model = new PigEntityModel(0.5F);

    public PigSaddleFeatureRenderer(PigEntityRenderer var1) {
        this.pigRenderer = var1;
    }

    public void render(PigEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        if (var1.isSaddled()) {
            this.pigRenderer.bindTexture(TEXTURE);
            this.model.copy(this.pigRenderer.getModel());
            this.model.render(var1, var2, var3, var5, var6, var7, var8);
        }
    }

    @Override
    public boolean combineTextures() {
        return false;
    }
}

