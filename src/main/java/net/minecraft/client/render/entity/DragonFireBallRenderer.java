package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.projectile.DragonFireballEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class DragonFireBallRenderer extends EntityRenderer<DragonFireballEntity> {
    private static final Identifier FIREBALL_LOCATION = new Identifier("textures/entity/enderdragon/dragon_fireball.png");

    public DragonFireBallRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
    }

    public void render(DragonFireballEntity dragonFireballEntity, double d, double e, double f, float g, float h) {
        GlStateManager.m_55305366();
        this.bindTexture(dragonFireballEntity);
        GlStateManager.m_36201038((float)d, (float)e, (float)f);
        GlStateManager.enableRescaleNormal();
        GlStateManager.m_77345436(2.0F, 2.0F, 2.0F);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();
        float i = 1.0F;
        float j = 0.5F;
        float k = 0.25F;
        GlStateManager.m_51248307(180.0F - this.dispatcher.cameraYaw, 0.0F, 1.0F, 0.0F);
        GlStateManager.m_51248307((this.dispatcher.options.perspective == 2 ? -1 : 1) * -this.dispatcher.cameraPitch, 1.0F, 0.0F, 0.0F);
        if (this.solidRender) {
            GlStateManager.enableColorMaterial();
            GlStateManager.setupSolidRenderingTextureCombine(this.getTeamColor(dragonFireballEntity));
        }

        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_NORMAL);
        bufferBuilder.vertex(-0.5, -0.25, 0.0).texture(0.0, 1.0).normal(0.0F, 1.0F, 0.0F).nextVertex();
        bufferBuilder.vertex(0.5, -0.25, 0.0).texture(1.0, 1.0).normal(0.0F, 1.0F, 0.0F).nextVertex();
        bufferBuilder.vertex(0.5, 0.75, 0.0).texture(1.0, 0.0).normal(0.0F, 1.0F, 0.0F).nextVertex();
        bufferBuilder.vertex(-0.5, 0.75, 0.0).texture(0.0, 0.0).normal(0.0F, 1.0F, 0.0F).nextVertex();
        tesselator.end();
        if (this.solidRender) {
            GlStateManager.tearDownSolidRenderingTextureCombine();
            GlStateManager.disableColorMaterial();
        }

        GlStateManager.disableRescaleNormal();
        GlStateManager.m_23590488();
        super.render(dragonFireballEntity, d, e, f, g, h);
    }

    protected Identifier getTextureLocation(DragonFireballEntity dragonFireballEntity) {
        return FIREBALL_LOCATION;
    }
}

