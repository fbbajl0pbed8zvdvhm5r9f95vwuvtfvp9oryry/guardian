package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.Items;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class ProjectileRenderer extends EntityRenderer<ProjectileEntity> {
    private final float speed;

    public ProjectileRenderer(EntityRenderDispatcher entityRenderDispatcher, float f) {
        super(entityRenderDispatcher);
        this.speed = f;
    }

    public void render(ProjectileEntity projectileEntity, double d, double e, double f, float g, float h) {
        GlStateManager.m_55305366();
        this.bindTexture(projectileEntity);
        GlStateManager.m_36201038((float)d, (float)e, (float)f);
        GlStateManager.enableRescaleNormal();
        GlStateManager.m_77345436(this.speed, this.speed, this.speed);
        TextureAtlasSprite textureAtlasSprite = Minecraft.getInstance().getItemRenderer().getModelShaper().getParticleIcon(Items.FIRE_CHARGE);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();
        float i = textureAtlasSprite.getUMin();
        float j = textureAtlasSprite.getUMax();
        float k = textureAtlasSprite.getVMin();
        float l = textureAtlasSprite.getVMax();
        float m = 1.0F;
        float n = 0.5F;
        float o = 0.25F;
        GlStateManager.m_51248307(180.0F - this.dispatcher.cameraYaw, 0.0F, 1.0F, 0.0F);
        GlStateManager.m_51248307((this.dispatcher.options.perspective == 2 ? -1 : 1) * -this.dispatcher.cameraPitch, 1.0F, 0.0F, 0.0F);
        if (this.solidRender) {
            GlStateManager.enableColorMaterial();
            GlStateManager.setupSolidRenderingTextureCombine(this.getTeamColor(projectileEntity));
        }

        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_NORMAL);
        bufferBuilder.vertex(-0.5, -0.25, 0.0).texture(i, l).normal(0.0F, 1.0F, 0.0F).nextVertex();
        bufferBuilder.vertex(0.5, -0.25, 0.0).texture(j, l).normal(0.0F, 1.0F, 0.0F).nextVertex();
        bufferBuilder.vertex(0.5, 0.75, 0.0).texture(j, k).normal(0.0F, 1.0F, 0.0F).nextVertex();
        bufferBuilder.vertex(-0.5, 0.75, 0.0).texture(i, k).normal(0.0F, 1.0F, 0.0F).nextVertex();
        tesselator.end();
        if (this.solidRender) {
            GlStateManager.tearDownSolidRenderingTextureCombine();
            GlStateManager.disableColorMaterial();
        }

        GlStateManager.disableRescaleNormal();
        GlStateManager.m_23590488();
        super.render(projectileEntity, d, e, f, g, h);
    }

    protected Identifier getTextureLocation(ProjectileEntity projectileEntity) {
        return TextureAtlas.BLOCKS_LOCATION;
    }
}

