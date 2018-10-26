package net.minecraft.client.render;

import com.google.common.base.MoreObjects;
import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.client.render.entity.PlayerRenderer;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.renderer.system.GLX;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.client.resource.model.ModelBakery;
import net.minecraft.entity.living.Arm;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.resource.Identifier;
import net.minecraft.tag.FluidTags;
import net.minecraft.unmapped.C_83676245;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.map.SavedMapData;

@Environment(EnvType.CLIENT)
public class ItemInHandRenderer {
    private static final Identifier MAP_BACKGROUND_LOCATION = new Identifier("textures/map/map_background.png");
    private static final Identifier UNDERWATER_LOCATION = new Identifier("textures/misc/underwater.png");
    private final Minecraft minecraft;
    private ItemStack itemInMainHand = ItemStack.EMPTY;
    private ItemStack itemInOffHand = ItemStack.EMPTY;
    private float mainHandHeight;
    private float lastMainHandHeight;
    private float offHandHeight;
    private float lastOffHandHeight;
    private final EntityRenderDispatcher dispatcher;
    private final ItemRenderer renderer;

    public ItemInHandRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
        this.dispatcher = minecraft.getEntityRenderDispatcher();
        this.renderer = minecraft.getItemRenderer();
    }

    public void render(LivingEntity livingEntity, ItemStack itemStack, ModelTransformations.Type type) {
        this.render(livingEntity, itemStack, type, false);
    }

    public void render(LivingEntity livingEntity, ItemStack itemStack, ModelTransformations.Type type, boolean bl) {
        if (!itemStack.isEmpty()) {
            Item item = itemStack.getItem();
            Block block = Block.byItem(item);
            GlStateManager.m_55305366();
            boolean bl2 = this.renderer.isGui3d(itemStack) && block.getRenderLayer() == BlockLayer.TRANSLUCENT;
            if (bl2) {
                GlStateManager.depthMask(false);
            }

            this.renderer.renderItemInHand(itemStack, livingEntity, type, bl);
            if (bl2) {
                GlStateManager.depthMask(true);
            }

            GlStateManager.m_23590488();
        }
    }

    private void rotate(float f, float g) {
        GlStateManager.m_55305366();
        GlStateManager.m_51248307(f, 1.0F, 0.0F, 0.0F);
        GlStateManager.m_51248307(g, 0.0F, 1.0F, 0.0F);
        Lighting.turnOn();
        GlStateManager.m_23590488();
    }

    private void setHandLightColor() {
        ClientPlayerEntity clientPlayerEntity = this.minecraft.player;
        int i = this.minecraft
            .world
            .getLightColor(new BlockPos(clientPlayerEntity.x, clientPlayerEntity.y + clientPlayerEntity.getEyeHeight(), clientPlayerEntity.z), 0);
        float f = i & 65535;
        float g = i >> 16;
        GLX.multiTexCoord2f(GLX.GL_TEXTURE1, f, g);
    }

    private void applyHandSway(float f) {
        LocalClientPlayerEntity localClientPlayerEntity = this.minecraft.player;
        float g = localClientPlayerEntity.lastEasedPitch + (localClientPlayerEntity.easedPitch - localClientPlayerEntity.lastEasedPitch) * f;
        float h = localClientPlayerEntity.lastEasedYaw + (localClientPlayerEntity.easedYaw - localClientPlayerEntity.lastEasedYaw) * f;
        GlStateManager.m_51248307((localClientPlayerEntity.pitch - g) * 0.1F, 1.0F, 0.0F, 0.0F);
        GlStateManager.m_51248307((localClientPlayerEntity.yaw - h) * 0.1F, 0.0F, 1.0F, 0.0F);
    }

    private float getMapPitch(float f) {
        float g = 1.0F - f / 45.0F + 0.1F;
        g = MathHelper.clamp(g, 0.0F, 1.0F);
        return -MathHelper.cos(g * (float) Math.PI) * 0.5F + 0.5F;
    }

    private void renderArms() {
        if (!this.minecraft.player.isInvisible()) {
            GlStateManager.disableCull();
            GlStateManager.m_55305366();
            GlStateManager.m_51248307(90.0F, 0.0F, 1.0F, 0.0F);
            this.renderArm(Arm.RIGHT);
            this.renderArm(Arm.LEFT);
            GlStateManager.m_23590488();
            GlStateManager.enableCull();
        }
    }

    private void renderArm(Arm arm) {
        this.minecraft.getTextureManager().bind(this.minecraft.player.getSkinTextureLocation());
        EntityRenderer<ClientPlayerEntity> entityRenderer = this.dispatcher.getRenderer(this.minecraft.player);
        PlayerRenderer playerRenderer = (PlayerRenderer)entityRenderer;
        GlStateManager.m_55305366();
        float f = arm == Arm.RIGHT ? 1.0F : -1.0F;
        GlStateManager.m_51248307(92.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.m_51248307(45.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.m_51248307(f * -41.0F, 0.0F, 0.0F, 1.0F);
        GlStateManager.m_36201038(f * 0.3F, -1.1F, 0.45F);
        if (arm == Arm.RIGHT) {
            playerRenderer.renderRightHand(this.minecraft.player);
        } else {
            playerRenderer.renderPlayerLeftHandModel(this.minecraft.player);
        }

        GlStateManager.m_23590488();
    }

    private void renderMapInFirstPerson(float f, Arm arm, float g, ItemStack itemStack) {
        float h = arm == Arm.RIGHT ? 1.0F : -1.0F;
        GlStateManager.m_36201038(h * 0.125F, -0.125F, 0.0F);
        if (!this.minecraft.player.isInvisible()) {
            GlStateManager.m_55305366();
            GlStateManager.m_51248307(h * 10.0F, 0.0F, 0.0F, 1.0F);
            this.renderHand(f, g, arm);
            GlStateManager.m_23590488();
        }

        GlStateManager.m_55305366();
        GlStateManager.m_36201038(h * 0.51F, -0.08F + f * -1.2F, -0.75F);
        float i = MathHelper.sqrt(g);
        float j = MathHelper.sin(i * (float) Math.PI);
        float k = -0.5F * j;
        float l = 0.4F * MathHelper.sin(i * (float) (Math.PI * 2));
        float m = -0.3F * MathHelper.sin(g * (float) Math.PI);
        GlStateManager.m_36201038(h * k, l - 0.3F * j, m);
        GlStateManager.m_51248307(j * -45.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.m_51248307(h * j * -30.0F, 0.0F, 1.0F, 0.0F);
        this.renderFilledMap(itemStack);
        GlStateManager.m_23590488();
    }

    private void renderMapInFirstPerson(float f, float g, float h) {
        float i = MathHelper.sqrt(h);
        float j = -0.2F * MathHelper.sin(h * (float) Math.PI);
        float k = -0.4F * MathHelper.sin(i * (float) Math.PI);
        GlStateManager.m_36201038(0.0F, -j / 2.0F, k);
        float l = this.getMapPitch(f);
        GlStateManager.m_36201038(0.0F, 0.04F + g * -1.2F + l * -0.5F, -0.72F);
        GlStateManager.m_51248307(l * -85.0F, 1.0F, 0.0F, 0.0F);
        this.renderArms();
        float m = MathHelper.sin(i * (float) Math.PI);
        GlStateManager.m_51248307(m * 20.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.m_77345436(2.0F, 2.0F, 2.0F);
        this.renderFilledMap(this.itemInMainHand);
    }

    private void renderFilledMap(ItemStack itemStack) {
        GlStateManager.m_51248307(180.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.m_51248307(180.0F, 0.0F, 0.0F, 1.0F);
        GlStateManager.m_77345436(0.38F, 0.38F, 0.38F);
        GlStateManager.disableLighting();
        this.minecraft.getTextureManager().bind(MAP_BACKGROUND_LOCATION);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();
        GlStateManager.m_36201038(-0.5F, -0.5F, 0.0F);
        GlStateManager.m_77345436(0.0078125F, 0.0078125F, 0.0078125F);
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
        bufferBuilder.vertex(-7.0, 135.0, 0.0).texture(0.0, 1.0).nextVertex();
        bufferBuilder.vertex(135.0, 135.0, 0.0).texture(1.0, 1.0).nextVertex();
        bufferBuilder.vertex(135.0, -7.0, 0.0).texture(1.0, 0.0).nextVertex();
        bufferBuilder.vertex(-7.0, -7.0, 0.0).texture(0.0, 0.0).nextVertex();
        tesselator.end();
        SavedMapData savedMapData = FilledMapItem.getSavedMapData(itemStack, this.minecraft.world);
        if (savedMapData != null) {
            this.minecraft.gameRenderer.getMapRenderer().draw(savedMapData, false);
        }

        GlStateManager.enableLighting();
    }

    private void renderHand(float f, float g, Arm arm) {
        boolean bl = arm != Arm.LEFT;
        float h = bl ? 1.0F : -1.0F;
        float i = MathHelper.sqrt(g);
        float j = -0.3F * MathHelper.sin(i * (float) Math.PI);
        float k = 0.4F * MathHelper.sin(i * (float) (Math.PI * 2));
        float l = -0.4F * MathHelper.sin(g * (float) Math.PI);
        GlStateManager.m_36201038(h * (j + 0.64000005F), k + -0.6F + f * -0.6F, l + -0.71999997F);
        GlStateManager.m_51248307(h * 45.0F, 0.0F, 1.0F, 0.0F);
        float m = MathHelper.sin(g * g * (float) Math.PI);
        float n = MathHelper.sin(i * (float) Math.PI);
        GlStateManager.m_51248307(h * n * 70.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.m_51248307(h * m * -20.0F, 0.0F, 0.0F, 1.0F);
        ClientPlayerEntity clientPlayerEntity = this.minecraft.player;
        this.minecraft.getTextureManager().bind(clientPlayerEntity.getSkinTextureLocation());
        GlStateManager.m_36201038(h * -1.0F, 3.6F, 3.5F);
        GlStateManager.m_51248307(h * 120.0F, 0.0F, 0.0F, 1.0F);
        GlStateManager.m_51248307(200.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.m_51248307(h * -135.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.m_36201038(h * 5.6F, 0.0F, 0.0F);
        PlayerRenderer playerRenderer = (PlayerRenderer)this.dispatcher.<ClientPlayerEntity>getRenderer(clientPlayerEntity);
        GlStateManager.disableCull();
        if (bl) {
            playerRenderer.renderRightHand(clientPlayerEntity);
        } else {
            playerRenderer.renderPlayerLeftHandModel(clientPlayerEntity);
        }

        GlStateManager.enableCull();
    }

    private void applyDrinkingTransform(float f, Arm arm, ItemStack itemStack) {
        float g = this.minecraft.player.getItemInUseDuration() - f + 1.0F;
        float h = g / itemStack.getUseDuration();
        if (h < 0.8F) {
            float i = MathHelper.abs(MathHelper.cos(g / 4.0F * (float) Math.PI) * 0.1F);
            GlStateManager.m_36201038(0.0F, i, 0.0F);
        }

        float j = 1.0F - (float)Math.pow(h, 27.0);
        int k = arm == Arm.RIGHT ? 1 : -1;
        GlStateManager.m_36201038(j * 0.6F * k, j * -0.5F, j * 0.0F);
        GlStateManager.m_51248307(k * j * 90.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.m_51248307(j * 10.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.m_51248307(k * j * 30.0F, 0.0F, 0.0F, 1.0F);
    }

    private void applyFirstPersonTransform(Arm arm, float f) {
        int i = arm == Arm.RIGHT ? 1 : -1;
        float g = MathHelper.sin(f * f * (float) Math.PI);
        GlStateManager.m_51248307(i * (45.0F + g * -20.0F), 0.0F, 1.0F, 0.0F);
        float h = MathHelper.sin(MathHelper.sqrt(f) * (float) Math.PI);
        GlStateManager.m_51248307(i * h * -20.0F, 0.0F, 0.0F, 1.0F);
        GlStateManager.m_51248307(h * -80.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.m_51248307(i * -45.0F, 0.0F, 1.0F, 0.0F);
    }

    private void setupArmState(Arm arm, float f) {
        int i = arm == Arm.RIGHT ? 1 : -1;
        GlStateManager.m_36201038(i * 0.56F, -0.52F + f * -0.6F, -0.72F);
    }

    public void renderInFirstPerson(float f) {
        ClientPlayerEntity clientPlayerEntity = this.minecraft.player;
        float g = clientPlayerEntity.getAttackAnimationProgress(f);
        InteractionHand interactionHand = MoreObjects.firstNonNull(clientPlayerEntity.swingingArm, InteractionHand.MAIN_HAND);
        float h = clientPlayerEntity.lastPitch + (clientPlayerEntity.pitch - clientPlayerEntity.lastPitch) * f;
        float i = clientPlayerEntity.lastYaw + (clientPlayerEntity.yaw - clientPlayerEntity.lastYaw) * f;
        boolean bl = true;
        boolean bl2 = true;
        if (clientPlayerEntity.isUsingItem()) {
            ItemStack itemStack = clientPlayerEntity.getItemInUse();
            if (itemStack.getItem() == Items.BOW || itemStack.getItem() == Items.CROSSBOW) {
                bl = clientPlayerEntity.getHandInUse() == InteractionHand.MAIN_HAND;
                bl2 = !bl;
            }
        } else {
            ItemStack itemStack2 = clientPlayerEntity.getItemInMainHand();
            ItemStack itemStack3 = clientPlayerEntity.getItemInOffHand();
            if (itemStack2.getItem() == Items.CROSSBOW && C_83676245.m_02860178(itemStack2)) {
                bl2 = !bl;
            }

            if (itemStack3.getItem() == Items.CROSSBOW && C_83676245.m_02860178(itemStack3)) {
                bl = !itemStack2.isEmpty();
                bl2 = !bl;
            }
        }

        this.rotate(h, i);
        this.setHandLightColor();
        this.applyHandSway(f);
        GlStateManager.enableRescaleNormal();
        if (bl) {
            float j = interactionHand == InteractionHand.MAIN_HAND ? g : 0.0F;
            float k = 1.0F - (this.lastMainHandHeight + (this.mainHandHeight - this.lastMainHandHeight) * f);
            this.renderHandInFirstPerson(clientPlayerEntity, f, h, InteractionHand.MAIN_HAND, j, this.itemInMainHand, k);
        }

        if (bl2) {
            float l = interactionHand == InteractionHand.OFF_HAND ? g : 0.0F;
            float m = 1.0F - (this.lastOffHandHeight + (this.offHandHeight - this.lastOffHandHeight) * f);
            this.renderHandInFirstPerson(clientPlayerEntity, f, h, InteractionHand.OFF_HAND, l, this.itemInOffHand, m);
        }

        GlStateManager.disableRescaleNormal();
        Lighting.turnOff();
    }

    public void renderHandInFirstPerson(
        ClientPlayerEntity clientPlayerEntity, float f, float g, InteractionHand interactionHand, float h, ItemStack itemStack, float i
    ) {
        boolean bl = interactionHand == InteractionHand.MAIN_HAND;
        Arm arm = bl ? clientPlayerEntity.getMainArm() : clientPlayerEntity.getMainArm().opposite();
        GlStateManager.m_55305366();
        if (itemStack.isEmpty()) {
            if (bl && !clientPlayerEntity.isInvisible()) {
                this.renderHand(i, h, arm);
            }
        } else if (itemStack.getItem() == Items.FILLED_MAP) {
            if (bl && this.itemInOffHand.isEmpty()) {
                this.renderMapInFirstPerson(g, i, h);
            } else {
                this.renderMapInFirstPerson(i, arm, h, itemStack);
            }
        } else if (itemStack.getItem() == Items.CROSSBOW) {
            if (!clientPlayerEntity.isInvisible()) {
                boolean bl2 = C_83676245.m_02860178(itemStack);
                boolean bl3 = arm == Arm.RIGHT;
                int j = bl3 ? 1 : -1;
                if (clientPlayerEntity.isUsingItem() && clientPlayerEntity.getItemInUseDuration() > 0 && clientPlayerEntity.getHandInUse() == interactionHand) {
                    this.setupArmState(arm, i);
                    GlStateManager.m_36201038(j * -0.4785682F, -0.094387F, 0.05731531F);
                    GlStateManager.m_51248307(-11.935F, 1.0F, 0.0F, 0.0F);
                    GlStateManager.m_51248307(j * 65.3F, 0.0F, 1.0F, 0.0F);
                    GlStateManager.m_51248307(j * -9.785F, 0.0F, 0.0F, 1.0F);
                    float k = itemStack.getUseDuration() - (this.minecraft.player.getItemInUseDuration() - f + 1.0F);
                    float l = k / C_83676245.m_22569727(itemStack);
                    if (l > 1.0F) {
                        l = 1.0F;
                    }

                    if (l > 0.1F) {
                        float m = MathHelper.sin((k - 0.1F) * 1.3F);
                        float n = l - 0.1F;
                        float o = m * n;
                        GlStateManager.m_36201038(o * 0.0F, o * 0.004F, o * 0.0F);
                    }

                    GlStateManager.m_36201038(l * 0.0F, l * 0.0F, l * 0.04F);
                    GlStateManager.m_77345436(1.0F, 1.0F, 1.0F + l * 0.2F);
                    GlStateManager.m_51248307(j * 45.0F, 0.0F, -1.0F, 0.0F);
                } else {
                    float p = -0.4F * MathHelper.sin(MathHelper.sqrt(h) * (float) Math.PI);
                    float q = 0.2F * MathHelper.sin(MathHelper.sqrt(h) * (float) (Math.PI * 2));
                    float r = -0.2F * MathHelper.sin(h * (float) Math.PI);
                    GlStateManager.m_36201038(j * p, q, r);
                    this.setupArmState(arm, i);
                    this.applyFirstPersonTransform(arm, h);
                    if (bl2 && h < 0.001F) {
                        GlStateManager.m_36201038(j * -0.641864F, 0.0F, 0.0F);
                        GlStateManager.m_51248307(j * 10.0F, 0.0F, 1.0F, 0.0F);
                    }
                }

                this.render(
                    clientPlayerEntity,
                    itemStack,
                    bl3 ? ModelTransformations.Type.FIRST_PERSON_RIGHT_HAND : ModelTransformations.Type.FIRST_PERSON_LEFT_HAND,
                    !bl3
                );
            }
        } else {
            boolean bl4 = arm == Arm.RIGHT;
            if (clientPlayerEntity.isUsingItem() && clientPlayerEntity.getItemInUseDuration() > 0 && clientPlayerEntity.getHandInUse() == interactionHand) {
                int s = bl4 ? 1 : -1;
                switch (itemStack.getUseAction()) {
                    case NONE:
                        this.setupArmState(arm, i);
                        break;
                    case EAT:
                    case DRINK:
                        this.applyDrinkingTransform(f, arm, itemStack);
                        this.setupArmState(arm, i);
                        break;
                    case BLOCK:
                        this.setupArmState(arm, i);
                        break;
                    case BOW:
                        this.setupArmState(arm, i);
                        GlStateManager.m_36201038(s * -0.2785682F, 0.18344387F, 0.15731531F);
                        GlStateManager.m_51248307(-13.935F, 1.0F, 0.0F, 0.0F);
                        GlStateManager.m_51248307(s * 35.3F, 0.0F, 1.0F, 0.0F);
                        GlStateManager.m_51248307(s * -9.785F, 0.0F, 0.0F, 1.0F);
                        float t = itemStack.getUseDuration() - (this.minecraft.player.getItemInUseDuration() - f + 1.0F);
                        float u = t / 20.0F;
                        u = (u * u + u * 2.0F) / 3.0F;
                        if (u > 1.0F) {
                            u = 1.0F;
                        }

                        if (u > 0.1F) {
                            float v = MathHelper.sin((t - 0.1F) * 1.3F);
                            float w = u - 0.1F;
                            float x = v * w;
                            GlStateManager.m_36201038(x * 0.0F, x * 0.004F, x * 0.0F);
                        }

                        GlStateManager.m_36201038(u * 0.0F, u * 0.0F, u * 0.04F);
                        GlStateManager.m_77345436(1.0F, 1.0F, 1.0F + u * 0.2F);
                        GlStateManager.m_51248307(s * 45.0F, 0.0F, -1.0F, 0.0F);
                        break;
                    case SPEAR:
                        this.setupArmState(arm, i);
                        GlStateManager.m_36201038(s * -0.5F, 0.7F, 0.1F);
                        GlStateManager.m_51248307(-55.0F, 1.0F, 0.0F, 0.0F);
                        GlStateManager.m_51248307(s * 35.3F, 0.0F, 1.0F, 0.0F);
                        GlStateManager.m_51248307(s * -9.785F, 0.0F, 0.0F, 1.0F);
                        float y = itemStack.getUseDuration() - (this.minecraft.player.getItemInUseDuration() - f + 1.0F);
                        float z = y / 10.0F;
                        if (z > 1.0F) {
                            z = 1.0F;
                        }

                        if (z > 0.1F) {
                            float ab = MathHelper.sin((y - 0.1F) * 1.3F);
                            float bb = z - 0.1F;
                            float cb = ab * bb;
                            GlStateManager.m_36201038(cb * 0.0F, cb * 0.004F, cb * 0.0F);
                        }

                        GlStateManager.m_36201038(0.0F, 0.0F, z * 0.2F);
                        GlStateManager.m_77345436(1.0F, 1.0F, 1.0F + z * 0.2F);
                        GlStateManager.m_51248307(s * 45.0F, 0.0F, -1.0F, 0.0F);
                }
            } else if (clientPlayerEntity.isDoingSpinAttack()) {
                this.setupArmState(arm, i);
                int db = bl4 ? 1 : -1;
                GlStateManager.m_36201038(db * -0.4F, 0.8F, 0.3F);
                GlStateManager.m_51248307(db * 65.0F, 0.0F, 1.0F, 0.0F);
                GlStateManager.m_51248307(db * -85.0F, 0.0F, 0.0F, 1.0F);
            } else {
                float eb = -0.4F * MathHelper.sin(MathHelper.sqrt(h) * (float) Math.PI);
                float fb = 0.2F * MathHelper.sin(MathHelper.sqrt(h) * (float) (Math.PI * 2));
                float gb = -0.2F * MathHelper.sin(h * (float) Math.PI);
                int hb = bl4 ? 1 : -1;
                GlStateManager.m_36201038(hb * eb, fb, gb);
                this.setupArmState(arm, i);
                this.applyFirstPersonTransform(arm, h);
            }

            this.render(
                clientPlayerEntity, itemStack, bl4 ? ModelTransformations.Type.FIRST_PERSON_RIGHT_HAND : ModelTransformations.Type.FIRST_PERSON_LEFT_HAND, !bl4
            );
        }

        GlStateManager.m_23590488();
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
                if (blockState2.isViewBlocking()) {
                    blockState = blockState2;
                }
            }

            if (blockState.getRenderType() != RenderType.INVISIBLE) {
                this.renderInWallEffect(this.minecraft.getBlockRenderDispatcher().getModelShaper().getParticleIcon(blockState));
            }
        }

        if (!this.minecraft.player.isSpectator()) {
            if (this.minecraft.player.isSubmergedIn(FluidTags.WATER)) {
                this.renderInWaterEffect(f);
            }

            if (this.minecraft.player.isOnFire()) {
                this.renderOnFireEffect();
            }
        }

        GlStateManager.enableAlphaTest();
    }

    private void renderInWallEffect(TextureAtlasSprite textureAtlasSprite) {
        this.minecraft.getTextureManager().bind(TextureAtlas.BLOCKS_LOCATION);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();
        float f = 0.1F;
        GlStateManager.m_64365553(0.1F, 0.1F, 0.1F, 0.5F);
        GlStateManager.m_55305366();
        float g = -1.0F;
        float h = 1.0F;
        float i = -1.0F;
        float j = 1.0F;
        float k = -0.5F;
        float l = textureAtlasSprite.getUMin();
        float m = textureAtlasSprite.getUMax();
        float n = textureAtlasSprite.getVMin();
        float o = textureAtlasSprite.getVMax();
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
        bufferBuilder.vertex(-1.0, -1.0, -0.5).texture(m, o).nextVertex();
        bufferBuilder.vertex(1.0, -1.0, -0.5).texture(l, o).nextVertex();
        bufferBuilder.vertex(1.0, 1.0, -0.5).texture(l, n).nextVertex();
        bufferBuilder.vertex(-1.0, 1.0, -0.5).texture(m, n).nextVertex();
        tesselator.end();
        GlStateManager.m_23590488();
        GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void renderInWaterEffect(float f) {
        this.minecraft.getTextureManager().bind(UNDERWATER_LOCATION);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();
        float g = this.minecraft.player.getBrightness();
        GlStateManager.m_64365553(g, g, g, 0.1F);
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.m_55305366();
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
        GlStateManager.m_23590488();
        GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableBlend();
    }

    private void renderOnFireEffect() {
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();
        GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 0.9F);
        GlStateManager.depthFunc(519);
        GlStateManager.depthMask(false);
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        float f = 1.0F;

        for (int i = 0; i < 2; i++) {
            GlStateManager.m_55305366();
            TextureAtlasSprite textureAtlasSprite = this.minecraft.getBlocksAtlas().getSprite(ModelBakery.FIRE_1_LOCATION);
            this.minecraft.getTextureManager().bind(TextureAtlas.BLOCKS_LOCATION);
            float g = textureAtlasSprite.getUMin();
            float h = textureAtlasSprite.getUMax();
            float j = textureAtlasSprite.getVMin();
            float k = textureAtlasSprite.getVMax();
            float l = -0.5F;
            float m = 0.5F;
            float n = -0.5F;
            float o = 0.5F;
            float p = -0.5F;
            GlStateManager.m_36201038(-(i * 2 - 1) * 0.24F, -0.3F, 0.0F);
            GlStateManager.m_51248307((i * 2 - 1) * 10.0F, 0.0F, 1.0F, 0.0F);
            bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
            bufferBuilder.vertex(-0.5, -0.5, -0.5).texture(h, k).nextVertex();
            bufferBuilder.vertex(0.5, -0.5, -0.5).texture(g, k).nextVertex();
            bufferBuilder.vertex(0.5, 0.5, -0.5).texture(g, j).nextVertex();
            bufferBuilder.vertex(-0.5, 0.5, -0.5).texture(h, j).nextVertex();
            tesselator.end();
            GlStateManager.m_23590488();
        }

        GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableBlend();
        GlStateManager.depthMask(true);
        GlStateManager.depthFunc(515);
    }

    public void tick() {
        this.lastMainHandHeight = this.mainHandHeight;
        this.lastOffHandHeight = this.offHandHeight;
        LocalClientPlayerEntity localClientPlayerEntity = this.minecraft.player;
        ItemStack itemStack = localClientPlayerEntity.getItemInMainHand();
        ItemStack itemStack2 = localClientPlayerEntity.getItemInOffHand();
        if (localClientPlayerEntity.isRowing()) {
            this.mainHandHeight = MathHelper.clamp(this.mainHandHeight - 0.4F, 0.0F, 1.0F);
            this.offHandHeight = MathHelper.clamp(this.offHandHeight - 0.4F, 0.0F, 1.0F);
        } else {
            float f = localClientPlayerEntity.setAttackSpeed(1.0F);
            this.mainHandHeight = this.mainHandHeight
                + MathHelper.clamp((Objects.equals(this.itemInMainHand, itemStack) ? f * f * f : 0.0F) - this.mainHandHeight, -0.4F, 0.4F);
            this.offHandHeight = this.offHandHeight
                + MathHelper.clamp((Objects.equals(this.itemInOffHand, itemStack2) ? 1 : 0) - this.offHandHeight, -0.4F, 0.4F);
        }

        if (this.mainHandHeight < 0.1F) {
            this.itemInMainHand = itemStack;
        }

        if (this.offHandHeight < 0.1F) {
            this.itemInOffHand = itemStack2;
        }
    }

    public void onItemUsed(InteractionHand interactionHand) {
        if (interactionHand == InteractionHand.MAIN_HAND) {
            this.mainHandHeight = 0.0F;
        } else {
            this.offHandHeight = 0.0F;
        }
    }
}

