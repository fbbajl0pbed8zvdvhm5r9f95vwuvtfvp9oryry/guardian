package net.minecraft.client.renderer;

import com.google.common.base.MoreObjects;
import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.BlockLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

@Environment(EnvType.CLIENT)
public class ItemInHandRenderer {
    private static final ResourceLocation MAP_BACKGROUND_LOCATION = new ResourceLocation("textures/map/map_background.png");
    private static final ResourceLocation UNDERWATER_LOCATION = new ResourceLocation("textures/misc/underwater.png");
    private final Minecraft minecraft;
    private ItemStack mainHandItem;
    private ItemStack offHandItem;
    private float mainHandHeight;
    private float oMainHandHeight;
    private float offHandHeight;
    private float oOffHandHeight;
    private final EntityRenderDispatcher entityRenderDispatcher;
    private final ItemRenderer itemRenderer;

    public ItemInHandRenderer(Minecraft minecraft) {
        this.mainHandItem = ItemStack.EMPTY;
        this.offHandItem = ItemStack.EMPTY;
        this.minecraft = minecraft;
        this.entityRenderDispatcher = minecraft.getEntityRenderDispatcher();
        this.itemRenderer = minecraft.getItemRenderer();
    }

    public void renderItem(LivingEntity livingEntity, ItemStack itemStack, ItemTransforms.TransformType transformType) {
        this.renderItem(livingEntity, itemStack, transformType, false);
    }

    public void renderItem(LivingEntity livingEntity, ItemStack itemStack, ItemTransforms.TransformType transformType, boolean bl) {
        if (!itemStack.isEmpty()) {
            Item item = itemStack.getItem();
            Block block = Block.byItem(item);
            GlStateManager.pushMatrix();
            boolean bl2 = this.itemRenderer.isGui3d(itemStack) && block.getRenderLayer() == BlockLayer.TRANSLUCENT;
            if (bl2) {
                GlStateManager.depthMask(false);
            }

            this.itemRenderer.renderWithMobState(itemStack, livingEntity, transformType, bl);
            if (bl2) {
                GlStateManager.depthMask(true);
            }

            GlStateManager.popMatrix();
        }
    }

