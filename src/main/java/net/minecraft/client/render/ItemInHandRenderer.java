package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.client.render.entity.PlayerRenderer;
import net.minecraft.client.render.model.block.ModelTransformations__Type;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.UseAction;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.map.SavedMapData;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ItemInHandRenderer {
    private static final Identifier MAP_BACKGROUND_LOCATION = new Identifier("textures/map/map_background.png");
    private static final Identifier UNDERWATER_LOCATION = new Identifier("textures/misc/underwater.png");
    private final Minecraft minecraft;
    private ItemStack itemInHand;
    private float handHeight;
    private float lastHandHeight;
    private final EntityRenderDispatcher dispatcher;
    private final ItemRenderer renderer;
    private int selectedSlot = -1;

    public ItemInHandRenderer(Minecraft var1) {
        this.minecraft = var1;
        this.dispatcher = var1.getEntityRenderDispatcher();
        this.renderer = var1.getItemRenderer();
    }

    public void render(LivingEntity var1, ItemStack var2, ModelTransformations__Type var3) {
        if (var2 != null) {
            Item var4 = var2.getItem();
            Block var5 = Block.byItem(var4);
            GL11.glPushMatrix();
            if (!this.renderer.isGui3d(var2)) {
                if (var4.shouldRotate()) {
                    GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
                }

                GL11.glTranslatef(0.0F, -0.3F, 0.0F);
                GL11.glScalef(1.5F, 1.5F, 1.5F);
                GL11.glRotatef(50.0F, 0.0F, 1.0F, 0.0F);
                GL11.glRotatef(335.0F, 0.0F, 0.0F, 1.0F);
                GL11.glRotatef(0.0F, 1.0F, 0.0F, 0.0F);
                GL11.glTranslatef(-0.9375F, -0.0625F, 0.0F);
                GL11.glTranslatef(0.5F, 0.5F, 0.25F);
                GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
                GL11.glTranslatef(0.0F, 0.0F, 0.28125F);
            } else {
                GL11.glScalef(2.0F, 2.0F, 2.0F);
                if (this.isTranslucent(var5)) {
                    GlStateManager.depthMask(false);
                }
            }

            this.renderer.renderItemInHand(var2, var1, var3);
            if (this.isTranslucent(var5)) {
                GlStateManager.depthMask(true);
            }

            GL11.glPopMatrix();
        }
    }

    private boolean isTranslucent(Block var1) {
        return var1 != null && var1.getRenderLayer() == BlockLayer.TRANSLUCENT;
    }

    private void rotate(float var1, float var2) {
        GL11.glPushMatrix();
        GL11.glRotatef(var1, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(var2, 0.0F, 1.0F, 0.0F);
        Lighting.turnOn();
        GL11.glPopMatrix();
    }

    private void setHandLightColor(ClientPlayerEntity var1) {
        int var2 = this.minecraft.world.getLightColor(new BlockPos(var1), 0);
        float var3 = var2 & 65535;
        float var4 = var2 >> 16;
        GLX.multiTexCoord2f(GLX.GL_TEXTURE1, var3, var4);
    }

    private void applyHandSway(LocalClientPlayerEntity var1, float var2) {
        float var3 = var1.lastEasedPitch + (var1.easedPitch - var1.lastEasedPitch) * var2;
        float var4 = var1.lastEasedYaw + (var1.easedYaw - var1.lastEasedYaw) * var2;
        GL11.glRotatef((var1.pitch - var3) * 0.1F, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef((var1.yaw - var4) * 0.1F, 0.0F, 1.0F, 0.0F);
    }

    private float getMapPitch(float var1) {
        float var2 = 1.0F - var1 / 45.0F + 0.1F;
        var2 = MathHelper.clamp(var2, 0.0F, 1.0F);
        return -MathHelper.cos(var2 * (float) Math.PI) * 0.5F + 0.5F;
    }

    private void renderRightArm(PlayerRenderer var1) {
        GL11.glPushMatrix();
        GL11.glRotatef(54.0F, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(64.0F, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(-62.0F, 0.0F, 0.0F, 1.0F);
        GL11.glTranslatef(0.25F, -0.85F, 0.75F);
        var1.renderRightHand(this.minecraft.player);
        GL11.glPopMatrix();
    }

    private void renderLeftArm(PlayerRenderer var1) {
        GL11.glPushMatrix();
        GL11.glRotatef(92.0F, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(45.0F, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(41.0F, 0.0F, 0.0F, 1.0F);
        GL11.glTranslatef(-0.3F, -1.1F, 0.45F);
        var1.renderPlayerLeftHandModel(this.minecraft.player);
        GL11.glPopMatrix();
    }

    private void renderArms(ClientPlayerEntity var1) {
        this.minecraft.getTextureManager().bind(var1.getSkinTextureLocation());
        EntityRenderer var2 = this.dispatcher.getRenderer(this.minecraft.player);
        PlayerRenderer var3 = (PlayerRenderer)var2;
        this.renderRightArm(var3);
        this.renderLeftArm(var3);
    }

    private void renderMap(ClientPlayerEntity var1, float var2, float var3, float var4) {
        float var5 = -0.4F * MathHelper.sin(MathHelper.sqrt(var4) * (float) Math.PI);
        float var6 = 0.2F * MathHelper.sin(MathHelper.sqrt(var4) * (float) Math.PI * 2.0F);
        float var7 = -0.2F * MathHelper.sin(var4 * (float) Math.PI);
        GL11.glTranslatef(var5, var6, var7);
        float var8 = this.getMapPitch(var2);
        GL11.glTranslatef(0.0F, 0.04F, -0.72F);
        GL11.glTranslatef(0.0F, var3 * -1.2F, 0.0F);
        GL11.glTranslatef(0.0F, var8 * -0.5F, 0.0F);
        GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(var8 * -85.0F, 0.0F, 0.0F, 1.0F);
        GL11.glRotatef(0.0F, 1.0F, 0.0F, 0.0F);
        this.renderArms(var1);
        float var9 = MathHelper.sin(var4 * var4 * (float) Math.PI);
        float var10 = MathHelper.sin(MathHelper.sqrt(var4) * (float) Math.PI);
        GL11.glRotatef(var9 * -20.0F, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(var10 * -20.0F, 0.0F, 0.0F, 1.0F);
        GL11.glRotatef(var10 * -80.0F, 1.0F, 0.0F, 0.0F);
        GL11.glScalef(0.38F, 0.38F, 0.38F);
        GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
        GL11.glRotatef(0.0F, 1.0F, 0.0F, 0.0F);
        GL11.glTranslatef(-1.0F, -1.0F, 0.0F);
        GL11.glScalef(0.015625F, 0.015625F, 0.015625F);
        this.minecraft.getTextureManager().bind(MAP_BACKGROUND_LOCATION);
        Tesselator var11 = Tesselator.getInstance();
        GL11.glNormal3f(0.0F, 0.0F, -1.0F);
        var11.begin();
        var11.vertex(-7.0, 135.0, 0.0, 0.0, 1.0);
        var11.vertex(135.0, 135.0, 0.0, 1.0, 1.0);
        var11.vertex(135.0, -7.0, 0.0, 1.0, 0.0);
        var11.vertex(-7.0, -7.0, 0.0, 0.0, 0.0);
        var11.end();
        SavedMapData var12 = Items.FILLED_MAP.getSavedMapData(this.itemInHand, this.minecraft.world);
        if (var12 != null) {
            this.minecraft.gameRenderer.getMapRenderer().draw(var12, false);
        }
    }

    private void renderHand(ClientPlayerEntity var1, float var2, float var3) {
        float var4 = -0.3F * MathHelper.sin(MathHelper.sqrt(var3) * (float) Math.PI);
        float var5 = 0.4F * MathHelper.sin(MathHelper.sqrt(var3) * (float) Math.PI * 2.0F);
        float var6 = -0.4F * MathHelper.sin(var3 * (float) Math.PI);
        GL11.glTranslatef(var4, var5, var6);
        GL11.glTranslatef(0.64000005F, -0.6F, -0.71999997F);
        GL11.glTranslatef(0.0F, var2 * -0.6F, 0.0F);
        GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
        float var7 = MathHelper.sin(var3 * var3 * (float) Math.PI);
        float var8 = MathHelper.sin(MathHelper.sqrt(var3) * (float) Math.PI);
        GL11.glRotatef(var8 * 70.0F, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(var7 * -20.0F, 0.0F, 0.0F, 1.0F);
        this.minecraft.getTextureManager().bind(var1.getSkinTextureLocation());
        GL11.glTranslatef(-1.0F, 3.6F, 3.5F);
        GL11.glRotatef(120.0F, 0.0F, 0.0F, 1.0F);
        GL11.glRotatef(200.0F, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(-135.0F, 0.0F, 1.0F, 0.0F);
        GL11.glScalef(1.0F, 1.0F, 1.0F);
        GL11.glTranslatef(5.6F, 0.0F, 0.0F);
        EntityRenderer var9 = this.dispatcher.getRenderer(this.minecraft.player);
        PlayerRenderer var10 = (PlayerRenderer)var9;
        var10.renderRightHand(this.minecraft.player);
    }

    private void applyArmSwing(float var1) {
        float var2 = -0.4F * MathHelper.sin(MathHelper.sqrt(var1) * (float) Math.PI);
        float var3 = 0.2F * MathHelper.sin(MathHelper.sqrt(var1) * (float) Math.PI * 2.0F);
        float var4 = -0.2F * MathHelper.sin(var1 * (float) Math.PI);
        GL11.glTranslatef(var2, var3, var4);
    }

    private void applyConsuming(ClientPlayerEntity var1, float var2) {
        float var3 = var1.getItemUseTimer() - var2 + 1.0F;
        float var4 = var3 / this.itemInHand.getUseDuration();
        float var5 = MathHelper.abs(MathHelper.cos(var3 / 4.0F * (float) Math.PI) * 0.1F);
        if (var4 >= 0.8F) {
            var5 = 0.0F;
        }

        GL11.glTranslatef(0.0F, var5, 0.0F);
        float var6 = 1.0F - (float)Math.pow(var4, 27.0);
        GL11.glTranslatef(var6 * 0.6F, var6 * -0.5F, var6 * 0.0F);
        GL11.glRotatef(var6 * 90.0F, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(var6 * 10.0F, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(var6 * 30.0F, 0.0F, 0.0F, 1.0F);
    }

    private void applyFirstPersonTransform(float var1, float var2) {
        GL11.glTranslatef(0.56F, -0.52F, -0.71999997F);
        GL11.glTranslatef(0.0F, var1 * -0.6F, 0.0F);
        GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
        float var3 = MathHelper.sin(var2 * var2 * (float) Math.PI);
        float var4 = MathHelper.sin(MathHelper.sqrt(var2) * (float) Math.PI);
        GL11.glRotatef(var3 * -20.0F, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(var4 * -20.0F, 0.0F, 0.0F, 1.0F);
        GL11.glRotatef(var4 * -80.0F, 1.0F, 0.0F, 0.0F);
        GL11.glScalef(0.4F, 0.4F, 0.4F);
    }

    private void applyBowNocking(float var1, ClientPlayerEntity var2) {
        GL11.glRotatef(-18.0F, 0.0F, 0.0F, 1.0F);
        GL11.glRotatef(-12.0F, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(-8.0F, 1.0F, 0.0F, 0.0F);
        GL11.glTranslatef(-0.9F, 0.2F, 0.0F);
        float var3 = this.itemInHand.getUseDuration() - (var2.getItemUseTimer() - var1 + 1.0F);
        float var4 = var3 / 20.0F;
        var4 = (var4 * var4 + var4 * 2.0F) / 3.0F;
        if (var4 > 1.0F) {
            var4 = 1.0F;
        }

        if (var4 > 0.1F) {
            float var5 = MathHelper.sin((var3 - 0.1F) * 1.3F);
            float var6 = var4 - 0.1F;
            float var7 = var5 * var6;
            GL11.glTranslatef(var7 * 0.0F, var7 * 0.01F, var7 * 0.0F);
        }

        GL11.glTranslatef(var4 * 0.0F, var4 * 0.0F, var4 * 0.1F);
        GL11.glScalef(1.0F, 1.0F, 1.0F + var4 * 0.2F);
    }

    private void applySwordBlocking() {
        GL11.glTranslatef(-0.5F, 0.2F, 0.0F);
        GL11.glRotatef(30.0F, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(-80.0F, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(60.0F, 0.0F, 1.0F, 0.0F);
    }

    public void renderInFirstPerson(float var1) {
        float var2 = 1.0F - (this.lastHandHeight + (this.handHeight - this.lastHandHeight) * var1);
        LocalClientPlayerEntity var3 = this.minecraft.player;
        float var4 = var3.getAttackAnimationProgress(var1);
        float var5 = var3.lastPitch + (var3.pitch - var3.lastPitch) * var1;
        float var6 = var3.lastYaw + (var3.yaw - var3.lastYaw) * var1;
        this.rotate(var5, var6);
        this.setHandLightColor(var3);
        this.applyHandSway(var3, var1);
        GlStateManager.enableRescaleNormal();
        GL11.glPushMatrix();
        if (this.itemInHand != null) {
            if (this.itemInHand.getItem() == Items.FILLED_MAP) {
                this.renderMap(var3, var5, var2, var4);
            } else if (var3.getItemUseTimer() > 0) {
                UseAction var7 = this.itemInHand.getUseAction();
                switch (var7) {
                    case NONE:
                        this.applyFirstPersonTransform(var2, 0.0F);
                        break;
                    case EAT:
                    case DRINK:
                        this.applyConsuming(var3, var1);
                        this.applyFirstPersonTransform(var2, 0.0F);
                        break;
                    case BLOCK:
                        this.applyFirstPersonTransform(var2, 0.0F);
                        this.applySwordBlocking();
                        break;
                    case BOW:
                        this.applyFirstPersonTransform(var2, 0.0F);
                        this.applyBowNocking(var1, var3);
                }
            } else {
                this.applyArmSwing(var4);
                this.applyFirstPersonTransform(var2, var4);
            }

            this.render(var3, this.itemInHand, ModelTransformations__Type.FIRST_PERSON);
        } else if (!var3.isInvisible()) {
            this.renderHand(var3, var2, var4);
        }

        GL11.glPopMatrix();
        GlStateManager.disableRescaleNormal();
        Lighting.turnOff();
    }

    public void renderScreenEffects(float var1) {
        GlStateManager.disableAlphaTest();
        if (this.minecraft.player.isInWall()) {
            Block var2 = this.minecraft.world.getBlockState(new BlockPos(this.minecraft.player)).getBlock();
            int var3 = 0;
            LocalClientPlayerEntity var4 = this.minecraft.player;

            for (int var5 = 0; var5 < 8; var5++) {
                double var6 = var4.x + ((var5 >> 0) % 2 - 0.5F) * var4.width * 0.8F;
                double var8 = var4.y + ((var5 >> 1) % 2 - 0.5F) * 0.1F;
                double var10 = var4.z + ((var5 >> 2) % 2 - 0.5F) * var4.width * 0.8F;
                BlockPos var12 = new BlockPos(var6, var8 + var4.getEyeHeight(), var10);
                Block var13 = this.minecraft.world.getBlockState(var12).getBlock();
                if (var13.isViewBlocking()) {
                    var2 = var13;
                    var3 = this.minecraft.world.getBlockMetadata(var12);
                }
            }

            if (var2.getRenderType() != -1) {
                this.renderInWallEffect(var1, this.minecraft.getBlockRenderDispatcher().getModelShaper().getParticleIcon(var2, var3));
            }
        }

        if (!this.minecraft.player.isSpectator()) {
            if (this.minecraft.player.isSubmergedIn(Material.WATER)) {
                this.renderInWaterEffect(var1);
            }

            if (this.minecraft.player.isOnFire()) {
                this.renderOnFireEffect(var1);
            }
        }

        GlStateManager.enableAlphaTest();
    }

    private void renderInWallEffect(float var1, TextureAtlasSprite var2) {
        this.minecraft.getTextureManager().bind(TextureAtlas.BLOCKS_LOCATION);
        Tesselator var3 = Tesselator.getInstance();
        float var4 = 0.1F;
        GL11.glColor4f(var4, var4, var4, 0.5F);
        GL11.glPushMatrix();
        float var5 = -1.0F;
        float var6 = 1.0F;
        float var7 = -1.0F;
        float var8 = 1.0F;
        float var9 = -0.5F;
        float var10 = var2.getUMin();
        float var11 = var2.getUMax();
        float var12 = var2.getVMin();
        float var13 = var2.getVMax();
        var3.begin();
        var3.vertex(var5, var7, var9, var11, var13);
        var3.vertex(var6, var7, var9, var10, var13);
        var3.vertex(var6, var8, var9, var10, var12);
        var3.vertex(var5, var8, var9, var11, var12);
        var3.end();
        GL11.glPopMatrix();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void renderInWaterEffect(float var1) {
        this.minecraft.getTextureManager().bind(UNDERWATER_LOCATION);
        Tesselator var2 = Tesselator.getInstance();
        float var3 = this.minecraft.player.getBrightness(var1);
        GL11.glColor4f(var3, var3, var3, 0.5F);
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(770, 771, 1, 0);
        GL11.glPushMatrix();
        float var4 = 4.0F;
        float var5 = -1.0F;
        float var6 = 1.0F;
        float var7 = -1.0F;
        float var8 = 1.0F;
        float var9 = -0.5F;
        float var10 = -this.minecraft.player.yaw / 64.0F;
        float var11 = this.minecraft.player.pitch / 64.0F;
        var2.begin();
        var2.vertex(var5, var7, var9, var4 + var10, var4 + var11);
        var2.vertex(var6, var7, var9, 0.0F + var10, var4 + var11);
        var2.vertex(var6, var8, var9, 0.0F + var10, 0.0F + var11);
        var2.vertex(var5, var8, var9, var4 + var10, 0.0F + var11);
        var2.end();
        GL11.glPopMatrix();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableBlend();
    }

    private void renderOnFireEffect(float var1) {
        Tesselator var2 = Tesselator.getInstance();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.9F);
        GlStateManager.depthFunc(519);
        GlStateManager.depthMask(false);
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(770, 771, 1, 0);
        float var3 = 1.0F;

        for (int var4 = 0; var4 < 2; var4++) {
            GL11.glPushMatrix();
            TextureAtlasSprite var5 = this.minecraft.getBlocksAtlas().getSprite("minecraft:blocks/fire_layer_1");
            this.minecraft.getTextureManager().bind(TextureAtlas.BLOCKS_LOCATION);
            float var6 = var5.getUMin();
            float var7 = var5.getUMax();
            float var8 = var5.getVMin();
            float var9 = var5.getVMax();
            float var10 = (0.0F - var3) / 2.0F;
            float var11 = var10 + var3;
            float var12 = 0.0F - var3 / 2.0F;
            float var13 = var12 + var3;
            float var14 = -0.5F;
            GL11.glTranslatef(-(var4 * 2 - 1) * 0.24F, -0.3F, 0.0F);
            GL11.glRotatef((var4 * 2 - 1) * 10.0F, 0.0F, 1.0F, 0.0F);
            var2.begin();
            var2.vertex(var10, var12, var14, var7, var9);
            var2.vertex(var11, var12, var14, var6, var9);
            var2.vertex(var11, var13, var14, var6, var8);
            var2.vertex(var10, var13, var14, var7, var8);
            var2.end();
            GL11.glPopMatrix();
        }

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableBlend();
        GlStateManager.depthMask(true);
        GlStateManager.depthFunc(515);
    }

    public void tick() {
        this.lastHandHeight = this.handHeight;
        LocalClientPlayerEntity var1 = this.minecraft.player;
        ItemStack var2 = var1.inventory.getSelectedItem();
        boolean var3 = false;
        if (this.itemInHand != null && var2 != null) {
            if (!this.itemInHand.isEqualForHoldAnimation(var2)) {
                var3 = true;
            }
        } else if (this.itemInHand == null && var2 == null) {
            var3 = false;
        } else {
            var3 = true;
        }

        float var4 = 0.4F;
        float var5 = var3 ? 0.0F : 1.0F;
        float var6 = MathHelper.clamp(var5 - this.handHeight, -var4, var4);
        this.handHeight += var6;
        if (this.handHeight < 0.1F) {
            this.itemInHand = var2;
            this.selectedSlot = var1.inventory.selectedSlot;
        }
    }

    public void onBlockUsed() {
        this.handHeight = 0.0F;
    }

    public void onItemUsed() {
        this.handHeight = 0.0F;
    }
}

