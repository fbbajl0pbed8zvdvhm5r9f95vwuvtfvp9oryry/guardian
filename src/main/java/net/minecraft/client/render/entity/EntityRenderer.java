package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.Culler;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class EntityRenderer {
    private static final Identifier SHADOW_LOCATION = new Identifier("textures/misc/shadow.png");
    protected final EntityRenderDispatcher dispatcher;
    protected float shadowSize;
    protected float shadowDarkness = 1.0F;

    protected EntityRenderer(EntityRenderDispatcher var1) {
        this.dispatcher = var1;
    }

    public boolean shouldRender(Entity var1, Culler var2, double var3, double var5, double var7) {
        return var1.shouldRender(var3, var5, var7) && (var1.ignoreCameraFrustum || var2.isVisible(var1.getShape()));
    }

    public void render(Entity var1, double var2, double var4, double var6, float var8, float var9) {
        this.renderNameTag(var1, var2, var4, var6);
    }

    protected void renderNameTag(Entity var1, double var2, double var4, double var6) {
        if (this.shouldRenderNameTag(var1)) {
            this.renderNameTag(var1, var1.getDisplayName().getFormattedString(), var2, var4, var6, 64);
        }
    }

    protected boolean shouldRenderNameTag(Entity var1) {
        return var1.shouldShowNameTag() && var1.hasCustomName();
    }

    protected void renderNameTag(Entity var1, double var2, double var4, double var6, String var8, float var9, double var10) {
        this.renderNameTag(var1, var8, var2, var4, var6, 64);
    }

    protected abstract Identifier getTextureLocation(Entity entity);

    protected boolean bindTexture(Entity var1) {
        Identifier var2 = this.getTextureLocation(var1);
        if (var2 == null) {
            return false;
        }

        this.bindTexture(var2);
        return true;
    }

    public void bindTexture(Identifier var1) {
        this.dispatcher.textureManager.bind(var1);
    }

    private void renderOnFire(Entity var1, double var2, double var4, double var6, float var8) {
        GlStateManager.disableLighting();
        TextureAtlas var9 = Minecraft.getInstance().getBlocksAtlas();
        TextureAtlasSprite var10 = var9.getSprite("minecraft:blocks/fire_layer_0");
        TextureAtlasSprite var11 = var9.getSprite("minecraft:blocks/fire_layer_1");
        GlStateManager.pushMatrix();
        GlStateManager.translatef((float)var2, (float)var4, (float)var6);
        float var12 = var1.width * 1.4F;
        GlStateManager.scalef(var12, var12, var12);
        Tesselator var13 = Tesselator.getInstance();
        BufferBuilder var14 = var13.getBuffer();
        float var15 = 0.5F;
        float var16 = 0.0F;
        float var17 = var1.height / var12;
        float var18 = (float)(var1.y - var1.getShape().minY);
        GlStateManager.rotatef(-this.dispatcher.cameraYaw, 0.0F, 1.0F, 0.0F);
        GlStateManager.translatef(0.0F, 0.0F, -0.3F + (int)var17 * 0.02F);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        float var19 = 0.0F;
        int var20 = 0;
        var14.begin();

        while (var17 > 0.0F) {
            TextureAtlasSprite var21 = var20 % 2 == 0 ? var10 : var11;
            this.bindTexture(TextureAtlas.BLOCKS_LOCATION);
            float var22 = var21.getUMin();
            float var23 = var21.getVMin();
            float var24 = var21.getUMax();
            float var25 = var21.getVMax();
            if (var20 / 2 % 2 == 0) {
                float var26 = var24;
                var24 = var22;
                var22 = var26;
            }

            var14.vertex(var15 - var16, 0.0F - var18, var19, var24, var25);
            var14.vertex(-var15 - var16, 0.0F - var18, var19, var22, var25);
            var14.vertex(-var15 - var16, 1.4F - var18, var19, var22, var23);
            var14.vertex(var15 - var16, 1.4F - var18, var19, var24, var23);
            var17 -= 0.45F;
            var18 -= 0.45F;
            var15 *= 0.9F;
            var19 += 0.03F;
            var20++;
        }

        var13.end();
        GlStateManager.popMatrix();
        GlStateManager.enableLighting();
    }

    private void renderShadow(Entity var1, double var2, double var4, double var6, float var8, float var9) {
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        this.dispatcher.textureManager.bind(SHADOW_LOCATION);
        World var10 = this.getWorld();
        GlStateManager.depthMask(false);
        float var11 = this.shadowSize;
        if (var1 instanceof MobEntity) {
            MobEntity var12 = (MobEntity)var1;
            var11 *= var12.getShadowScale();
            if (var12.isBaby()) {
                var11 *= 0.5F;
            }
        }

        double var35 = var1.prevX + (var1.x - var1.prevX) * var9;
        double var14 = var1.prevY + (var1.y - var1.prevY) * var9;
        double var16 = var1.prevZ + (var1.z - var1.prevZ) * var9;
        int var18 = MathHelper.floor(var35 - var11);
        int var19 = MathHelper.floor(var35 + var11);
        int var20 = MathHelper.floor(var14 - var11);
        int var21 = MathHelper.floor(var14);
        int var22 = MathHelper.floor(var16 - var11);
        int var23 = MathHelper.floor(var16 + var11);
        double var24 = var2 - var35;
        double var26 = var4 - var14;
        double var28 = var6 - var16;
        Tesselator var30 = Tesselator.getInstance();
        BufferBuilder var31 = var30.getBuffer();
        var31.begin();

        for (BlockPos var33 : BlockPos.iterateRegion(new BlockPos(var18, var20, var22), new BlockPos(var19, var21, var23))) {
            Block var34 = var10.getBlockState(var33.down()).getBlock();
            if (var34.getRenderType() != -1 && var10.getRawBrightness(var33) > 3) {
                this.renderShadowOnBlock(var34, var2, var4, var6, var33, var8, var11, var24, var26, var28);
            }
        }

        var30.end();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableBlend();
        GlStateManager.depthMask(true);
    }

    private World getWorld() {
        return this.dispatcher.world;
    }

    private void renderShadowOnBlock(
        Block var1, double var2, double var4, double var6, BlockPos var8, float var9, float var10, double var11, double var13, double var15
    ) {
        if (var1.isCube()) {
            Tesselator var17 = Tesselator.getInstance();
            BufferBuilder var18 = var17.getBuffer();
            double var19 = (var9 - (var4 - (var8.getY() + var13)) / 2.0) * 0.5 * this.getWorld().getBrightness(var8);
            if (!(var19 < 0.0)) {
                if (var19 > 1.0) {
                    var19 = 1.0;
                }

                var18.color(1.0F, 1.0F, 1.0F, (float)var19);
                double var21 = var8.getX() + var1.getMinX() + var11;
                double var23 = var8.getX() + var1.getMaxX() + var11;
                double var25 = var8.getY() + var1.getMinY() + var13 + 0.015625;
                double var27 = var8.getZ() + var1.getMinZ() + var15;
                double var29 = var8.getZ() + var1.getMaxZ() + var15;
                float var31 = (float)((var2 - var21) / 2.0 / var10 + 0.5);
                float var32 = (float)((var2 - var23) / 2.0 / var10 + 0.5);
                float var33 = (float)((var6 - var27) / 2.0 / var10 + 0.5);
                float var34 = (float)((var6 - var29) / 2.0 / var10 + 0.5);
                var18.vertex(var21, var25, var27, var31, var33);
                var18.vertex(var21, var25, var29, var31, var34);
                var18.vertex(var23, var25, var29, var32, var34);
                var18.vertex(var23, var25, var27, var32, var33);
            }
        }
    }

    public static void renderShape(Box var0, double var1, double var3, double var5) {
        GlStateManager.disableTexture();
        Tesselator var7 = Tesselator.getInstance();
        BufferBuilder var8 = var7.getBuffer();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        var8.begin();
        var8.offset(var1, var3, var5);
        var8.normal(0.0F, 0.0F, -1.0F);
        var8.vertex(var0.minX, var0.maxY, var0.minZ);
        var8.vertex(var0.maxX, var0.maxY, var0.minZ);
        var8.vertex(var0.maxX, var0.minY, var0.minZ);
        var8.vertex(var0.minX, var0.minY, var0.minZ);
        var8.normal(0.0F, 0.0F, 1.0F);
        var8.vertex(var0.minX, var0.minY, var0.maxZ);
        var8.vertex(var0.maxX, var0.minY, var0.maxZ);
        var8.vertex(var0.maxX, var0.maxY, var0.maxZ);
        var8.vertex(var0.minX, var0.maxY, var0.maxZ);
        var8.normal(0.0F, -1.0F, 0.0F);
        var8.vertex(var0.minX, var0.minY, var0.minZ);
        var8.vertex(var0.maxX, var0.minY, var0.minZ);
        var8.vertex(var0.maxX, var0.minY, var0.maxZ);
        var8.vertex(var0.minX, var0.minY, var0.maxZ);
        var8.normal(0.0F, 1.0F, 0.0F);
        var8.vertex(var0.minX, var0.maxY, var0.maxZ);
        var8.vertex(var0.maxX, var0.maxY, var0.maxZ);
        var8.vertex(var0.maxX, var0.maxY, var0.minZ);
        var8.vertex(var0.minX, var0.maxY, var0.minZ);
        var8.normal(-1.0F, 0.0F, 0.0F);
        var8.vertex(var0.minX, var0.minY, var0.maxZ);
        var8.vertex(var0.minX, var0.maxY, var0.maxZ);
        var8.vertex(var0.minX, var0.maxY, var0.minZ);
        var8.vertex(var0.minX, var0.minY, var0.minZ);
        var8.normal(1.0F, 0.0F, 0.0F);
        var8.vertex(var0.maxX, var0.minY, var0.minZ);
        var8.vertex(var0.maxX, var0.maxY, var0.minZ);
        var8.vertex(var0.maxX, var0.maxY, var0.maxZ);
        var8.vertex(var0.maxX, var0.minY, var0.maxZ);
        var8.offset(0.0, 0.0, 0.0);
        var7.end();
        GlStateManager.enableTexture();
    }

    public static void renderShapeFlat(Box var0) {
        Tesselator var1 = Tesselator.getInstance();
        BufferBuilder var2 = var1.getBuffer();
        var2.begin();
        var2.vertex(var0.minX, var0.maxY, var0.minZ);
        var2.vertex(var0.maxX, var0.maxY, var0.minZ);
        var2.vertex(var0.maxX, var0.minY, var0.minZ);
        var2.vertex(var0.minX, var0.minY, var0.minZ);
        var2.vertex(var0.minX, var0.minY, var0.maxZ);
        var2.vertex(var0.maxX, var0.minY, var0.maxZ);
        var2.vertex(var0.maxX, var0.maxY, var0.maxZ);
        var2.vertex(var0.minX, var0.maxY, var0.maxZ);
        var2.vertex(var0.minX, var0.minY, var0.minZ);
        var2.vertex(var0.maxX, var0.minY, var0.minZ);
        var2.vertex(var0.maxX, var0.minY, var0.maxZ);
        var2.vertex(var0.minX, var0.minY, var0.maxZ);
        var2.vertex(var0.minX, var0.maxY, var0.maxZ);
        var2.vertex(var0.maxX, var0.maxY, var0.maxZ);
        var2.vertex(var0.maxX, var0.maxY, var0.minZ);
        var2.vertex(var0.minX, var0.maxY, var0.minZ);
        var2.vertex(var0.minX, var0.minY, var0.maxZ);
        var2.vertex(var0.minX, var0.maxY, var0.maxZ);
        var2.vertex(var0.minX, var0.maxY, var0.minZ);
        var2.vertex(var0.minX, var0.minY, var0.minZ);
        var2.vertex(var0.maxX, var0.minY, var0.minZ);
        var2.vertex(var0.maxX, var0.maxY, var0.minZ);
        var2.vertex(var0.maxX, var0.maxY, var0.maxZ);
        var2.vertex(var0.maxX, var0.minY, var0.maxZ);
        var1.end();
    }

    public void postRender(Entity var1, double var2, double var4, double var6, float var8, float var9) {
        if (this.dispatcher.options.fancyGraphics && this.shadowSize > 0.0F && !var1.isInvisible() && this.dispatcher.shouldRenderShadow()) {
            double var10 = this.dispatcher.squaredDistanceToCamera(var1.x, var1.y, var1.z);
            float var12 = (float)((1.0 - var10 / 256.0) * this.shadowDarkness);
            if (var12 > 0.0F) {
                this.renderShadow(var1, var2, var4, var6, var12, var9);
            }
        }

        if (var1.shouldRenderOnFire()) {
            this.renderOnFire(var1, var2, var4, var6, var9);
        }
    }

    public TextRenderer getTextRenderer() {
        return this.dispatcher.getTextRenderer();
    }

    protected void renderNameTag(Entity var1, String var2, double var3, double var5, double var7, int var9) {
        double var10 = var1.squaredDistanceTo(this.dispatcher.camera);
        if (!(var10 > var9 * var9)) {
            TextRenderer var12 = this.getTextRenderer();
            float var13 = 1.6F;
            float var14 = 0.016666668F * var13;
            GlStateManager.pushMatrix();
            GlStateManager.translatef((float)var3 + 0.0F, (float)var5 + var1.height + 0.5F, (float)var7);
            GL11.glNormal3f(0.0F, 1.0F, 0.0F);
            GlStateManager.rotatef(-this.dispatcher.cameraYaw, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotatef(this.dispatcher.cameraPitch, 1.0F, 0.0F, 0.0F);
            GlStateManager.scalef(-var14, -var14, var14);
            GlStateManager.disableLighting();
            GlStateManager.depthMask(false);
            GlStateManager.disableDepthTest();
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(770, 771, 1, 0);
            Tesselator var15 = Tesselator.getInstance();
            BufferBuilder var16 = var15.getBuffer();
            byte var17 = 0;
            if (var2.equals("deadmau5")) {
                var17 = -10;
            }

            GlStateManager.disableTexture();
            var16.begin();
            int var18 = var12.getWidth(var2) / 2;
            var16.color(0.0F, 0.0F, 0.0F, 0.25F);
            var16.vertex(-var18 - 1, -1 + var17, 0.0);
            var16.vertex(-var18 - 1, 8 + var17, 0.0);
            var16.vertex(var18 + 1, 8 + var17, 0.0);
            var16.vertex(var18 + 1, -1 + var17, 0.0);
            var15.end();
            GlStateManager.enableTexture();
            var12.draw(var2, -var12.getWidth(var2) / 2, var17, 553648127);
            GlStateManager.enableDepthTest();
            GlStateManager.depthMask(true);
            var12.draw(var2, -var12.getWidth(var2) / 2, var17, -1);
            GlStateManager.enableLighting();
            GlStateManager.disableBlend();
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.popMatrix();
        }
    }

    public EntityRenderDispatcher getDispatcher() {
        return this.dispatcher;
    }
}

