package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.LlamaSpitModel;
import net.minecraft.entity.projectile.LlamaSpitEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class LlamaSpitRenderer extends EntityRenderer<LlamaSpitEntity> {
    private static final Identifier LLAMA_SPIT_LOCATION = new Identifier("textures/entity/llama/spit.png");
    private final LlamaSpitModel<LlamaSpitEntity> model = new LlamaSpitModel<>();

    public LlamaSpitRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
    }

    public void render(LlamaSpitEntity llamaSpitEntity, double d, double e, double f, float g, float h) {
        GlStateManager.pushMatrix();
        GlStateManager.translatef((float)d, (float)e + 0.15F, (float)f);
        GlStateManager.rotatef(MathHelper.m_0266501(h, llamaSpitEntity.lastYaw, llamaSpitEntity.yaw) - 90.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef(MathHelper.m_0266501(h, llamaSpitEntity.lastPitch, llamaSpitEntity.pitch), 0.0F, 0.0F, 1.0F);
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

        GlStateManager.popMatrix();
        super.render(llamaSpitEntity, d, e, f, g, h);
    }

    protected Identifier getTextureLocation(LlamaSpitEntity llamaSpitEntity) {
        return LLAMA_SPIT_LOCATION;
    }
}

