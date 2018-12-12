package net.minecraft.client.render.entity.layer;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.entity.SlimeModel;
import net.minecraft.entity.Entity;

@Environment(EnvType.CLIENT)
public class SlimeOuterLayer<T extends Entity> extends EntityRenderLayer<T, SlimeModel<T>> {
    private final Model<T> model = new SlimeModel<>(0);

    public SlimeOuterLayer(EntityRenderLayerParent<T, SlimeModel<T>> entityRenderLayerParent) {
        super(entityRenderLayerParent);
    }

    @Override
    public void render(T entity, float f, float g, float h, float i, float j, float k, float l) {
        if (!entity.isInvisible()) {
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.enableNormalize();
            GlStateManager.enableBlend();
            GlStateManager.blendFactor(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            this.getModel().m_95427286(this.model);
            this.model.render(entity, f, g, i, j, k, l);
            GlStateManager.disableBlend();
            GlStateManager.disableNormalize();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return true;
    }
}