    private void enableLight(float f, float g) {
        GlStateManager.pushMatrix();
        GlStateManager.rotatef(f, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotatef(g, 0.0F, 1.0F, 0.0F);
        Lighting.turnOn();
        GlStateManager.popMatrix();
    }

    private void setLightValue() {
        AbstractClientPlayer abstractClientPlayer = this.minecraft.player;
        int i = this.minecraft.level.getLightColor(new BlockPos(abstractClientPlayer.x, abstractClientPlayer.y + (double)abstractClientPlayer.getEyeHeight(), abstractClientPlayer.z), 0);
        float f = (float)(i & '\uffff');
        float g = (float)(i >> 16);
        GLX.glMultiTexCoord2f(GLX.GL_TEXTURE1, f, g);
    }

    private void setPlayerBob(float f) {
        LocalPlayer localPlayer = this.minecraft.player;
        float g = Mth.lerp(f, localPlayer.xBobO, localPlayer.xBob);
        float h = Mth.lerp(f, localPlayer.yBobO, localPlayer.yBob);
        GlStateManager.rotatef((localPlayer.getViewXRot(f) - g) * 0.1F, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotatef((localPlayer.getViewYRot(f) - h) * 0.1F, 0.0F, 1.0F, 0.0F);
    }

    private float calculateMapTilt(float f) {
        float g = 1.0F - f / 45.0F + 0.1F;
        g = Mth.clamp(g, 0.0F, 1.0F);
        g = -Mth.cos(g * 3.1415927F) * 0.5F + 0.5F;
        return g;
    }

    private void renderMapHands() {
        if (!this.minecraft.player.isInvisible()) {
            GlStateManager.disableCull();
            GlStateManager.pushMatrix();
            GlStateManager.rotatef(90.0F, 0.0F, 1.0F, 0.0F);
            this.renderMapHand(HumanoidArm.RIGHT);
            this.renderMapHand(HumanoidArm.LEFT);
            GlStateManager.popMatrix();
            GlStateManager.enableCull();
        }
    }

    private void renderMapHand(HumanoidArm humanoidArm) {
        this.minecraft.getTextureManager().bind(this.minecraft.player.getSkinTextureLocation());
        EntityRenderer<AbstractClientPlayer> entityRenderer = this.entityRenderDispatcher.getRenderer((Entity)this.minecraft.player);
        PlayerRenderer playerRenderer = (PlayerRenderer)entityRenderer;
        GlStateManager.pushMatrix();
        float f = humanoidArm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
        GlStateManager.rotatef(92.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef(45.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotatef(f * -41.0F, 0.0F, 0.0F, 1.0F);
        GlStateManager.translatef(f * 0.3F, -1.1F, 0.45F);
        if (humanoidArm == HumanoidArm.RIGHT) {
            playerRenderer.renderRightHand(this.minecraft.player);
        } else {
            playerRenderer.renderLeftHand(this.minecraft.player);
        }

        GlStateManager.popMatrix();
    }

    private void renderOneHandedMap(float f, HumanoidArm humanoidArm, float g, ItemStack itemStack) {
        float h = humanoidArm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
        GlStateManager.translatef(h * 0.125F, -0.125F, 0.0F);
        if (!this.minecraft.player.isInvisible()) {
            GlStateManager.pushMatrix();
            GlStateManager.rotatef(h * 10.0F, 0.0F, 0.0F, 1.0F);
            this.renderPlayerArm(f, g, humanoidArm);
            GlStateManager.popMatrix();
        }

        GlStateManager.pushMatrix();
        GlStateManager.translatef(h * 0.51F, -0.08F + f * -1.2F, -0.75F);
        float i = Mth.sqrt(g);
        float j = Mth.sin(i * 3.1415927F);
        float k = -0.5F * j;
        float l = 0.4F * Mth.sin(i * 6.2831855F);
        float m = -0.3F * Mth.sin(g * 3.1415927F);
        GlStateManager.translatef(h * k, l - 0.3F * j, m);
        GlStateManager.rotatef(j * -45.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotatef(h * j * -30.0F, 0.0F, 1.0F, 0.0F);
        this.renderMap(itemStack);
        GlStateManager.popMatrix();
    }

    private void renderTwoHandedMap(float f, float g, float h) {
        float i = Mth.sqrt(h);
        float j = -0.2F * Mth.sin(h * 3.1415927F);
        float k = -0.4F * Mth.sin(i * 3.1415927F);
        GlStateManager.translatef(0.0F, -j / 2.0F, k);
        float l = this.calculateMapTilt(f);
        GlStateManager.translatef(0.0F, 0.04F + g * -1.2F + l * -0.5F, -0.72F);
        GlStateManager.rotatef(l * -85.0F, 1.0F, 0.0F, 0.0F);
        this.renderMapHands();
        float m = Mth.sin(i * 3.1415927F);
        GlStateManager.rotatef(m * 20.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.scalef(2.0F, 2.0F, 2.0F);
        this.renderMap(this.mainHandItem);
    }

    private void renderMap(ItemStack itemStack) {
        GlStateManager.rotatef(180.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef(180.0F, 0.0F, 0.0F, 1.0F);
        GlStateManager.scalef(0.38F, 0.38F, 0.38F);
        GlStateManager.disableLighting();
        this.minecraft.getTextureManager().bind(MAP_BACKGROUND_LOCATION);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();
        GlStateManager.translatef(-0.5F, -0.5F, 0.0F);
        GlStateManager.scalef(0.0078125F, 0.0078125F, 0.0078125F);
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
        bufferBuilder.vertex(-7.0, 135.0, 0.0).uv(0.0, 1.0).endVertex();
        bufferBuilder.vertex(135.0, 135.0, 0.0).uv(1.0, 1.0).endVertex();
        bufferBuilder.vertex(135.0, -7.0, 0.0).uv(1.0, 0.0).endVertex();
        bufferBuilder.vertex(-7.0, -7.0, 0.0).uv(0.0, 0.0).endVertex();
        tesselator.end();
        MapItemSavedData mapItemSavedData = MapItem.getOrCreateSavedData(itemStack, this.minecraft.level);
        if (mapItemSavedData != null) {
            this.minecraft.gameRenderer.getMapRenderer().render(mapItemSavedData, false);
        }

        GlStateManager.enableLighting();
    }

    private void renderPlayerArm(float f, float g, HumanoidArm humanoidArm) {
        boolean bl = humanoidArm != HumanoidArm.LEFT;
        float h = bl ? 1.0F : -1.0F;
        float i = Mth.sqrt(g);
        float j = -0.3F * Mth.sin(i * 3.1415927F);
        float k = 0.4F * Mth.sin(i * 6.2831855F);
        float l = -0.4F * Mth.sin(g * 3.1415927F);
        GlStateManager.translatef(h * (j + 0.64000005F), k + -0.6F + f * -0.6F, l + -0.71999997F);
        GlStateManager.rotatef(h * 45.0F, 0.0F, 1.0F, 0.0F);
        float m = Mth.sin(g * g * 3.1415927F);
        float n = Mth.sin(i * 3.1415927F);
        GlStateManager.rotatef(h * n * 70.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef(h * m * -20.0F, 0.0F, 0.0F, 1.0F);
        AbstractClientPlayer abstractClientPlayer = this.minecraft.player;
        this.minecraft.getTextureManager().bind(abstractClientPlayer.getSkinTextureLocation());
        GlStateManager.translatef(h * -1.0F, 3.6F, 3.5F);
        GlStateManager.rotatef(h * 120.0F, 0.0F, 0.0F, 1.0F);
        GlStateManager.rotatef(200.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotatef(h * -135.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.translatef(h * 5.6F, 0.0F, 0.0F);
        PlayerRenderer playerRenderer = (PlayerRenderer)this.entityRenderDispatcher.getRenderer((Entity)abstractClientPlayer);
        GlStateManager.disableCull();
        if (bl) {
            playerRenderer.renderRightHand(abstractClientPlayer);
        } else {
            playerRenderer.renderLeftHand(abstractClientPlayer);
        }

        GlStateManager.enableCull();
    }

    private void applyEatTransform(float f, HumanoidArm humanoidArm, ItemStack itemStack) {
        float g = (float)this.minecraft.player.getUseItemRemainingTicks() - f + 1.0F;
        float h = g / (float)itemStack.getUseDuration();
        float j;
        if (h < 0.8F) {
            j = Mth.abs(Mth.cos(g / 4.0F * 3.1415927F) * 0.1F);
            GlStateManager.translatef(0.0F, j, 0.0F);
        }

        j = 1.0F - (float)Math.pow((double)h, 27.0);
        int k = humanoidArm == HumanoidArm.RIGHT ? 1 : -1;
        GlStateManager.translatef(j * 0.6F * (float)k, j * -0.5F, j * 0.0F);
        GlStateManager.rotatef((float)k * j * 90.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef(j * 10.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotatef((float)k * j * 30.0F, 0.0F, 0.0F, 1.0F);
    }

    private void applyItemArmAttackTransform(HumanoidArm humanoidArm, float f) {
        int i = humanoidArm == HumanoidArm.RIGHT ? 1 : -1;
        float g = Mth.sin(f * f * 3.1415927F);
        GlStateManager.rotatef((float)i * (45.0F + g * -20.0F), 0.0F, 1.0F, 0.0F);
        float h = Mth.sin(Mth.sqrt(f) * 3.1415927F);
        GlStateManager.rotatef((float)i * h * -20.0F, 0.0F, 0.0F, 1.0F);
        GlStateManager.rotatef(h * -80.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotatef((float)i * -45.0F, 0.0F, 1.0F, 0.0F);
    }

    private void applyItemArmTransform(HumanoidArm humanoidArm, float f) {
        int i = humanoidArm == HumanoidArm.RIGHT ? 1 : -1;
        GlStateManager.translatef((float)i * 0.56F, -0.52F + f * -0.6F, -0.72F);
    }

    public void render(float f) {
        AbstractClientPlayer abstractClientPlayer = this.minecraft.player;
        float g = abstractClientPlayer.getAttackAnim(f);
        InteractionHand interactionHand = (InteractionHand)MoreObjects.firstNonNull(abstractClientPlayer.swingingArm, InteractionHand.MAIN_HAND);
        float h = Mth.lerp(f, abstractClientPlayer.xRotO, abstractClientPlayer.xRot);
        float i = Mth.lerp(f, abstractClientPlayer.yRotO, abstractClientPlayer.yRot);
        boolean bl = true;
        boolean bl2 = true;
        ItemStack itemStack3;
        if (abstractClientPlayer.isUsingItem()) {
            itemStack3 = abstractClientPlayer.getUseItem();
            if (itemStack3.getItem() == Items.BOW || itemStack3.getItem() == Items.CROSSBOW) {
                bl = abstractClientPlayer.getUsedItemHand() == InteractionHand.MAIN_HAND;
                bl2 = !bl;
            }

            InteractionHand interactionHand2 = abstractClientPlayer.getUsedItemHand();
            if (interactionHand2 == InteractionHand.MAIN_HAND) {
                ItemStack itemStack2 = abstractClientPlayer.getOffhandItem();
                if (itemStack2.getItem() == Items.CROSSBOW && CrossbowItem.isCharged(itemStack2)) {
                    bl2 = false;
                }
            }
        } else {
            itemStack3 = abstractClientPlayer.getMainHandItem();
            ItemStack itemStack4 = abstractClientPlayer.getOffhandItem();
            if (itemStack3.getItem() == Items.CROSSBOW && CrossbowItem.isCharged(itemStack3)) {
                bl2 = !bl;
            }

            if (itemStack4.getItem() == Items.CROSSBOW && CrossbowItem.isCharged(itemStack4)) {
                bl = !itemStack3.isEmpty();
                bl2 = !bl;
            }
        }

        this.enableLight(h, i);
        this.setLightValue();
        this.setPlayerBob(f);
        GlStateManager.enableRescaleNormal();
        float l;
        float m;
        if (bl) {
            l = interactionHand == InteractionHand.MAIN_HAND ? g : 0.0F;
            m = 1.0F - Mth.lerp(f, this.oMainHandHeight, this.mainHandHeight);
            this.renderArmWithItem(abstractClientPlayer, f, h, InteractionHand.MAIN_HAND, l, this.mainHandItem, m);
        }

        if (bl2) {
            l = interactionHand == InteractionHand.OFF_HAND ? g : 0.0F;
            m = 1.0F - Mth.lerp(f, this.oOffHandHeight, this.offHandHeight);
            this.renderArmWithItem(abstractClientPlayer, f, h, InteractionHand.OFF_HAND, l, this.offHandItem, m);
        }

        GlStateManager.disableRescaleNormal();
        Lighting.turnOff();
    }

    public void renderArmWithItem(AbstractClientPlayer abstractClientPlayer, float f, float g, InteractionHand interactionHand, float h, ItemStack itemStack, float i) {
        boolean bl = interactionHand == InteractionHand.MAIN_HAND;
        HumanoidArm humanoidArm = bl ? abstractClientPlayer.getMainArm() : abstractClientPlayer.getMainArm().getOpposite();
        GlStateManager.pushMatrix();
        if (itemStack.isEmpty()) {
            if (bl && !abstractClientPlayer.isInvisible()) {
                this.renderPlayerArm(i, h, humanoidArm);
            }
        } else if (itemStack.getItem() == Items.FILLED_MAP) {
            if (bl && this.offHandItem.isEmpty()) {
                this.renderTwoHandedMap(g, i, h);
            } else {
                this.renderOneHandedMap(i, humanoidArm, h, itemStack);
            }
        } else {
            boolean bl4;
            float z;
            float ab;
            float bb;
            float cb;
            if (itemStack.getItem() == Items.CROSSBOW) {
                bl4 = CrossbowItem.isCharged(itemStack);
                boolean bl3 = humanoidArm == HumanoidArm.RIGHT;
                int j = bl3 ? 1 : -1;
                if (abstractClientPlayer.isUsingItem() && abstractClientPlayer.getUseItemRemainingTicks() > 0 && abstractClientPlayer.getUsedItemHand() == interactionHand) {
                    this.applyItemArmTransform(humanoidArm, i);
                    GlStateManager.translatef((float)j * -0.4785682F, -0.094387F, 0.05731531F);
                    GlStateManager.rotatef(-11.935F, 1.0F, 0.0F, 0.0F);
                    GlStateManager.rotatef((float)j * 65.3F, 0.0F, 1.0F, 0.0F);
                    GlStateManager.rotatef((float)j * -9.785F, 0.0F, 0.0F, 1.0F);
                    z = (float)itemStack.getUseDuration() - ((float)this.minecraft.player.getUseItemRemainingTicks() - f + 1.0F);
                    ab = z / (float)CrossbowItem.getChargeDuration(itemStack);
                    if (ab > 1.0F) {
                        ab = 1.0F;
                    }

                    if (ab > 0.1F) {
                        bb = Mth.sin((z - 0.1F) * 1.3F);
                        cb = ab - 0.1F;
                        float o = bb * cb;
                        GlStateManager.translatef(o * 0.0F, o * 0.004F, o * 0.0F);
                    }

                    GlStateManager.translatef(ab * 0.0F, ab * 0.0F, ab * 0.04F);
                    GlStateManager.scalef(1.0F, 1.0F, 1.0F + ab * 0.2F);
                    GlStateManager.rotatef((float)j * 45.0F, 0.0F, -1.0F, 0.0F);
                } else {
                    z = -0.4F * Mth.sin(Mth.sqrt(h) * 3.1415927F);
                    ab = 0.2F * Mth.sin(Mth.sqrt(h) * 6.2831855F);
                    bb = -0.2F * Mth.sin(h * 3.1415927F);
                    GlStateManager.translatef((float)j * z, ab, bb);
                    this.applyItemArmTransform(humanoidArm, i);
                    this.applyItemArmAttackTransform(humanoidArm, h);
                    if (bl4 && h < 0.001F) {
                        GlStateManager.translatef((float)j * -0.641864F, 0.0F, 0.0F);
                        GlStateManager.rotatef((float)j * 10.0F, 0.0F, 1.0F, 0.0F);
                    }
                }

                this.renderItem(abstractClientPlayer, itemStack, bl3 ? ItemTransforms.TransformType.FIRST_PERSON_RIGHT_HAND : ItemTransforms.TransformType.FIRST_PERSON_LEFT_HAND, !bl3);
            } else {
                bl4 = humanoidArm == HumanoidArm.RIGHT;
                int s;
                float y;
                if (abstractClientPlayer.isUsingItem() && abstractClientPlayer.getUseItemRemainingTicks() > 0 && abstractClientPlayer.getUsedItemHand() == interactionHand) {
                    s = bl4 ? 1 : -1;
                    switch (itemStack.getUseAnimation()) {
                        case NONE:
                            this.applyItemArmTransform(humanoidArm, i);
                            break;
                        case EAT:
                        case DRINK:
                            this.applyEatTransform(f, humanoidArm, itemStack);
                            this.applyItemArmTransform(humanoidArm, i);
                            break;
                        case BLOCK:
                            this.applyItemArmTransform(humanoidArm, i);
                            break;
                        case BOW:
                            this.applyItemArmTransform(humanoidArm, i);
                            GlStateManager.translatef((float)s * -0.2785682F, 0.18344387F, 0.15731531F);
                            GlStateManager.rotatef(-13.935F, 1.0F, 0.0F, 0.0F);
                            GlStateManager.rotatef((float)s * 35.3F, 0.0F, 1.0F, 0.0F);
                            GlStateManager.rotatef((float)s * -9.785F, 0.0F, 0.0F, 1.0F);
                            y = (float)itemStack.getUseDuration() - ((float)this.minecraft.player.getUseItemRemainingTicks() - f + 1.0F);
                            z = y / 20.0F;
                            z = (z * z + z * 2.0F) / 3.0F;
                            if (z > 1.0F) {
                                z = 1.0F;
                            }

                            if (z > 0.1F) {
                                ab = Mth.sin((y - 0.1F) * 1.3F);
                                bb = z - 0.1F;
                                cb = ab * bb;
                                GlStateManager.translatef(cb * 0.0F, cb * 0.004F, cb * 0.0F);
                            }

                            GlStateManager.translatef(z * 0.0F, z * 0.0F, z * 0.04F);
                            GlStateManager.scalef(1.0F, 1.0F, 1.0F + z * 0.2F);
                            GlStateManager.rotatef((float)s * 45.0F, 0.0F, -1.0F, 0.0F);
                            break;
                        case SPEAR:
                            this.applyItemArmTransform(humanoidArm, i);
                            GlStateManager.translatef((float)s * -0.5F, 0.7F, 0.1F);
                            GlStateManager.rotatef(-55.0F, 1.0F, 0.0F, 0.0F);
                            GlStateManager.rotatef((float)s * 35.3F, 0.0F, 1.0F, 0.0F);
                            GlStateManager.rotatef((float)s * -9.785F, 0.0F, 0.0F, 1.0F);
                            y = (float)itemStack.getUseDuration() - ((float)this.minecraft.player.getUseItemRemainingTicks() - f + 1.0F);
                            z = y / 10.0F;
                            if (z > 1.0F) {
                                z = 1.0F;
                            }

                            if (z > 0.1F) {
                                ab = Mth.sin((y - 0.1F) * 1.3F);
                                bb = z - 0.1F;
                                cb = ab * bb;
                                GlStateManager.translatef(cb * 0.0F, cb * 0.004F, cb * 0.0F);
                            }

                            GlStateManager.translatef(0.0F, 0.0F, z * 0.2F);
                            GlStateManager.scalef(1.0F, 1.0F, 1.0F + z * 0.2F);
                            GlStateManager.rotatef((float)s * 45.0F, 0.0F, -1.0F, 0.0F);
                    }
                } else if (abstractClientPlayer.isAutoSpinAttack()) {
                    this.applyItemArmTransform(humanoidArm, i);
                    s = bl4 ? 1 : -1;
                    GlStateManager.translatef((float)s * -0.4F, 0.8F, 0.3F);
                    GlStateManager.rotatef((float)s * 65.0F, 0.0F, 1.0F, 0.0F);
                    GlStateManager.rotatef((float)s * -85.0F, 0.0F, 0.0F, 1.0F);
                } else {
                    float eb = -0.4F * Mth.sin(Mth.sqrt(h) * 3.1415927F);
                    y = 0.2F * Mth.sin(Mth.sqrt(h) * 6.2831855F);
                    z = -0.2F * Mth.sin(h * 3.1415927F);
                    int hb = bl4 ? 1 : -1;
                    GlStateManager.translatef((float)hb * eb, y, z);
                    this.applyItemArmTransform(humanoidArm, i);
                    this.applyItemArmAttackTransform(humanoidArm, h);
                }

                this.renderItem(abstractClientPlayer, itemStack, bl4 ? ItemTransforms.TransformType.FIRST_PERSON_RIGHT_HAND : ItemTransforms.TransformType.FIRST_PERSON_LEFT_HAND, !bl4);
            }
        }

        GlStateManager.popMatrix();
    }

    public void renderScreenEffect(float f) {
        GlStateManager.disableAlphaTest();
        if (this.minecraft.player.isInWall()) {
            BlockState blockState = this.minecraft.level.getBlockState(new BlockPos(this.minecraft.player));
            Player player = this.minecraft.player;

            for(int i = 0; i < 8; ++i) {
                double d = player.x + (double)(((float)((i >> 0) % 2) - 0.5F) * player.getBbWidth() * 0.8F);
                double e = player.y + (double)(((float)((i >> 1) % 2) - 0.5F) * 0.1F);
                double g = player.z + (double)(((float)((i >> 2) % 2) - 0.5F) * player.getBbWidth() * 0.8F);
                BlockPos blockPos = new BlockPos(d, e + (double)player.getEyeHeight(), g);
                BlockState blockState2 = this.minecraft.level.getBlockState(blockPos);
                if (blockState2.isViewBlocking(this.minecraft.level, blockPos)) {
                    blockState = blockState2;
                }
            }

            if (blockState.getRenderShape() != RenderShape.INVISIBLE) {
                this.renderTex(this.minecraft.getBlockRenderer().getBlockModelShaper().getParticleIcon(blockState));
            }
        }

        if (!this.minecraft.player.isSpectator()) {
            if (this.minecraft.player.isUnderLiquid(FluidTags.WATER)) {
                this.renderWater(f);
            }

            if (this.minecraft.player.isOnFire()) {
                this.renderFire();
            }
        }

        GlStateManager.enableAlphaTest();
    }

    private void renderTex(TextureAtlasSprite textureAtlasSprite) {
        this.minecraft.getTextureManager().bind(TextureAtlas.LOCATION_BLOCKS);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();
        float f = 0.1F;
        GlStateManager.color4f(0.1F, 0.1F, 0.1F, 0.5F);
        GlStateManager.pushMatrix();
        float g = -1.0F;
        float h = 1.0F;
        float i = -1.0F;
        float j = 1.0F;
        float k = -0.5F;
        float l = textureAtlasSprite.getU0();
        float m = textureAtlasSprite.getU1();
        float n = textureAtlasSprite.getV0();
        float o = textureAtlasSprite.getV1();
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
        bufferBuilder.vertex(-1.0, -1.0, -0.5).uv((double)m, (double)o).endVertex();
        bufferBuilder.vertex(1.0, -1.0, -0.5).uv((double)l, (double)o).endVertex();
        bufferBuilder.vertex(1.0, 1.0, -0.5).uv((double)l, (double)n).endVertex();
        bufferBuilder.vertex(-1.0, 1.0, -0.5).uv((double)m, (double)n).endVertex();
        tesselator.end();
        GlStateManager.popMatrix();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void renderWater(float f) {
        this.minecraft.getTextureManager().bind(UNDERWATER_LOCATION);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();
        float g = this.minecraft.player.getBrightness();
        GlStateManager.color4f(g, g, g, 0.1F);
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        GlStateManager.pushMatrix();
        float h = 4.0F;
        float i = -1.0F;
        float j = 1.0F;
        float k = -1.0F;
        float l = 1.0F;
        float m = -0.5F;
        float n = -this.minecraft.player.yRot / 64.0F;
        float o = this.minecraft.player.xRot / 64.0F;
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
        bufferBuilder.vertex(-1.0, -1.0, -0.5).uv((double)(4.0F + n), (double)(4.0F + o)).endVertex();
        bufferBuilder.vertex(1.0, -1.0, -0.5).uv((double)(0.0F + n), (double)(4.0F + o)).endVertex();
        bufferBuilder.vertex(1.0, 1.0, -0.5).uv((double)(0.0F + n), (double)(0.0F + o)).endVertex();
        bufferBuilder.vertex(-1.0, 1.0, -0.5).uv((double)(4.0F + n), (double)(0.0F + o)).endVertex();
        tesselator.end();
        GlStateManager.popMatrix();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableBlend();
    }

    private void renderFire() {
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 0.9F);
        GlStateManager.depthFunc(519);
        GlStateManager.depthMask(false);
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        float f = 1.0F;

        for(int i = 0; i < 2; ++i) {
            GlStateManager.pushMatrix();
            TextureAtlasSprite textureAtlasSprite = this.minecraft.getTextureAtlas().getSprite(ModelBakery.FIRE_1);
            this.minecraft.getTextureManager().bind(TextureAtlas.LOCATION_BLOCKS);
            float g = textureAtlasSprite.getU0();
            float h = textureAtlasSprite.getU1();
            float j = textureAtlasSprite.getV0();
            float k = textureAtlasSprite.getV1();
            float l = -0.5F;
            float m = 0.5F;
            float n = -0.5F;
            float o = 0.5F;
            float p = -0.5F;
            GlStateManager.translatef((float)(-(i * 2 - 1)) * 0.24F, -0.3F, 0.0F);
            GlStateManager.rotatef((float)(i * 2 - 1) * 10.0F, 0.0F, 1.0F, 0.0F);
            bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
            bufferBuilder.vertex(-0.5, -0.5, -0.5).uv((double)h, (double)k).endVertex();
            bufferBuilder.vertex(0.5, -0.5, -0.5).uv((double)g, (double)k).endVertex();
            bufferBuilder.vertex(0.5, 0.5, -0.5).uv((double)g, (double)j).endVertex();
            bufferBuilder.vertex(-0.5, 0.5, -0.5).uv((double)h, (double)j).endVertex();
            tesselator.end();
            GlStateManager.popMatrix();
        }

        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableBlend();
        GlStateManager.depthMask(true);
        GlStateManager.depthFunc(515);
    }

    public void tick() {
        this.oMainHandHeight = this.mainHandHeight;
        this.oOffHandHeight = this.offHandHeight;
        LocalPlayer localPlayer = this.minecraft.player;
        ItemStack itemStack = localPlayer.getMainHandItem();
        ItemStack itemStack2 = localPlayer.getOffhandItem();
        if (localPlayer.isHandsBusy()) {
            this.mainHandHeight = Mth.clamp(this.mainHandHeight - 0.4F, 0.0F, 1.0F);
            this.offHandHeight = Mth.clamp(this.offHandHeight - 0.4F, 0.0F, 1.0F);
        } else {
            float f = localPlayer.getAttackStrengthScale(1.0F);
            this.mainHandHeight += Mth.clamp((Objects.equals(this.mainHandItem, itemStack) ? f * f * f : 0.0F) - this.mainHandHeight, -0.4F, 0.4F);
            this.offHandHeight += Mth.clamp((float)(Objects.equals(this.offHandItem, itemStack2) ? 1 : 0) - this.offHandHeight, -0.4F, 0.4F);
        }

        if (this.mainHandHeight < 0.1F) {
            this.mainHandItem = itemStack;
        }

        if (this.offHandHeight < 0.1F) {
            this.offHandItem = itemStack2;
        }

    }

    public void itemUsed(InteractionHand interactionHand) {
        if (interactionHand == InteractionHand.MAIN_HAND) {
            this.mainHandHeight = 0.0F;
        } else {
            this.offHandHeight = 0.0F;
        }

    }
}

