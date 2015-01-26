package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.client.render.entity.PlayerRenderer;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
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

    public ItemInHandRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
        this.dispatcher = minecraft.getEntityRenderDispatcher();
        this.renderer = minecraft.getItemRenderer();
    }

    public void render(LivingEntity livingEntity, ItemStack itemStack, ModelTransformations.Type type) {
        if (itemStack != null) {
            Item item = itemStack.getItem();
            Block block = Block.byItem(item);
            GlStateManager.pushMatrix();
            if (this.renderer.isGui3d(itemStack)) {
                GlStateManager.scalef(2.0F, 2.0F, 2.0F);
                if (this.isTranslucent(block)) {
                    GlStateManager.depthMask(false);
                }
            }

            this.renderer.renderItemInHand(itemStack, livingEntity, type);
            if (this.isTranslucent(block)) {
                GlStateManager.depthMask(true);
            }

            GlStateManager.popMatrix();
        }
    }

    private boolean isTranslucent(Block block) {
        return block != null && block.getRenderLayer() == BlockLayer.TRANSLUCENT;
    }

    private void rotate(float f, float g) {
        GlStateManager.pushMatrix();
        GlStateManager.rotatef(f, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotatef(g, 0.0F, 1.0F, 0.0F);
        Lighting.turnOn();
        GlStateManager.popMatrix();
    }

    private void setHandLightColor(ClientPlayerEntity clientPlayerEntity) {
        int i = this.minecraft
            .world
            .getLightColor(new BlockPos(clientPlayerEntity.x, clientPlayerEntity.y + clientPlayerEntity.getEyeHeight(), clientPlayerEntity.z), 0);
        float f = i & 65535;
        float g = i >> 16;
        GLX.multiTexCoord2f(GLX.GL_TEXTURE1, f, g);
    }

    private void applyHandSway(LocalClientPlayerEntity localClientPlayerEntity, float f) {
        float g = localClientPlayerEntity.lastEasedPitch + (localClientPlayerEntity.easedPitch - localClientPlayerEntity.lastEasedPitch) * f;
        float h = localClientPlayerEntity.lastEasedYaw + (localClientPlayerEntity.easedYaw - localClientPlayerEntity.lastEasedYaw) * f;
        GlStateManager.rotatef((localClientPlayerEntity.pitch - g) * 0.1F, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotatef((localClientPlayerEntity.yaw - h) * 0.1F, 0.0F, 1.0F, 0.0F);
    }

    private float getMapPitch(float f) {
        float g = 1.0F - f / 45.0F + 0.1F;
        g = MathHelper.clamp(g, 0.0F, 1.0F);
        return -MathHelper.cos(g * (float) Math.PI) * 0.5F + 0.5F;
    }

    private void renderRightArm(PlayerRenderer playerRenderer) {
        GlStateManager.pushMatrix();
        GlStateManager.rotatef(54.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef(64.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotatef(-62.0F, 0.0F, 0.0F, 1.0F);
        GlStateManager.translatef(0.25F, -0.85F, 0.75F);
        playerRenderer.renderRightHand(this.minecraft.player);
        GlStateManager.popMatrix();
    }

    private void renderLeftArm(PlayerRenderer playerRenderer) {
        GlStateManager.pushMatrix();
        GlStateManager.rotatef(92.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef(45.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotatef(41.0F, 0.0F, 0.0F, 1.0F);
        GlStateManager.translatef(-0.3F, -1.1F, 0.45F);
        playerRenderer.renderPlayerLeftHandModel(this.minecraft.player);
        GlStateManager.popMatrix();
    }

    private void renderArms(ClientPlayerEntity clientPlayerEntity) {
        this.minecraft.getTextureManager().bind(clientPlayerEntity.getSkinTextureLocation());
        EntityRenderer<ClientPlayerEntity> entityRenderer = this.dispatcher.getRenderer(this.minecraft.player);
        PlayerRenderer playerRenderer = (PlayerRenderer)entityRenderer;
        if (!clientPlayerEntity.isInvisible()) {
            GlStateManager.disableCull();
            this.renderRightArm(playerRenderer);
            this.renderLeftArm(playerRenderer);
            GlStateManager.enableCull();
        }
    }

    private void renderMap(ClientPlayerEntity clientPlayerEntity, float f, float g, float h) {
        float i = -0.4F * MathHelper.sin(MathHelper.sqrt(h) * (float) Math.PI);
        float j = 0.2F * MathHelper.sin(MathHelper.sqrt(h) * (float) Math.PI * 2.0F);
        float k = -0.2F * MathHelper.sin(h * (float) Math.PI);
        GlStateManager.translatef(i, j, k);
        float l = this.getMapPitch(f);
        GlStateManager.translatef(0.0F, 0.04F, -0.72F);
        GlStateManager.translatef(0.0F, g * -1.2F, 0.0F);
        GlStateManager.translatef(0.0F, l * -0.5F, 0.0F);
        GlStateManager.rotatef(90.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef(l * -85.0F, 0.0F, 0.0F, 1.0F);
        GlStateManager.rotatef(0.0F, 1.0F, 0.0F, 0.0F);
        this.renderArms(clientPlayerEntity);
        float m = MathHelper.sin(h * h * (float) Math.PI);
        float n = MathHelper.sin(MathHelper.sqrt(h) * (float) Math.PI);
        GlStateManager.rotatef(m * -20.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef(n * -20.0F, 0.0F, 0.0F, 1.0F);
        GlStateManager.rotatef(n * -80.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.scalef(0.38F, 0.38F, 0.38F);
        GlStateManager.rotatef(90.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef(180.0F, 0.0F, 0.0F, 1.0F);
        GlStateManager.rotatef(0.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.translatef(-1.0F, -1.0F, 0.0F);
        GlStateManager.scalef(0.015625F, 0.015625F, 0.015625F);
        this.minecraft.getTextureManager().bind(MAP_BACKGROUND_LOCATION);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();
        GL11.glNormal3f(0.0F, 0.0F, -1.0F);
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
        bufferBuilder.vertex(-7.0, 135.0, 0.0).texture(0.0, 1.0).nextVertex();
        bufferBuilder.vertex(135.0, 135.0, 0.0).texture(1.0, 1.0).nextVertex();
        bufferBuilder.vertex(135.0, -7.0, 0.0).texture(1.0, 0.0).nextVertex();
        bufferBuilder.vertex(-7.0, -7.0, 0.0).texture(0.0, 0.0).nextVertex();
        tesselator.end();
        SavedMapData savedMapData = Items.FILLED_MAP.getSavedMapData(this.itemInHand, this.minecraft.world);
        if (savedMapData != null) {
            this.minecraft.gameRenderer.getMapRenderer().draw(savedMapData, false);
        }
    }

    private void renderHand(ClientPlayerEntity clientPlayerEntity, float f, float g) {
        float h = -0.3F * MathHelper.sin(MathHelper.sqrt(g) * (float) Math.PI);
        float i = 0.4F * MathHelper.sin(MathHelper.sqrt(g) * (float) Math.PI * 2.0F);
        float j = -0.4F * MathHelper.sin(g * (float) Math.PI);
        GlStateManager.translatef(h, i, j);
        GlStateManager.translatef(0.64000005F, -0.6F, -0.71999997F);
        GlStateManager.translatef(0.0F, f * -0.6F, 0.0F);
        GlStateManager.rotatef(45.0F, 0.0F, 1.0F, 0.0F);
        float k = MathHelper.sin(g * g * (float) Math.PI);
        float l = MathHelper.sin(MathHelper.sqrt(g) * (float) Math.PI);
        GlStateManager.rotatef(l * 70.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef(k * -20.0F, 0.0F, 0.0F, 1.0F);
        this.minecraft.getTextureManager().bind(clientPlayerEntity.getSkinTextureLocation());
        GlStateManager.translatef(-1.0F, 3.6F, 3.5F);
        GlStateManager.rotatef(120.0F, 0.0F, 0.0F, 1.0F);
        GlStateManager.rotatef(200.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotatef(-135.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.scalef(1.0F, 1.0F, 1.0F);
        GlStateManager.translatef(5.6F, 0.0F, 0.0F);
        EntityRenderer<ClientPlayerEntity> entityRenderer = this.dispatcher.getRenderer(this.minecraft.player);
        GlStateManager.disableCull();
        PlayerRenderer playerRenderer = (PlayerRenderer)entityRenderer;
        playerRenderer.renderRightHand(this.minecraft.player);
        GlStateManager.enableCull();
    }

    private void applyArmSwing(float f) {
        float g = -0.4F * MathHelper.sin(MathHelper.sqrt(f) * (float) Math.PI);
        float h = 0.2F * MathHelper.sin(MathHelper.sqrt(f) * (float) Math.PI * 2.0F);
        float i = -0.2F * MathHelper.sin(f * (float) Math.PI);
        GlStateManager.translatef(g, h, i);
    }

    private void applyConsuming(ClientPlayerEntity clientPlayerEntity, float f) {
        float g = clientPlayerEntity.getItemUseTimer() - f + 1.0F;
        float h = g / this.itemInHand.getUseDuration();
        float i = MathHelper.abs(MathHelper.cos(g / 4.0F * (float) Math.PI) * 0.1F);
        if (h >= 0.8F) {
            i = 0.0F;
        }

        GlStateManager.translatef(0.0F, i, 0.0F);
        float j = 1.0F - (float)Math.pow(h, 27.0);
        GlStateManager.translatef(j * 0.6F, j * -0.5F, j * 0.0F);
        GlStateManager.rotatef(j * 90.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef(j * 10.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotatef(j * 30.0F, 0.0F, 0.0F, 1.0F);
    }

    private void applyFirstPersonTransform(float f, float g) {
        GlStateManager.translatef(0.56F, -0.52F, -0.71999997F);
        GlStateManager.translatef(0.0F, f * -0.6F, 0.0F);
        GlStateManager.rotatef(45.0F, 0.0F, 1.0F, 0.0F);
        float h = MathHelper.sin(g * g * (float) Math.PI);
        float i = MathHelper.sin(MathHelper.sqrt(g) * (float) Math.PI);
        GlStateManager.rotatef(h * -20.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef(i * -20.0F, 0.0F, 0.0F, 1.0F);
        GlStateManager.rotatef(i * -80.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.scalef(0.4F, 0.4F, 0.4F);
    }

    private void applyBowNocking(float f, ClientPlayerEntity clientPlayerEntity) {
        GlStateManager.rotatef(-18.0F, 0.0F, 0.0F, 1.0F);
        GlStateManager.rotatef(-12.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef(-8.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.translatef(-0.9F, 0.2F, 0.0F);
        float g = this.itemInHand.getUseDuration() - (clientPlayerEntity.getItemUseTimer() - f + 1.0F);
        float h = g / 20.0F;
        h = (h * h + h * 2.0F) / 3.0F;
        if (h > 1.0F) {
            h = 1.0F;
        }

        if (h > 0.1F) {
            float i = MathHelper.sin((g - 0.1F) * 1.3F);
            float j = h - 0.1F;
            float k = i * j;
            GlStateManager.translatef(k * 0.0F, k * 0.01F, k * 0.0F);
        }

        GlStateManager.translatef(h * 0.0F, h * 0.0F, h * 0.1F);
        GlStateManager.scalef(1.0F, 1.0F, 1.0F + h * 0.2F);
    }

    private void applySwordBlocking() {
        GlStateManager.translatef(-0.5F, 0.2F, 0.0F);
        GlStateManager.rotatef(30.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef(-80.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotatef(60.0F, 0.0F, 1.0F, 0.0F);
    }

    public void renderInFirstPerson(float f) {
        float g = 1.0F - (this.lastHandHeight + (this.handHeight - this.lastHandHeight) * f);
        ClientPlayerEntity clientPlayerEntity = this.minecraft.player;
        float h = clientPlayerEntity.getAttackAnimationProgress(f);
        float i = clientPlayerEntity.lastPitch + (clientPlayerEntity.pitch - clientPlayerEntity.lastPitch) * f;
        float j = clientPlayerEntity.lastYaw + (clientPlayerEntity.yaw - clientPlayerEntity.lastYaw) * f;
        this.rotate(i, j);
        this.setHandLightColor(clientPlayerEntity);
        this.applyHandSway((LocalClientPlayerEntity)clientPlayerEntity, f);
        GlStateManager.enableRescaleNormal();
        GlStateManager.pushMatrix();
        if (this.itemInHand != null) {
            if (this.itemInHand.getItem() == Items.FILLED_MAP) {
                this.renderMap(clientPlayerEntity, i, g, h);
            } else if (clientPlayerEntity.getItemUseTimer() > 0) {
                UseAction useAction = this.itemInHand.getUseAction();
                switch (useAction) {
                    case NONE:
                        this.applyFirstPersonTransform(g, 0.0F);
                        break;
                    case EAT:
                    case DRINK:
                        this.applyConsuming(clientPlayerEntity, f);
                        this.applyFirstPersonTransform(g, 0.0F);
                        break;
                    case BLOCK:
                        this.applyFirstPersonTransform(g, 0.0F);
                        this.applySwordBlocking();
                        break;
                    case BOW:
                        this.applyFirstPersonTransform(g, 0.0F);
                        this.applyBowNocking(f, clientPlayerEntity);
                }
            } else {
                this.applyArmSwing(h);
                this.applyFirstPersonTransform(g, h);
            }

            this.render(clientPlayerEntity, this.itemInHand, ModelTransformations.Type.FIRST_PERSON);
        } else if (!clientPlayerEntity.isInvisible()) {
            this.renderHand(clientPlayerEntity, g, h);
        }

        GlStateManager.popMatrix();
        GlStateManager.disableRescaleNormal();
        Lighting.turnOff();
    }

    public void renderScreenEffects(float f) {
        GlStateManager.disableAlphaTest();
        if (this.minecraft.player.isInWall()) {
            BlockState blockState = this.minecraft.world.getBlockState(new BlockPos(this.minecraft.player));
            PlayerEntity playerEntity = this.minecraft.player;

            for (int i = 0; i < 8; i++) {
                double d = playerEntity.x + ((i >> 0) % 2 - 0.5F) * playerEntity.width * 0.8F;
                double e = playerEntity.y + ((i >> 1) % 2 - 0.5F) * 0.1F;
                double g = playerEntity.z + ((i >> 2) % 2 - 0.5F) * playerEntity.width * 0.8F;
                BlockPos blockPos = new BlockPos(d, e + playerEntity.getEyeHeight(), g);
                BlockState blockState2 = this.minecraft.world.getBlockState(blockPos);
                if (blockState2.getBlock().isViewBlocking()) {
                    blockState = blockState2;
                }
            }

            if (blockState.getBlock().getRenderType() != -1) {
                this.renderInWallEffect(f, this.minecraft.getBlockRenderDispatcher().getModelShaper().getParticleIcon(blockState));
            }
        }

        if (!this.minecraft.player.isSpectator()) {
            if (this.minecraft.player.isSubmergedIn(Material.WATER)) {
                this.renderInWaterEffect(f);
            }

            if (this.minecraft.player.isOnFire()) {
                this.renderOnFireEffect(f);
            }
        }

        GlStateManager.enableAlphaTest();
    }

    private void renderInWallEffect(float f, TextureAtlasSprite textureAtlasSprite) {
        this.minecraft.getTextureManager().bind(TextureAtlas.BLOCKS_LOCATION);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();
        float g = 0.1F;
        GlStateManager.color4f(0.1F, 0.1F, 0.1F, 0.5F);
        GlStateManager.pushMatrix();
        float h = -1.0F;
        float i = 1.0F;
        float j = -1.0F;
        float k = 1.0F;
        float l = -0.5F;
        float m = textureAtlasSprite.getUMin();
        float n = textureAtlasSprite.getUMax();
        float o = textureAtlasSprite.getVMin();
        float p = textureAtlasSprite.getVMax();
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
        bufferBuilder.vertex(-1.0, -1.0, -0.5).texture(n, p).nextVertex();
        bufferBuilder.vertex(1.0, -1.0, -0.5).texture(m, p).nextVertex();
        bufferBuilder.vertex(1.0, 1.0, -0.5).texture(m, o).nextVertex();
        bufferBuilder.vertex(-1.0, 1.0, -0.5).texture(n, o).nextVertex();
        tesselator.end();
        GlStateManager.popMatrix();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void renderInWaterEffect(float f) {
        this.minecraft.getTextureManager().bind(UNDERWATER_LOCATION);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();
        float g = this.minecraft.player.getBrightness(f);
        GlStateManager.color4f(g, g, g, 0.5F);
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(770, 771, 1, 0);
        GlStateManager.pushMatrix();
        float h = 4.0F;
        float i = -1.0F;
        float j = 1.0F;
        float k = -1.0F;
        float l = 1.0F;
        float m = -0.5F;
        float n = -this.minecraft.player.yaw / 64.0F;
        float o = this.minecraft.player.pitch / 64.0F;
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
        bufferBuilder.vertex(-1.0, -1.0, -0.5).texture(4.0F + n, 4.0F + o).nextVertex();
        bufferBuilder.vertex(1.0, -1.0, -0.5).texture(0.0F + n, 4.0F + o).nextVertex();
        bufferBuilder.vertex(1.0, 1.0, -0.5).texture(0.0F + n, 0.0F + o).nextVertex();
        bufferBuilder.vertex(-1.0, 1.0, -0.5).texture(4.0F + n, 0.0F + o).nextVertex();
        tesselator.end();
        GlStateManager.popMatrix();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableBlend();
    }

    private void renderOnFireEffect(float f) {
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 0.9F);
        GlStateManager.depthFunc(519);
        GlStateManager.depthMask(false);
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(770, 771, 1, 0);
        float g = 1.0F;

        for (int i = 0; i < 2; i++) {
            GlStateManager.pushMatrix();
            TextureAtlasSprite textureAtlasSprite = this.minecraft.getBlocksAtlas().getSprite("minecraft:blocks/fire_layer_1");
            this.minecraft.getTextureManager().bind(TextureAtlas.BLOCKS_LOCATION);
            float h = textureAtlasSprite.getUMin();
            float j = textureAtlasSprite.getUMax();
            float k = textureAtlasSprite.getVMin();
            float l = textureAtlasSprite.getVMax();
            float m = (0.0F - g) / 2.0F;
            float n = m + g;
            float o = 0.0F - g / 2.0F;
            float p = o + g;
            float q = -0.5F;
            GlStateManager.translatef(-(i * 2 - 1) * 0.24F, -0.3F, 0.0F);
            GlStateManager.rotatef((i * 2 - 1) * 10.0F, 0.0F, 1.0F, 0.0F);
            bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
            bufferBuilder.vertex(m, o, q).texture(j, l).nextVertex();
            bufferBuilder.vertex(n, o, q).texture(h, l).nextVertex();
            bufferBuilder.vertex(n, p, q).texture(h, k).nextVertex();
            bufferBuilder.vertex(m, p, q).texture(j, k).nextVertex();
            tesselator.end();
            GlStateManager.popMatrix();
        }

        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableBlend();
        GlStateManager.depthMask(true);
        GlStateManager.depthFunc(515);
    }

    public void tick() {
        this.lastHandHeight = this.handHeight;
        PlayerEntity playerEntity = this.minecraft.player;
        ItemStack itemStack = playerEntity.inventory.getSelectedItem();
        boolean bl = false;
        if (this.itemInHand != null && itemStack != null) {
            if (!this.itemInHand.isEqualForHoldAnimation(itemStack)) {
                bl = true;
            }
        } else if (this.itemInHand == null && itemStack == null) {
            bl = false;
        } else {
            bl = true;
        }

        float f = 0.4F;
        float g = bl ? 0.0F : 1.0F;
        float h = MathHelper.clamp(g - this.handHeight, -f, f);
        this.handHeight += h;
        if (this.handHeight < 0.1F) {
            this.itemInHand = itemStack;
            this.selectedSlot = playerEntity.inventory.selectedSlot;
        }
    }

    public void onBlockUsed() {
        this.handHeight = 0.0F;
    }

    public void onItemUsed() {
        this.handHeight = 0.0F;
    }
}

