package net.minecraft.client.render.item;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2464;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.ClientPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.map.MapState;
import net.minecraft.util.Identifier;
import net.minecraft.util.UseAction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class HeldItemRenderer {
    private static final Identifier MAP_BACKGROUND = new Identifier("textures/map/map_background.png");
    private static final Identifier UNDERWATER_TEXTURE = new Identifier("textures/misc/underwater.png");
    private final MinecraftClient client;
    private ItemStack mainHand;
    private float equipProgress;
    private float lastEquipProgress;
    private final EntityRenderDispatcher entityRenderer;
    private final ItemRenderer itemRenderer;
    private int selectedSlot = -1;

    public HeldItemRenderer(MinecraftClient var1) {
        this.client = var1;
        this.entityRenderer = var1.getEntityRenderManager();
        this.itemRenderer = var1.getItemRenderer();
    }

    public void method_9872(LivingEntity var1, ItemStack var2, class_2464 var3) {
        if (var2 != null) {
            Item var4 = var2.getItem();
            Block var5 = Block.getBlockFromItem(var4);
            GlStateManager.pushMatrix();
            if (this.itemRenderer.hasDepth(var2)) {
                GlStateManager.scale(2.0F, 2.0F, 2.0F);
                if (this.isTranslucent(var5)) {
                    GlStateManager.depthMask(false);
                }
            }

            this.itemRenderer.method_10245(var2, var1, var3);
            if (this.isTranslucent(var5)) {
                GlStateManager.depthMask(true);
            }

            GlStateManager.popMatrix();
        }
    }

    private boolean isTranslucent(Block var1) {
        return var1 != null && var1.getRenderLayerType() == RenderLayer.TRANSLUCENT;
    }

    private void rotate(float var1, float var2) {
        GlStateManager.pushMatrix();
        GlStateManager.rotate(var1, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotate(var2, 0.0F, 1.0F, 0.0F);
        DiffuseLighting.enableNormally();
        GlStateManager.popMatrix();
    }

    private void applyPlayerLighting(AbstractClientPlayerEntity var1) {
        int var2 = this.client.world.getLight(new BlockPos(var1.x, var1.y + var1.getEyeHeight(), var1.z), 0);
        float var3 = var2 & 65535;
        float var4 = var2 >> 16;
        GLX.gl13MultiTexCoord2f(GLX.lightmapTextureUnit, var3, var4);
    }

    private void applyPlayerRotation(ClientPlayerEntity var1, float var2) {
        float var3 = var1.lastRenderPitch + (var1.renderPitch - var1.lastRenderPitch) * var2;
        float var4 = var1.lastRenderYaw + (var1.renderYaw - var1.lastRenderYaw) * var2;
        GlStateManager.rotate((var1.pitch - var3) * 0.1F, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotate((var1.yaw - var4) * 0.1F, 0.0F, 1.0F, 0.0F);
    }

    private float getMapAngle(float var1) {
        float var2 = 1.0F - var1 / 45.0F + 0.1F;
        var2 = MathHelper.clamp(var2, 0.0F, 1.0F);
        return -MathHelper.cos(var2 * (float) Math.PI) * 0.5F + 0.5F;
    }

    private void renderRightMapArm(PlayerEntityRenderer var1) {
        GlStateManager.pushMatrix();
        GlStateManager.rotate(54.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(64.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotate(-62.0F, 0.0F, 0.0F, 1.0F);
        GlStateManager.translate(0.25F, -0.85F, 0.75F);
        var1.renderRightArm(this.client.player);
        GlStateManager.popMatrix();
    }

    private void renderLeftMapArm(PlayerEntityRenderer var1) {
        GlStateManager.pushMatrix();
        GlStateManager.rotate(92.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(45.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotate(41.0F, 0.0F, 0.0F, 1.0F);
        GlStateManager.translate(-0.3F, -1.1F, 0.45F);
        var1.renderLeftArm(this.client.player);
        GlStateManager.popMatrix();
    }

    private void renderMapArms(AbstractClientPlayerEntity var1) {
        this.client.getTextureManager().bindTexture(var1.getCapeId());
        EntityRenderer var2 = this.entityRenderer.getRenderer(this.client.player);
        PlayerEntityRenderer var3 = (PlayerEntityRenderer)var2;
        if (!var1.isInvisible()) {
            GlStateManager.disableCull();
            this.renderRightMapArm(var3);
            this.renderLeftMapArm(var3);
            GlStateManager.enableCull();
        }
    }

    private void renderMap(AbstractClientPlayerEntity var1, float var2, float var3, float var4) {
        float var5 = -0.4F * MathHelper.sin(MathHelper.sqrt(var4) * (float) Math.PI);
        float var6 = 0.2F * MathHelper.sin(MathHelper.sqrt(var4) * (float) Math.PI * 2.0F);
        float var7 = -0.2F * MathHelper.sin(var4 * (float) Math.PI);
        GlStateManager.translate(var5, var6, var7);
        float var8 = this.getMapAngle(var2);
        GlStateManager.translate(0.0F, 0.04F, -0.72F);
        GlStateManager.translate(0.0F, var3 * -1.2F, 0.0F);
        GlStateManager.translate(0.0F, var8 * -0.5F, 0.0F);
        GlStateManager.rotate(90.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(var8 * -85.0F, 0.0F, 0.0F, 1.0F);
        GlStateManager.rotate(0.0F, 1.0F, 0.0F, 0.0F);
        this.renderMapArms(var1);
        float var9 = MathHelper.sin(var4 * var4 * (float) Math.PI);
        float var10 = MathHelper.sin(MathHelper.sqrt(var4) * (float) Math.PI);
        GlStateManager.rotate(var9 * -20.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(var10 * -20.0F, 0.0F, 0.0F, 1.0F);
        GlStateManager.rotate(var10 * -80.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.scale(0.38F, 0.38F, 0.38F);
        GlStateManager.rotate(90.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(180.0F, 0.0F, 0.0F, 1.0F);
        GlStateManager.rotate(0.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.translate(-1.0F, -1.0F, 0.0F);
        GlStateManager.scale(0.015625F, 0.015625F, 0.015625F);
        this.client.getTextureManager().bindTexture(MAP_BACKGROUND);
        Tessellator var11 = Tessellator.getInstance();
        BufferBuilder var12 = var11.getBuffer();
        GL11.glNormal3f(0.0F, 0.0F, -1.0F);
        var12.method_21806();
        var12.method_9728(-7.0, 135.0, 0.0, 0.0, 1.0);
        var12.method_9728(135.0, 135.0, 0.0, 1.0, 1.0);
        var12.method_9728(135.0, -7.0, 0.0, 1.0, 0.0);
        var12.method_9728(-7.0, -7.0, 0.0, 0.0, 0.0);
        var11.method_9927();
        MapState var13 = Items.FILLED_MAP.getMapState(this.mainHand, this.client.world);
        if (var13 != null) {
            this.client.gameRenderer.getMapRenderer().draw(var13, false);
        }
    }

    private void renderArm(AbstractClientPlayerEntity var1, float var2, float var3) {
        float var4 = -0.3F * MathHelper.sin(MathHelper.sqrt(var3) * (float) Math.PI);
        float var5 = 0.4F * MathHelper.sin(MathHelper.sqrt(var3) * (float) Math.PI * 2.0F);
        float var6 = -0.4F * MathHelper.sin(var3 * (float) Math.PI);
        GlStateManager.translate(var4, var5, var6);
        GlStateManager.translate(0.64000005F, -0.6F, -0.71999997F);
        GlStateManager.translate(0.0F, var2 * -0.6F, 0.0F);
        GlStateManager.rotate(45.0F, 0.0F, 1.0F, 0.0F);
        float var7 = MathHelper.sin(var3 * var3 * (float) Math.PI);
        float var8 = MathHelper.sin(MathHelper.sqrt(var3) * (float) Math.PI);
        GlStateManager.rotate(var8 * 70.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(var7 * -20.0F, 0.0F, 0.0F, 1.0F);
        this.client.getTextureManager().bindTexture(var1.getCapeId());
        GlStateManager.translate(-1.0F, 3.6F, 3.5F);
        GlStateManager.rotate(120.0F, 0.0F, 0.0F, 1.0F);
        GlStateManager.rotate(200.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotate(-135.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.scale(1.0F, 1.0F, 1.0F);
        GlStateManager.translate(5.6F, 0.0F, 0.0F);
        EntityRenderer var9 = this.entityRenderer.getRenderer(this.client.player);
        GlStateManager.disableCull();
        PlayerEntityRenderer var10 = (PlayerEntityRenderer)var9;
        var10.renderRightArm(this.client.player);
        GlStateManager.enableCull();
    }

    private void translateSwingProgress(float var1) {
        float var2 = -0.4F * MathHelper.sin(MathHelper.sqrt(var1) * (float) Math.PI);
        float var3 = 0.2F * MathHelper.sin(MathHelper.sqrt(var1) * (float) Math.PI * 2.0F);
        float var4 = -0.2F * MathHelper.sin(var1 * (float) Math.PI);
        GlStateManager.translate(var2, var3, var4);
    }

    private void applyEatOrDrinkTransformation(AbstractClientPlayerEntity var1, float var2) {
        float var3 = var1.getItemUseTicks() - var2 + 1.0F;
        float var4 = var3 / this.mainHand.getMaxUseTime();
        float var5 = MathHelper.abs(MathHelper.cos(var3 / 4.0F * (float) Math.PI) * 0.1F);
        if (var4 >= 0.8F) {
            var5 = 0.0F;
        }

        GlStateManager.translate(0.0F, var5, 0.0F);
        float var6 = 1.0F - (float)Math.pow(var4, 27.0);
        GlStateManager.translate(var6 * 0.6F, var6 * -0.5F, var6 * 0.0F);
        GlStateManager.rotate(var6 * 90.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(var6 * 10.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotate(var6 * 30.0F, 0.0F, 0.0F, 1.0F);
    }

    private void applyEquipAndSwingOffset(float var1, float var2) {
        GlStateManager.translate(0.56F, -0.52F, -0.71999997F);
        GlStateManager.translate(0.0F, var1 * -0.6F, 0.0F);
        GlStateManager.rotate(45.0F, 0.0F, 1.0F, 0.0F);
        float var3 = MathHelper.sin(var2 * var2 * (float) Math.PI);
        float var4 = MathHelper.sin(MathHelper.sqrt(var2) * (float) Math.PI);
        GlStateManager.rotate(var3 * -20.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(var4 * -20.0F, 0.0F, 0.0F, 1.0F);
        GlStateManager.rotate(var4 * -80.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.scale(0.4F, 0.4F, 0.4F);
    }

    private void applyBowTransformation(float var1, AbstractClientPlayerEntity var2) {
        GlStateManager.rotate(-18.0F, 0.0F, 0.0F, 1.0F);
        GlStateManager.rotate(-12.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(-8.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.translate(-0.9F, 0.2F, 0.0F);
        float var3 = this.mainHand.getMaxUseTime() - (var2.getItemUseTicks() - var1 + 1.0F);
        float var4 = var3 / 20.0F;
        var4 = (var4 * var4 + var4 * 2.0F) / 3.0F;
        if (var4 > 1.0F) {
            var4 = 1.0F;
        }

        if (var4 > 0.1F) {
            float var5 = MathHelper.sin((var3 - 0.1F) * 1.3F);
            float var6 = var4 - 0.1F;
            float var7 = var5 * var6;
            GlStateManager.translate(var7 * 0.0F, var7 * 0.01F, var7 * 0.0F);
        }

        GlStateManager.translate(var4 * 0.0F, var4 * 0.0F, var4 * 0.1F);
        GlStateManager.scale(1.0F, 1.0F, 1.0F + var4 * 0.2F);
    }

    private void applySwordBlockTransformation() {
        GlStateManager.translate(-0.5F, 0.2F, 0.0F);
        GlStateManager.rotate(30.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(-80.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotate(60.0F, 0.0F, 1.0F, 0.0F);
    }

    public void renderArmHoldingItem(float var1) {
        float var2 = 1.0F - (this.lastEquipProgress + (this.equipProgress - this.lastEquipProgress) * var1);
        ClientPlayerEntity var3 = this.client.player;
        float var4 = var3.getHandSwingProgress(var1);
        float var5 = var3.prevPitch + (var3.pitch - var3.prevPitch) * var1;
        float var6 = var3.prevYaw + (var3.yaw - var3.prevYaw) * var1;
        this.rotate(var5, var6);
        this.applyPlayerLighting(var3);
        this.applyPlayerRotation(var3, var1);
        GlStateManager.enableRescaleNormal();
        GlStateManager.pushMatrix();
        if (this.mainHand != null) {
            if (this.mainHand.getItem() == Items.FILLED_MAP) {
                this.renderMap(var3, var5, var2, var4);
            } else if (var3.getItemUseTicks() > 0) {
                UseAction var7 = this.mainHand.getUseAction();
                switch (var7) {
                    case NONE:
                        this.applyEquipAndSwingOffset(var2, 0.0F);
                        break;
                    case EAT:
                    case DRINK:
                        this.applyEatOrDrinkTransformation(var3, var1);
                        this.applyEquipAndSwingOffset(var2, 0.0F);
                        break;
                    case BLOCK:
                        this.applyEquipAndSwingOffset(var2, 0.0F);
                        this.applySwordBlockTransformation();
                        break;
                    case BOW:
                        this.applyEquipAndSwingOffset(var2, 0.0F);
                        this.applyBowTransformation(var1, var3);
                }
            } else {
                this.translateSwingProgress(var4);
                this.applyEquipAndSwingOffset(var2, var4);
            }

            this.method_9872(var3, this.mainHand, class_2464.FIRST_PERSON);
        } else if (!var3.isInvisible()) {
            this.renderArm(var3, var2, var4);
        }

        GlStateManager.popMatrix();
        GlStateManager.disableRescaleNormal();
        DiffuseLighting.disable();
    }

    public void renderOverlays(float var1) {
        GlStateManager.disableAlphaTest();
        if (this.client.player.isInsideWall()) {
            BlockState var2 = this.client.world.getBlockState(new BlockPos(this.client.player));
            ClientPlayerEntity var3 = this.client.player;

            for (int var4 = 0; var4 < 8; var4++) {
                double var5 = var3.x + ((var4 >> 0) % 2 - 0.5F) * var3.width * 0.8F;
                double var7 = var3.y + ((var4 >> 1) % 2 - 0.5F) * 0.1F;
                double var9 = var3.z + ((var4 >> 2) % 2 - 0.5F) * var3.width * 0.8F;
                BlockPos var11 = new BlockPos(var5, var7 + var3.getEyeHeight(), var9);
                BlockState var12 = this.client.world.getBlockState(var11);
                if (var12.getBlock().isLeafBlock()) {
                    var2 = var12;
                }
            }

            if (var2.getBlock().getBlockType() != -1) {
                this.renderInWallOverlay(var1, this.client.getBlockRenderManager().getModels().getParticleSprite(var2));
            }
        }

        if (!this.client.player.isSpectator()) {
            if (this.client.player.isSubmergedIn(Material.WATER)) {
                this.renderUnderwaterOverlay(var1);
            }

            if (this.client.player.isOnFire()) {
                this.renderFireOverlay(var1);
            }
        }

        GlStateManager.enableAlphaTest();
    }

    private void renderInWallOverlay(float var1, Sprite var2) {
        this.client.getTextureManager().bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
        Tessellator var3 = Tessellator.getInstance();
        BufferBuilder var4 = var3.getBuffer();
        float var5 = 0.1F;
        GlStateManager.color(var5, var5, var5, 0.5F);
        GlStateManager.pushMatrix();
        float var6 = -1.0F;
        float var7 = 1.0F;
        float var8 = -1.0F;
        float var9 = 1.0F;
        float var10 = -0.5F;
        float var11 = var2.getMinU();
        float var12 = var2.getMaxU();
        float var13 = var2.getMinV();
        float var14 = var2.getMaxV();
        var4.method_21806();
        var4.method_9728(var6, var8, var10, var12, var14);
        var4.method_9728(var7, var8, var10, var11, var14);
        var4.method_9728(var7, var9, var10, var11, var13);
        var4.method_9728(var6, var9, var10, var12, var13);
        var3.method_9927();
        GlStateManager.popMatrix();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void renderUnderwaterOverlay(float var1) {
        this.client.getTextureManager().bindTexture(UNDERWATER_TEXTURE);
        Tessellator var2 = Tessellator.getInstance();
        BufferBuilder var3 = var2.getBuffer();
        float var4 = this.client.player.getBrightnessAtEyes(var1);
        GlStateManager.color(var4, var4, var4, 0.5F);
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(770, 771, 1, 0);
        GlStateManager.pushMatrix();
        float var5 = 4.0F;
        float var6 = -1.0F;
        float var7 = 1.0F;
        float var8 = -1.0F;
        float var9 = 1.0F;
        float var10 = -0.5F;
        float var11 = -this.client.player.yaw / 64.0F;
        float var12 = this.client.player.pitch / 64.0F;
        var3.method_21806();
        var3.method_9728(var6, var8, var10, var5 + var11, var5 + var12);
        var3.method_9728(var7, var8, var10, 0.0F + var11, var5 + var12);
        var3.method_9728(var7, var9, var10, 0.0F + var11, 0.0F + var12);
        var3.method_9728(var6, var9, var10, var5 + var11, 0.0F + var12);
        var2.method_9927();
        GlStateManager.popMatrix();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableBlend();
    }

    private void renderFireOverlay(float var1) {
        Tessellator var2 = Tessellator.getInstance();
        BufferBuilder var3 = var2.getBuffer();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 0.9F);
        GlStateManager.depthFunc(519);
        GlStateManager.depthMask(false);
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(770, 771, 1, 0);
        float var4 = 1.0F;

        for (int var5 = 0; var5 < 2; var5++) {
            GlStateManager.pushMatrix();
            Sprite var6 = this.client.getSpriteAtlasTexture().getSprite("minecraft:blocks/fire_layer_1");
            this.client.getTextureManager().bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
            float var7 = var6.getMinU();
            float var8 = var6.getMaxU();
            float var9 = var6.getMinV();
            float var10 = var6.getMaxV();
            float var11 = (0.0F - var4) / 2.0F;
            float var12 = var11 + var4;
            float var13 = 0.0F - var4 / 2.0F;
            float var14 = var13 + var4;
            float var15 = -0.5F;
            GlStateManager.translate(-(var5 * 2 - 1) * 0.24F, -0.3F, 0.0F);
            GlStateManager.rotate((var5 * 2 - 1) * 10.0F, 0.0F, 1.0F, 0.0F);
            var3.method_21806();
            var3.method_9728(var11, var13, var15, var8, var10);
            var3.method_9728(var12, var13, var15, var7, var10);
            var3.method_9728(var12, var14, var15, var7, var9);
            var3.method_9728(var11, var14, var15, var8, var9);
            var2.method_9927();
            GlStateManager.popMatrix();
        }

        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableBlend();
        GlStateManager.depthMask(true);
        GlStateManager.depthFunc(515);
    }

    public void updateHeldItems() {
        this.lastEquipProgress = this.equipProgress;
        ClientPlayerEntity var1 = this.client.player;
        ItemStack var2 = var1.inventory.getMainHandStack();
        boolean var3 = false;
        if (this.mainHand != null && var2 != null) {
            if (!this.mainHand.equalsAllClient(var2)) {
                var3 = true;
            }
        } else if (this.mainHand == null && var2 == null) {
            var3 = false;
        } else {
            var3 = true;
        }

        float var4 = 0.4F;
        float var5 = var3 ? 0.0F : 1.0F;
        float var6 = MathHelper.clamp(var5 - this.equipProgress, -var4, var4);
        this.equipProgress += var6;
        if (this.equipProgress < 0.1F) {
            this.mainHand = var2;
            this.selectedSlot = var1.inventory.selectedSlot;
        }
    }

    public void resetEquipProgress() {
        this.equipProgress = 0.0F;
    }

    public void resetEquipProgress2() {
        this.equipProgress = 0.0F;
    }
}

