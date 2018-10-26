package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.entity.MinecartModel;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class MinecartRenderer<T extends MinecartEntity> extends EntityRenderer<T> {
    private static final Identifier MINECART_LOCATION = new Identifier("textures/entity/minecart.png");
    protected Model model = new MinecartModel();

    public MinecartRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
        this.shadowSize = 0.5F;
    }

    public void render(T minecartEntity, double d, double e, double f, float g, float h) {
        GlStateManager.m_55305366();
        this.bindTexture(minecartEntity);
        long l = minecartEntity.getNetworkId() * 493286711L;
        l = l * l * 4392167121L + l * 98761L;
        float i = (((float)(l >> 16 & 7L) + 0.5F) / 8.0F - 0.5F) * 0.004F;
        float j = (((float)(l >> 20 & 7L) + 0.5F) / 8.0F - 0.5F) * 0.004F;
        float k = (((float)(l >> 24 & 7L) + 0.5F) / 8.0F - 0.5F) * 0.004F;
        GlStateManager.m_36201038(i, j, k);
        double m = minecartEntity.prevX + (minecartEntity.x - minecartEntity.prevX) * h;
        double n = minecartEntity.prevY + (minecartEntity.y - minecartEntity.prevY) * h;
        double o = minecartEntity.prevZ + (minecartEntity.z - minecartEntity.prevZ) * h;
        double p = 0.3F;
        Vec3d vec3d = minecartEntity.snapPositionToRail(m, n, o);
        float q = minecartEntity.lastPitch + (minecartEntity.pitch - minecartEntity.lastPitch) * h;
        if (vec3d != null) {
            Vec3d vec3d2 = minecartEntity.snapPositionToRailWithOffset(m, n, o, 0.3F);
            Vec3d vec3d3 = minecartEntity.snapPositionToRailWithOffset(m, n, o, -0.3F);
            if (vec3d2 == null) {
                vec3d2 = vec3d;
            }

            if (vec3d3 == null) {
                vec3d3 = vec3d;
            }

            d += vec3d.x - m;
            e += (vec3d2.y + vec3d3.y) / 2.0 - n;
            f += vec3d.z - o;
            Vec3d vec3d4 = vec3d3.add(-vec3d2.x, -vec3d2.y, -vec3d2.z);
            if (vec3d4.length() != 0.0) {
                vec3d4 = vec3d4.normalize();
                g = (float)(Math.atan2(vec3d4.z, vec3d4.x) * 180.0 / Math.PI);
                q = (float)(Math.atan(vec3d4.y) * 73.0);
            }
        }

        GlStateManager.m_36201038((float)d, (float)e + 0.375F, (float)f);
        GlStateManager.m_51248307(180.0F - g, 0.0F, 1.0F, 0.0F);
        GlStateManager.m_51248307(-q, 0.0F, 0.0F, 1.0F);
        float r = minecartEntity.getDamagedTimer() - h;
        float s = minecartEntity.getDamage() - h;
        if (s < 0.0F) {
            s = 0.0F;
        }

        if (r > 0.0F) {
            GlStateManager.m_51248307(MathHelper.sin(r) * r * s / 10.0F * minecartEntity.getDamagedSwingDirection(), 1.0F, 0.0F, 0.0F);
        }

        int t = minecartEntity.getDisplayBlockOffset();
        if (this.solidRender) {
            GlStateManager.enableColorMaterial();
            GlStateManager.setupSolidRenderingTextureCombine(this.getTeamColor(minecartEntity));
        }

        BlockState blockState = minecartEntity.getDisplayBlock();
        if (blockState.getRenderType() != RenderType.INVISIBLE) {
            GlStateManager.m_55305366();
            this.bindTexture(TextureAtlas.BLOCKS_LOCATION);
            float u = 0.75F;
            GlStateManager.m_77345436(0.75F, 0.75F, 0.75F);
            GlStateManager.m_36201038(-0.5F, (t - 8) / 16.0F, 0.5F);
            this.renderBlockInMinecart(minecartEntity, h, blockState);
            GlStateManager.m_23590488();
            GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
            this.bindTexture(minecartEntity);
        }

        GlStateManager.m_77345436(-1.0F, -1.0F, 1.0F);
        this.model.render(minecartEntity, 0.0F, 0.0F, -0.1F, 0.0F, 0.0F, 0.0625F);
        GlStateManager.m_23590488();
        if (this.solidRender) {
            GlStateManager.tearDownSolidRenderingTextureCombine();
            GlStateManager.disableColorMaterial();
        }

        super.render(minecartEntity, d, e, f, g, h);
    }

    protected Identifier getTextureLocation(T minecartEntity) {
        return MINECART_LOCATION;
    }

    protected void renderBlockInMinecart(T minecartEntity, float f, BlockState blockState) {
        GlStateManager.m_55305366();
        Minecraft.getInstance().getBlockRenderDispatcher().renderAsItem(blockState, minecartEntity.getBrightness());
        GlStateManager.m_23590488();
    }
}

