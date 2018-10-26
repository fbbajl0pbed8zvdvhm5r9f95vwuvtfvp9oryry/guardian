package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.SlimeRenderer;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.entity.SlimeModel;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.living.mob.monster.SlimeEntity;

@Environment(EnvType.CLIENT)
public class SlimeOuterLayer implements EntityRenderLayer<SlimeEntity> {
    private final SlimeRenderer parent;
    private final Model model = new SlimeModel(0);

    public SlimeOuterLayer(SlimeRenderer slimeRenderer) {
        this.parent = slimeRenderer;
    }

    public void render(SlimeEntity slimeEntity, float f, float g, float h, float i, float j, float k, float l) {
        if (!slimeEntity.isInvisible()) {
            GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.enableNormalize();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            this.model.copyPropertiesFrom(this.parent.getModel());
            this.model.render(slimeEntity, f, g, i, j, k, l);
            GlStateManager.disableBlend();
            GlStateManager.disableNormalize();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return true;
    }
}

