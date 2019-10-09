package net.minecraft.client.renderer;

import com.google.common.base.MoreObjects;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;
import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.MapRenderer;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

@Environment(EnvType.CLIENT)
public class ItemInHandRenderer {
    private final Minecraft minecraft;
    private ItemStack mainHandItem = ItemStack.EMPTY;
    private ItemStack offHandItem = ItemStack.EMPTY;
    private float mainHandHeight;
    private float oMainHandHeight;
    private float offHandHeight;
    private float oOffHandHeight;
    private final EntityRenderDispatcher entityRenderDispatcher;
    private final ItemRenderer itemRenderer;

    public ItemInHandRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
        this.entityRenderDispatcher = minecraft.getEntityRenderDispatcher();
        this.itemRenderer = minecraft.getItemRenderer();
    }

    public void renderItem(
        LivingEntity livingEntity,
        ItemStack itemStack,
        ItemTransforms.TransformType transformType,
        boolean bl,
        PoseStack poseStack,
        MultiBufferSource multiBufferSource
    ) {
        if (!itemStack.isEmpty()) {
            this.itemRenderer
                .renderStatic(
                    livingEntity,
                    itemStack,
                    transformType,
                    bl,
                    poseStack,
                    multiBufferSource,
                    livingEntity.level,
                    livingEntity.getLightColor(),
                    OverlayTexture.NO_OVERLAY
                );
        }
    }

    private float calculateMapTilt(float f) {
        float g = 1.0F - f / 45.0F + 0.1F;
        g = Mth.clamp(g, 0.0F, 1.0F);
        return -Mth.cos(g * (float) Math.PI) * 0.5F + 0.5F;
    }

    private void renderMapHand(PoseStack poseStack, MultiBufferSource multiBufferSource, HumanoidArm humanoidArm) {
        this.minecraft.getTextureManager().bind(this.minecraft.player.getSkinTextureLocation());
        PlayerRenderer playerRenderer = (PlayerRenderer)this.entityRenderDispatcher.<AbstractClientPlayer>getRenderer(this.minecraft.player);
        poseStack.pushPose();
        float f = humanoidArm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
        poseStack.mulPose(Vector3f.YP.rotationDegrees(92.0F));
        poseStack.mulPose(Vector3f.XP.rotationDegrees(45.0F));
        poseStack.mulPose(Vector3f.ZP.rotationDegrees(f * -41.0F));
        poseStack.translate(f * 0.3F, -1.1F, 0.45F);
        if (humanoidArm == HumanoidArm.RIGHT) {
            playerRenderer.renderRightHand(poseStack, multiBufferSource, this.minecraft.player);
        } else {
            playerRenderer.renderLeftHand(poseStack, multiBufferSource, this.minecraft.player);
        }

        poseStack.popPose();
    }

    private void renderOneHandedMap(PoseStack poseStack, MultiBufferSource multiBufferSource, float f, HumanoidArm humanoidArm, float g, ItemStack itemStack) {
        float h = humanoidArm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
        poseStack.translate(h * 0.125F, -0.125, 0.0);
        if (!this.minecraft.player.isInvisible()) {
            poseStack.pushPose();
            poseStack.mulPose(Vector3f.ZP.rotationDegrees(h * 10.0F));
            this.renderPlayerArm(poseStack, multiBufferSource, f, g, humanoidArm);
            poseStack.popPose();
        }

        poseStack.pushPose();
        poseStack.translate(h * 0.51F, -0.08F + f * -1.2F, -0.75);
        float i = Mth.sqrt(g);
        float j = Mth.sin(i * (float) Math.PI);
        float k = -0.5F * j;
        float l = 0.4F * Mth.sin(i * (float) (Math.PI * 2));
        float m = -0.3F * Mth.sin(g * (float) Math.PI);
        poseStack.translate(h * k, l - 0.3F * j, m);
        poseStack.mulPose(Vector3f.XP.rotationDegrees(j * -45.0F));
        poseStack.mulPose(Vector3f.YP.rotationDegrees(h * j * -30.0F));
        this.renderMap(poseStack, multiBufferSource, itemStack);
        poseStack.popPose();
    }

    private void renderTwoHandedMap(PoseStack poseStack, MultiBufferSource multiBufferSource, float f, float g, float h) {
        float i = Mth.sqrt(h);
        float j = -0.2F * Mth.sin(h * (float) Math.PI);
        float k = -0.4F * Mth.sin(i * (float) Math.PI);
        poseStack.translate(0.0, -j / 2.0F, k);
        float l = this.calculateMapTilt(f);
        poseStack.translate(0.0, 0.04F + g * -1.2F + l * -0.5F, -0.72F);
        poseStack.mulPose(Vector3f.XP.rotationDegrees(l * -85.0F));
        if (!this.minecraft.player.isInvisible()) {
            poseStack.pushPose();
            poseStack.mulPose(Vector3f.YP.rotationDegrees(90.0F));
            this.renderMapHand(poseStack, multiBufferSource, HumanoidArm.RIGHT);
            this.renderMapHand(poseStack, multiBufferSource, HumanoidArm.LEFT);
            poseStack.popPose();
        }

        float m = Mth.sin(i * (float) Math.PI);
        poseStack.mulPose(Vector3f.XP.rotationDegrees(m * 20.0F));
        poseStack.scale(2.0F, 2.0F, 2.0F);
        this.renderMap(poseStack, multiBufferSource, this.mainHandItem);
    }

    private void renderMap(PoseStack poseStack, MultiBufferSource multiBufferSource, ItemStack itemStack) {
        poseStack.mulPose(Vector3f.YP.rotationDegrees(180.0F));
        poseStack.mulPose(Vector3f.ZP.rotationDegrees(180.0F));
        poseStack.scale(0.38F, 0.38F, 0.38F);
        poseStack.translate(-0.5, -0.5, 0.0);
        poseStack.scale(0.0078125F, 0.0078125F, 0.0078125F);
        VertexConsumer vertexConsumer = multiBufferSource.getBuffer(RenderType.text(MapRenderer.MAP_BACKGROUND_LOCATION));
        Matrix4f matrix4f = poseStack.getPose();
        vertexConsumer.vertex(matrix4f, -7.0F, 135.0F, 0.0F).color(255, 255, 255, 255).uv(0.0F, 1.0F).uv2(15728880).endVertex();
        vertexConsumer.vertex(matrix4f, 135.0F, 135.0F, 0.0F).color(255, 255, 255, 255).uv(1.0F, 1.0F).uv2(15728880).endVertex();
        vertexConsumer.vertex(matrix4f, 135.0F, -7.0F, 0.0F).color(255, 255, 255, 255).uv(1.0F, 0.0F).uv2(15728880).endVertex();
        vertexConsumer.vertex(matrix4f, -7.0F, -7.0F, 0.0F).color(255, 255, 255, 255).uv(0.0F, 0.0F).uv2(15728880).endVertex();
        MapItemSavedData mapItemSavedData = MapItem.getOrCreateSavedData(itemStack, this.minecraft.level);
        if (mapItemSavedData != null) {
            this.minecraft.gameRenderer.getMapRenderer().render(poseStack, multiBufferSource, mapItemSavedData, false, 15728880);
        }
    }

    private void renderPlayerArm(PoseStack poseStack, MultiBufferSource multiBufferSource, float f, float g, HumanoidArm humanoidArm) {
        boolean bl = humanoidArm != HumanoidArm.LEFT;
        float h = bl ? 1.0F : -1.0F;
        float i = Mth.sqrt(g);
        float j = -0.3F * Mth.sin(i * (float) Math.PI);
        float k = 0.4F * Mth.sin(i * (float) (Math.PI * 2));
        float l = -0.4F * Mth.sin(g * (float) Math.PI);
        poseStack.translate(h * (j + 0.64000005F), k + -0.6F + f * -0.6F, l + -0.71999997F);
        poseStack.mulPose(Vector3f.YP.rotationDegrees(h * 45.0F));
        float m = Mth.sin(g * g * (float) Math.PI);
        float n = Mth.sin(i * (float) Math.PI);
        poseStack.mulPose(Vector3f.YP.rotationDegrees(h * n * 70.0F));
        poseStack.mulPose(Vector3f.ZP.rotationDegrees(h * m * -20.0F));
        AbstractClientPlayer abstractClientPlayer = this.minecraft.player;
        this.minecraft.getTextureManager().bind(abstractClientPlayer.getSkinTextureLocation());
        poseStack.translate(h * -1.0F, 3.6F, 3.5);
        poseStack.mulPose(Vector3f.ZP.rotationDegrees(h * 120.0F));
        poseStack.mulPose(Vector3f.XP.rotationDegrees(200.0F));
        poseStack.mulPose(Vector3f.YP.rotationDegrees(h * -135.0F));
        poseStack.translate(h * 5.6F, 0.0, 0.0);
        PlayerRenderer playerRenderer = (PlayerRenderer)this.entityRenderDispatcher.<AbstractClientPlayer>getRenderer(abstractClientPlayer);
        if (bl) {
            playerRenderer.renderRightHand(poseStack, multiBufferSource, abstractClientPlayer);
        } else {
            playerRenderer.renderLeftHand(poseStack, multiBufferSource, abstractClientPlayer);
        }
    }

    private void applyEatTransform(PoseStack poseStack, float f, HumanoidArm humanoidArm, ItemStack itemStack) {
        float g = this.minecraft.player.getUseItemRemainingTicks() - f + 1.0F;
        float h = g / itemStack.getUseDuration();
        if (h < 0.8F) {
            float i = Mth.abs(Mth.cos(g / 4.0F * (float) Math.PI) * 0.1F);
            poseStack.translate(0.0, i, 0.0);
        }

        float j = 1.0F - (float)Math.pow(h, 27.0);
        int k = humanoidArm == HumanoidArm.RIGHT ? 1 : -1;
        poseStack.translate(j * 0.6F * k, j * -0.5F, j * 0.0F);
        poseStack.mulPose(Vector3f.YP.rotationDegrees(k * j * 90.0F));
        poseStack.mulPose(Vector3f.XP.rotationDegrees(j * 10.0F));
        poseStack.mulPose(Vector3f.ZP.rotationDegrees(k * j * 30.0F));
    }

    private void applyItemArmAttackTransform(PoseStack poseStack, HumanoidArm humanoidArm, float f) {
        int i = humanoidArm == HumanoidArm.RIGHT ? 1 : -1;
        float g = Mth.sin(f * f * (float) Math.PI);
        poseStack.mulPose(Vector3f.YP.rotationDegrees(i * (45.0F + g * -20.0F)));
        float h = Mth.sin(Mth.sqrt(f) * (float) Math.PI);
        poseStack.mulPose(Vector3f.ZP.rotationDegrees(i * h * -20.0F));
        poseStack.mulPose(Vector3f.XP.rotationDegrees(h * -80.0F));
        poseStack.mulPose(Vector3f.YP.rotationDegrees(i * -45.0F));
    }

    private void applyItemArmTransform(PoseStack poseStack, HumanoidArm humanoidArm, float f) {
        int i = humanoidArm == HumanoidArm.RIGHT ? 1 : -1;
        poseStack.translate(i * 0.56F, -0.52F + f * -0.6F, -0.72F);
    }

    public void renderHandsWithItems(float f, PoseStack poseStack, MultiBufferSource.BufferSource bufferSource) {
        LocalPlayer localPlayer = this.minecraft.player;
        float g = localPlayer.getAttackAnim(f);
        InteractionHand interactionHand = MoreObjects.firstNonNull(localPlayer.swingingArm, InteractionHand.MAIN_HAND);
        float h = Mth.lerp(f, localPlayer.xRotO, localPlayer.xRot);
        boolean bl = true;
        boolean bl2 = true;
        if (localPlayer.isUsingItem()) {
            ItemStack itemStack = localPlayer.getUseItem();
            if (itemStack.getItem() == Items.BOW || itemStack.getItem() == Items.CROSSBOW) {
                bl = localPlayer.getUsedItemHand() == InteractionHand.MAIN_HAND;
                bl2 = !bl;
            }

            InteractionHand interactionHand2 = localPlayer.getUsedItemHand();
            if (interactionHand2 == InteractionHand.MAIN_HAND) {
                ItemStack itemStack2 = localPlayer.getOffhandItem();
                if (itemStack2.getItem() == Items.CROSSBOW && CrossbowItem.isCharged(itemStack2)) {
                    bl2 = false;
                }
            }
        } else {
            ItemStack itemStack3 = localPlayer.getMainHandItem();
            ItemStack itemStack4 = localPlayer.getOffhandItem();
            if (itemStack3.getItem() == Items.CROSSBOW && CrossbowItem.isCharged(itemStack3)) {
                bl2 = !bl;
            }

            if (itemStack4.getItem() == Items.CROSSBOW && CrossbowItem.isCharged(itemStack4)) {
                bl = !itemStack3.isEmpty();
                bl2 = !bl;
            }
        }

        float i = Mth.lerp(f, localPlayer.xBobO, localPlayer.xBob);
        float j = Mth.lerp(f, localPlayer.yBobO, localPlayer.yBob);
        poseStack.mulPose(Vector3f.XP.rotationDegrees((localPlayer.getViewXRot(f) - i) * 0.1F));
        poseStack.mulPose(Vector3f.YP.rotationDegrees((localPlayer.getViewYRot(f) - j) * 0.1F));
        if (bl) {
            float k = interactionHand == InteractionHand.MAIN_HAND ? g : 0.0F;
            float l = 1.0F - Mth.lerp(f, this.oMainHandHeight, this.mainHandHeight);
            this.renderArmWithItem(localPlayer, f, h, InteractionHand.MAIN_HAND, k, this.mainHandItem, l, poseStack, bufferSource);
        }

        if (bl2) {
            float m = interactionHand == InteractionHand.OFF_HAND ? g : 0.0F;
            float n = 1.0F - Mth.lerp(f, this.oOffHandHeight, this.offHandHeight);
            this.renderArmWithItem(localPlayer, f, h, InteractionHand.OFF_HAND, m, this.offHandItem, n, poseStack, bufferSource);
        }

        bufferSource.endBatch();
    }

    private void renderArmWithItem(
        AbstractClientPlayer abstractClientPlayer,
        float f,
        float g,
        InteractionHand interactionHand,
        float h,
        ItemStack itemStack,
        float i,
        PoseStack poseStack,
        MultiBufferSource multiBufferSource
    ) {
        boolean bl = interactionHand == InteractionHand.MAIN_HAND;
        HumanoidArm humanoidArm = bl ? abstractClientPlayer.getMainArm() : abstractClientPlayer.getMainArm().getOpposite();
        poseStack.pushPose();
        if (itemStack.isEmpty()) {
            if (bl && !abstractClientPlayer.isInvisible()) {
                this.renderPlayerArm(poseStack, multiBufferSource, i, h, humanoidArm);
            }
        } else if (itemStack.getItem() == Items.FILLED_MAP) {
            if (bl && this.offHandItem.isEmpty()) {
                this.renderTwoHandedMap(poseStack, multiBufferSource, g, i, h);
            } else {
                this.renderOneHandedMap(poseStack, multiBufferSource, i, humanoidArm, h, itemStack);
            }
        } else if (itemStack.getItem() == Items.CROSSBOW) {
            boolean bl2 = CrossbowItem.isCharged(itemStack);
            boolean bl3 = humanoidArm == HumanoidArm.RIGHT;
            int j = bl3 ? 1 : -1;
            if (abstractClientPlayer.isUsingItem()
                && abstractClientPlayer.getUseItemRemainingTicks() > 0
                && abstractClientPlayer.getUsedItemHand() == interactionHand) {
                this.applyItemArmTransform(poseStack, humanoidArm, i);
                poseStack.translate(j * -0.4785682F, -0.094387F, 0.05731531F);
                poseStack.mulPose(Vector3f.XP.rotationDegrees(-11.935F));
                poseStack.mulPose(Vector3f.YP.rotationDegrees(j * 65.3F));
                poseStack.mulPose(Vector3f.ZP.rotationDegrees(j * -9.785F));
                float k = itemStack.getUseDuration() - (this.minecraft.player.getUseItemRemainingTicks() - f + 1.0F);
                float l = k / CrossbowItem.getChargeDuration(itemStack);
                if (l > 1.0F) {
                    l = 1.0F;
                }

                if (l > 0.1F) {
                    float m = Mth.sin((k - 0.1F) * 1.3F);
                    float n = l - 0.1F;
                    float o = m * n;
                    poseStack.translate(o * 0.0F, o * 0.004F, o * 0.0F);
                }

                poseStack.translate(l * 0.0F, l * 0.0F, l * 0.04F);
                poseStack.scale(1.0F, 1.0F, 1.0F + l * 0.2F);
                poseStack.mulPose(Vector3f.YN.rotationDegrees(j * 45.0F));
            } else {
                float p = -0.4F * Mth.sin(Mth.sqrt(h) * (float) Math.PI);
                float q = 0.2F * Mth.sin(Mth.sqrt(h) * (float) (Math.PI * 2));
                float r = -0.2F * Mth.sin(h * (float) Math.PI);
                poseStack.translate(j * p, q, r);
                this.applyItemArmTransform(poseStack, humanoidArm, i);
                this.applyItemArmAttackTransform(poseStack, humanoidArm, h);
                if (bl2 && h < 0.001F) {
                    poseStack.translate(j * -0.641864F, 0.0, 0.0);
                    poseStack.mulPose(Vector3f.YP.rotationDegrees(j * 10.0F));
                }
            }

            this.renderItem(
                abstractClientPlayer,
                itemStack,
                bl3 ? ItemTransforms.TransformType.FIRST_PERSON_RIGHT_HAND : ItemTransforms.TransformType.FIRST_PERSON_LEFT_HAND,
                !bl3,
                poseStack,
                multiBufferSource
            );
        } else {
            boolean bl4 = humanoidArm == HumanoidArm.RIGHT;
            if (abstractClientPlayer.isUsingItem()
                && abstractClientPlayer.getUseItemRemainingTicks() > 0
                && abstractClientPlayer.getUsedItemHand() == interactionHand) {
                int s = bl4 ? 1 : -1;
                switch (itemStack.getUseAnimation()) {
                    case NONE:
                        this.applyItemArmTransform(poseStack, humanoidArm, i);
                        break;
                    case EAT:
                    case DRINK:
                        this.applyEatTransform(poseStack, f, humanoidArm, itemStack);
                        this.applyItemArmTransform(poseStack, humanoidArm, i);
                        break;
                    case BLOCK:
                        this.applyItemArmTransform(poseStack, humanoidArm, i);
                        break;
                    case BOW:
                        this.applyItemArmTransform(poseStack, humanoidArm, i);
                        poseStack.translate(s * -0.2785682F, 0.18344387F, 0.15731531F);
                        poseStack.mulPose(Vector3f.XP.rotationDegrees(-13.935F));
                        poseStack.mulPose(Vector3f.YP.rotationDegrees(s * 35.3F));
                        poseStack.mulPose(Vector3f.ZP.rotationDegrees(s * -9.785F));
                        float t = itemStack.getUseDuration() - (this.minecraft.player.getUseItemRemainingTicks() - f + 1.0F);
                        float u = t / 20.0F;
                        u = (u * u + u * 2.0F) / 3.0F;
                        if (u > 1.0F) {
                            u = 1.0F;
                        }

                        if (u > 0.1F) {
                            float v = Mth.sin((t - 0.1F) * 1.3F);
                            float w = u - 0.1F;
                            float x = v * w;
                            poseStack.translate(x * 0.0F, x * 0.004F, x * 0.0F);
                        }

                        poseStack.translate(u * 0.0F, u * 0.0F, u * 0.04F);
                        poseStack.scale(1.0F, 1.0F, 1.0F + u * 0.2F);
                        poseStack.mulPose(Vector3f.YN.rotationDegrees(s * 45.0F));
                        break;
                    case SPEAR:
                        this.applyItemArmTransform(poseStack, humanoidArm, i);
                        poseStack.translate(s * -0.5F, 0.7F, 0.1F);
                        poseStack.mulPose(Vector3f.XP.rotationDegrees(-55.0F));
                        poseStack.mulPose(Vector3f.YP.rotationDegrees(s * 35.3F));
                        poseStack.mulPose(Vector3f.ZP.rotationDegrees(s * -9.785F));
                        float y = itemStack.getUseDuration() - (this.minecraft.player.getUseItemRemainingTicks() - f + 1.0F);
                        float z = y / 10.0F;
                        if (z > 1.0F) {
                            z = 1.0F;
                        }

                        if (z > 0.1F) {
                            float ab = Mth.sin((y - 0.1F) * 1.3F);
                            float bb = z - 0.1F;
                            float cb = ab * bb;
                            poseStack.translate(cb * 0.0F, cb * 0.004F, cb * 0.0F);
                        }

                        poseStack.translate(0.0, 0.0, z * 0.2F);
                        poseStack.scale(1.0F, 1.0F, 1.0F + z * 0.2F);
                        poseStack.mulPose(Vector3f.YN.rotationDegrees(s * 45.0F));
                }
            } else if (abstractClientPlayer.isAutoSpinAttack()) {
                this.applyItemArmTransform(poseStack, humanoidArm, i);
                int db = bl4 ? 1 : -1;
                poseStack.translate(db * -0.4F, 0.8F, 0.3F);
                poseStack.mulPose(Vector3f.YP.rotationDegrees(db * 65.0F));
                poseStack.mulPose(Vector3f.ZP.rotationDegrees(db * -85.0F));
            } else {
                float eb = -0.4F * Mth.sin(Mth.sqrt(h) * (float) Math.PI);
                float fb = 0.2F * Mth.sin(Mth.sqrt(h) * (float) (Math.PI * 2));
                float gb = -0.2F * Mth.sin(h * (float) Math.PI);
                int hb = bl4 ? 1 : -1;
                poseStack.translate(hb * eb, fb, gb);
                this.applyItemArmTransform(poseStack, humanoidArm, i);
                this.applyItemArmAttackTransform(poseStack, humanoidArm, h);
            }

            this.renderItem(
                abstractClientPlayer,
                itemStack,
                bl4 ? ItemTransforms.TransformType.FIRST_PERSON_RIGHT_HAND : ItemTransforms.TransformType.FIRST_PERSON_LEFT_HAND,
                !bl4,
                poseStack,
                multiBufferSource
            );
        }

        poseStack.popPose();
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
            this.mainHandHeight = this.mainHandHeight
                + Mth.clamp((Objects.equals(this.mainHandItem, itemStack) ? f * f * f : 0.0F) - this.mainHandHeight, -0.4F, 0.4F);
            this.offHandHeight = this.offHandHeight + Mth.clamp((Objects.equals(this.offHandItem, itemStack2) ? 1 : 0) - this.offHandHeight, -0.4F, 0.4F);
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

