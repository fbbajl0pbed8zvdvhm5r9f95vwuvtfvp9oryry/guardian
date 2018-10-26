package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.LlamaSpitModel;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.projectile.LlamaSpitEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class LlamaSpitRenderer extends EntityRenderer<LlamaSpitEntity> {
    private static final Identifier LLAMA_SPIT_LOCATION = new Identifier("textures/entity/llama/spit.png");
    private final LlamaSpitModel model = new LlamaSpitModel();

    public LlamaSpitRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
    }

    public void render(LlamaSpitEntity llamaSpitEntity, double d, double e, double f, float g, float h) {
        GlStateManager.m_55305366();
        GlStateManager.m_36201038((float)d, (float)e + 0.15F, (float)f);
        GlStateManager.m_51248307(llamaSpitEntity.lastYaw + (llamaSpitEntity.yaw - llamaSpitEntity.lastYaw) * h - 90.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.m_51248307(llamaSpitEntity.lastPitch + (llamaSpitEntity.pitch - llamaSpitEntity.lastPitch) * h, 0.0F, 0.0F, 1.0F);
        this.bindTexture(llamaSpitEntity);
        if (this.solidRender) {
            GlStateManager.enableColorMaterial();
            GlStateManager.setupSolidRenderingTextureCombine(this.getTeamColor(llamaSpitEntity));
        }

        this.model.render(llamaSpitEntity, h, 0.0F, -0.1F, 0.0F, 0.0F, 0.0625F);
        if (this.solidRender) {
            GlStateManager.tearDownSolidRenderingTextureCombine();
            GlStateManager.disableColorMaterial();
        }

        GlStateManager.m_23590488();
        super.render(llamaSpitEntity, d, e, f, g, h);
    }

    protected Identifier getTextureLocation(LlamaSpitEntity llamaSpitEntity) {
        return LLAMA_SPIT_LOCATION;
    }
}

