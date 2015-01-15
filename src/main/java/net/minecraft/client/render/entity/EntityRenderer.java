package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.CameraView;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class EntityRenderer {
    private static final Identifier SHADOW_TEXTURE = new Identifier("textures/misc/shadow.png");
    protected final EntityRenderDispatcher dispatcher;
    protected float shadowSize;
    protected float shadowDarkness = 1.0F;

    protected EntityRenderer(EntityRenderDispatcher var1) {
        this.dispatcher = var1;
    }

    public boolean shouldRender(Entity var1, CameraView var2, double var3, double var5, double var7) {
        Box var9 = var1.getBoundingBox();
        if (var9.isInvalid() || var9.getAverage() == 0.0) {
            var9 = new Box(var1.x - 2.0, var1.y - 2.0, var1.z - 2.0, var1.x + 2.0, var1.y + 2.0, var1.z + 2.0);
        }

        return var1.shouldRender(var3, var5, var7) && (var1.ignoreCameraFrustum || var2.isBoxInFrustum(var9));
    }

    public void render(Entity var1, double var2, double var4, double var6, float var8, float var9) {
        this.method_10208(var1, var2, var4, var6);
    }

    protected void method_10208(Entity var1, double var2, double var4, double var6) {
        if (this.hasLabel(var1)) {
            this.renderLabelIfPresent(var1, var1.getName().asFormattedString(), var2, var4, var6, 64);
        }
    }

    /**
     * Determines whether the passed entity should render with a nameplate above its head.
     * 
     * <p>Checks for a custom name tag on living entities, and for teams/team visibilities for players.</p>
     */
    protected boolean hasLabel(Entity var1) {
        return var1.shouldRenderName() && var1.hasCustomName();
    }

    protected void method_10209(Entity var1, double var2, double var4, double var6, String var8, float var9, double var10) {
        this.renderLabelIfPresent(var1, var8, var2, var4, var6, 64);
    }

    protected abstract Identifier getTexture(Entity entity);

    protected boolean bindTexture(Entity var1) {
        Identifier var2 = this.getTexture(var1);
        if (var2 == null) {
            return false;
        }

        this.bindTexture(var2);
        return true;
    }

    public void bindTexture(Identifier var1) {
        this.dispatcher.textureManager.bindTexture(var1);
    }

    private void renderFire(Entity var1, double var2, double var4, double var6, float var8) {
        GlStateManager.disableLighting();
        SpriteAtlasTexture var9 = MinecraftClient.getInstance().getSpriteAtlasTexture();
        Sprite var10 = var9.getSprite("minecraft:blocks/fire_layer_0");
        Sprite var11 = var9.getSprite("minecraft:blocks/fire_layer_1");
        GlStateManager.pushMatrix();
        GlStateManager.translate((float)var2, (float)var4, (float)var6);
        float var12 = var1.width * 1.4F;
        GlStateManager.scale(var12, var12, var12);
        Tessellator var13 = Tessellator.getInstance();
        BufferBuilder var14 = var13.getBuffer();
        float var15 = 0.5F;
        float var16 = 0.0F;
        float var17 = var1.height / var12;
        float var18 = (float)(var1.y - var1.getBoundingBox().minY);
        GlStateManager.rotate(-this.dispatcher.yaw, 0.0F, 1.0F, 0.0F);
        GlStateManager.translate(0.0F, 0.0F, -0.3F + (int)var17 * 0.02F);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        float var19 = 0.0F;
        int var20 = 0;
        var14.method_21806();

        while (var17 > 0.0F) {
            Sprite var21 = var20 % 2 == 0 ? var10 : var11;
            this.bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
            float var22 = var21.getMinU();
            float var23 = var21.getMinV();
            float var24 = var21.getMaxU();
            float var25 = var21.getMaxV();
            if (var20 / 2 % 2 == 0) {
                float var26 = var24;
                var24 = var22;
                var22 = var26;
            }

            var14.method_9728(var15 - var16, 0.0F - var18, var19, var24, var25);
            var14.method_9728(-var15 - var16, 0.0F - var18, var19, var22, var25);
            var14.method_9728(-var15 - var16, 1.4F - var18, var19, var22, var23);
            var14.method_9728(var15 - var16, 1.4F - var18, var19, var24, var23);
            var17 -= 0.45F;
            var18 -= 0.45F;
            var15 *= 0.9F;
            var19 += 0.03F;
            var20++;
        }

        var13.draw();
        GlStateManager.popMatrix();
        GlStateManager.enableLighting();
    }

    private void renderShadow(Entity var1, double var2, double var4, double var6, float var8, float var9) {
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        this.dispatcher.textureManager.bindTexture(SHADOW_TEXTURE);
        World var10 = this.getWorld();
        GlStateManager.depthMask(false);
        float var11 = this.shadowSize;
        if (var1 instanceof MobEntity) {
            MobEntity var12 = (MobEntity)var1;
            var11 *= var12.method_2638();
            if (var12.isBaby()) {
                var11 *= 0.5F;
            }
        }

        double var35 = var1.prevTickX + (var1.x - var1.prevTickX) * var9;
        double var14 = var1.prevTickY + (var1.y - var1.prevTickY) * var9;
        double var16 = var1.prevTickZ + (var1.z - var1.prevTickZ) * var9;
        int var18 = MathHelper.floor(var35 - var11);
        int var19 = MathHelper.floor(var35 + var11);
        int var20 = MathHelper.floor(var14 - var11);
        int var21 = MathHelper.floor(var14);
        int var22 = MathHelper.floor(var16 - var11);
        int var23 = MathHelper.floor(var16 + var11);
        double var24 = var2 - var35;
        double var26 = var4 - var14;
        double var28 = var6 - var16;
        Tessellator var30 = Tessellator.getInstance();
        BufferBuilder var31 = var30.getBuffer();
        var31.method_21806();

        for (BlockPos var33 : BlockPos.mutableIterate(new BlockPos(var18, var20, var22), new BlockPos(var19, var21, var23))) {
            Block var34 = var10.getBlockState(var33.down()).getBlock();
            if (var34.getBlockType() != -1 && var10.getLightLevelWithNeighbours(var33) > 3) {
                this.method_10207(var34, var2, var4, var6, var33, var8, var11, var24, var26, var28);
            }
        }

        var30.draw();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableBlend();
        GlStateManager.depthMask(true);
    }

    private World getWorld() {
        return this.dispatcher.world;
    }

    private void method_10207(
        Block var1, double var2, double var4, double var6, BlockPos var8, float var9, float var10, double var11, double var13, double var15
    ) {
        if (var1.renderAsNormalBlock()) {
            Tessellator var17 = Tessellator.getInstance();
            BufferBuilder var18 = var17.getBuffer();
            double var19 = (var9 - (var4 - (var8.getY() + var13)) / 2.0) * 0.5 * this.getWorld().getBrightness(var8);
            if (!(var19 < 0.0)) {
                if (var19 > 1.0) {
                    var19 = 1.0;
                }

                var18.method_9731(1.0F, 1.0F, 1.0F, (float)var19);
                double var21 = var8.getX() + var1.getMinX() + var11;
                double var23 = var8.getX() + var1.getMaxX() + var11;
                double var25 = var8.getY() + var1.getMinY() + var13 + 0.015625;
                double var27 = var8.getZ() + var1.getMinZ() + var15;
                double var29 = var8.getZ() + var1.getMaxZ() + var15;
                float var31 = (float)((var2 - var21) / 2.0 / var10 + 0.5);
                float var32 = (float)((var2 - var23) / 2.0 / var10 + 0.5);
                float var33 = (float)((var6 - var27) / 2.0 / var10 + 0.5);
                float var34 = (float)((var6 - var29) / 2.0 / var10 + 0.5);
                var18.method_9728(var21, var25, var27, var31, var33);
                var18.method_9728(var21, var25, var29, var31, var34);
                var18.method_9728(var23, var25, var29, var32, var34);
                var18.method_9728(var23, var25, var27, var32, var33);
            }
        }
    }

    public static void method_1527(Box var0, double var1, double var3, double var5) {
        GlStateManager.disableTexture();
        Tessellator var7 = Tessellator.getInstance();
        BufferBuilder var8 = var7.getBuffer();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        var8.method_21806();
        var8.offset(var1, var3, var5);
        var8.method_21808(0.0F, 0.0F, -1.0F);
        var8.method_9742(var0.minX, var0.maxY, var0.minZ);
        var8.method_9742(var0.maxX, var0.maxY, var0.minZ);
        var8.method_9742(var0.maxX, var0.minY, var0.minZ);
        var8.method_9742(var0.minX, var0.minY, var0.minZ);
        var8.method_21808(0.0F, 0.0F, 1.0F);
        var8.method_9742(var0.minX, var0.minY, var0.maxZ);
        var8.method_9742(var0.maxX, var0.minY, var0.maxZ);
        var8.method_9742(var0.maxX, var0.maxY, var0.maxZ);
        var8.method_9742(var0.minX, var0.maxY, var0.maxZ);
        var8.method_21808(0.0F, -1.0F, 0.0F);
        var8.method_9742(var0.minX, var0.minY, var0.minZ);
        var8.method_9742(var0.maxX, var0.minY, var0.minZ);
        var8.method_9742(var0.maxX, var0.minY, var0.maxZ);
        var8.method_9742(var0.minX, var0.minY, var0.maxZ);
        var8.method_21808(0.0F, 1.0F, 0.0F);
        var8.method_9742(var0.minX, var0.maxY, var0.maxZ);
        var8.method_9742(var0.maxX, var0.maxY, var0.maxZ);
        var8.method_9742(var0.maxX, var0.maxY, var0.minZ);
        var8.method_9742(var0.minX, var0.maxY, var0.minZ);
        var8.method_21808(-1.0F, 0.0F, 0.0F);
        var8.method_9742(var0.minX, var0.minY, var0.maxZ);
        var8.method_9742(var0.minX, var0.maxY, var0.maxZ);
        var8.method_9742(var0.minX, var0.maxY, var0.minZ);
        var8.method_9742(var0.minX, var0.minY, var0.minZ);
        var8.method_21808(1.0F, 0.0F, 0.0F);
        var8.method_9742(var0.maxX, var0.minY, var0.minZ);
        var8.method_9742(var0.maxX, var0.maxY, var0.minZ);
        var8.method_9742(var0.maxX, var0.maxY, var0.maxZ);
        var8.method_9742(var0.maxX, var0.minY, var0.maxZ);
        var8.offset(0.0, 0.0, 0.0);
        var7.draw();
        GlStateManager.enableTexture();
    }

    public void postRender(Entity var1, double var2, double var4, double var6, float var8, float var9) {
        if (this.dispatcher.options != null) {
            if (this.dispatcher.options.entityShadows && this.shadowSize > 0.0F && !var1.isInvisible() && this.dispatcher.shouldRenderShadows()) {
                double var10 = this.dispatcher.squaredDistanceToCamera(var1.x, var1.y, var1.z);
                float var12 = (float)((1.0 - var10 / 256.0) * this.shadowDarkness);
                if (var12 > 0.0F) {
                    this.renderShadow(var1, var2, var4, var6, var12, var9);
                }
            }

            if (var1.doesRenderOnFire() && (!(var1 instanceof PlayerEntity) || !((PlayerEntity)var1).isSpectator())) {
                this.renderFire(var1, var2, var4, var6, var9);
            }
        }
    }

    public TextRenderer getFontRenderer() {
        return this.dispatcher.getTextRenderer();
    }

    protected void renderLabelIfPresent(Entity var1, String var2, double var3, double var5, double var7, int var9) {
        double var10 = var1.squaredDistanceTo(this.dispatcher.field_11098);
        if (!(var10 > var9 * var9)) {
            TextRenderer var12 = this.getFontRenderer();
            float var13 = 1.6F;
            float var14 = 0.016666668F * var13;
            GlStateManager.pushMatrix();
            GlStateManager.translate((float)var3 + 0.0F, (float)var5 + var1.height + 0.5F, (float)var7);
            GL11.glNormal3f(0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(-this.dispatcher.yaw, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(this.dispatcher.pitch, 1.0F, 0.0F, 0.0F);
            GlStateManager.scale(-var14, -var14, var14);
            GlStateManager.disableLighting();
            GlStateManager.depthMask(false);
            GlStateManager.disableDepthTest();
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(770, 771, 1, 0);
            Tessellator var15 = Tessellator.getInstance();
            BufferBuilder var16 = var15.getBuffer();
            byte var17 = 0;
            if (var2.equals("deadmau5")) {
                var17 = -10;
            }

            GlStateManager.disableTexture();
            var16.method_21806();
            int var18 = var12.getStringWidth(var2) / 2;
            var16.method_9731(0.0F, 0.0F, 0.0F, 0.25F);
            var16.method_9742(-var18 - 1, -1 + var17, 0.0);
            var16.method_9742(-var18 - 1, 8 + var17, 0.0);
            var16.method_9742(var18 + 1, 8 + var17, 0.0);
            var16.method_9742(var18 + 1, -1 + var17, 0.0);
            var15.draw();
            GlStateManager.enableTexture();
            var12.draw(var2, -var12.getStringWidth(var2) / 2, var17, 553648127);
            GlStateManager.enableDepthTest();
            GlStateManager.depthMask(true);
            var12.draw(var2, -var12.getStringWidth(var2) / 2, var17, -1);
            GlStateManager.enableLighting();
            GlStateManager.disableBlend();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.popMatrix();
        }
    }

    public EntityRenderDispatcher getRenderManager() {
        return this.dispatcher;
    }
}

