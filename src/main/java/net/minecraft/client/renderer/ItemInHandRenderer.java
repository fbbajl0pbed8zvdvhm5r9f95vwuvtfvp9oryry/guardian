package net.minecraft.client.renderer;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.MoreObjects;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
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
    private static final RenderType MAP_BACKGROUND = RenderType.text(new ResourceLocation("textures/map/map_background.png"));
    private static final RenderType MAP_BACKGROUND_CHECKERBOARD = RenderType.text(new ResourceLocation("textures/map/map_background_checkerboard.png"));
    private static final float ITEM_SWING_X_POS_SCALE = -0.4F;
    private static final float ITEM_SWING_Y_POS_SCALE = 0.2F;
    private static final float ITEM_SWING_Z_POS_SCALE = -0.2F;
    private static final float ITEM_HEIGHT_SCALE = -0.6F;
    private static final float ITEM_POS_X = 0.56F;
    private static final float ITEM_POS_Y = -0.52F;
    private static final float ITEM_POS_Z = -0.72F;
    private static final float ITEM_PRESWING_ROT_Y = 45.0F;
    private static final float ITEM_SWING_X_ROT_AMOUNT = -80.0F;
    private static final float ITEM_SWING_Y_ROT_AMOUNT = -20.0F;
    private static final float ITEM_SWING_Z_ROT_AMOUNT = -20.0F;
    private static final float EAT_JIGGLE_X_ROT_AMOUNT = 10.0F;
    private static final float EAT_JIGGLE_Y_ROT_AMOUNT = 90.0F;
    private static final float EAT_JIGGLE_Z_ROT_AMOUNT = 30.0F;
    private static final float EAT_JIGGLE_X_POS_SCALE = 0.6F;
    private static final float EAT_JIGGLE_Y_POS_SCALE = -0.5F;
    private static final float EAT_JIGGLE_Z_POS_SCALE = 0.0F;
    private static final double EAT_JIGGLE_EXPONENT = 27.0;
    private static final float EAT_EXTRA_JIGGLE_CUTOFF = 0.8F;
    private static final float EAT_EXTRA_JIGGLE_SCALE = 0.1F;
    private static final float ARM_SWING_X_POS_SCALE = -0.3F;
    private static final float ARM_SWING_Y_POS_SCALE = 0.4F;
    private static final float ARM_SWING_Z_POS_SCALE = -0.4F;
    private static final float ARM_SWING_Y_ROT_AMOUNT = 70.0F;
    private static final float ARM_SWING_Z_ROT_AMOUNT = -20.0F;
    private static final float ARM_HEIGHT_SCALE = -0.6F;
    private static final float ARM_POS_SCALE = 0.8F;
    private static final float ARM_POS_X = 0.8F;
    private static final float ARM_POS_Y = -0.75F;
    private static final float ARM_POS_Z = -0.9F;
    private static final float ARM_PRESWING_ROT_Y = 45.0F;
    private static final float ARM_PREROTATION_X_OFFSET = -1.0F;
    private static final float ARM_PREROTATION_Y_OFFSET = 3.6F;
    private static final float ARM_PREROTATION_Z_OFFSET = 3.5F;
    private static final float ARM_POSTROTATION_X_OFFSET = 5.6F;
    private static final int ARM_ROT_X = 200;
    private static final int ARM_ROT_Y = -135;
    private static final int ARM_ROT_Z = 120;
    private static final float MAP_SWING_X_POS_SCALE = -0.4F;
    private static final float MAP_SWING_Z_POS_SCALE = -0.2F;
    private static final float MAP_HANDS_POS_X = 0.0F;
    private static final float MAP_HANDS_POS_Y = 0.04F;
    private static final float MAP_HANDS_POS_Z = -0.72F;
    private static final float MAP_HANDS_HEIGHT_SCALE = -1.2F;
    private static final float MAP_HANDS_TILT_SCALE = -0.5F;
    private static final float MAP_PLAYER_PITCH_SCALE = 45.0F;
    private static final float MAP_HANDS_Z_ROT_AMOUNT = -85.0F;
    private static final float MAPHAND_X_ROT_AMOUNT = 45.0F;
    private static final float MAPHAND_Y_ROT_AMOUNT = 92.0F;
    private static final float MAPHAND_Z_ROT_AMOUNT = -41.0F;
    private static final float MAP_HAND_X_POS = 0.3F;
    private static final float MAP_HAND_Y_POS = -1.1F;
    private static final float MAP_HAND_Z_POS = 0.45F;
    private static final float MAP_SWING_X_ROT_AMOUNT = 20.0F;
    private static final float MAP_PRE_ROT_SCALE = 0.38F;
    private static final float MAP_GLOBAL_X_POS = -0.5F;
    private static final float MAP_GLOBAL_Y_POS = -0.5F;
    private static final float MAP_GLOBAL_Z_POS = 0.0F;
    private static final float MAP_FINAL_SCALE = 0.0078125F;
    private static final int MAP_BORDER = 7;
    private static final int MAP_HEIGHT = 128;
    private static final int MAP_WIDTH = 128;
    private static final float BOW_CHARGE_X_POS_SCALE = 0.0F;
    private static final float BOW_CHARGE_Y_POS_SCALE = 0.0F;
    private static final float BOW_CHARGE_Z_POS_SCALE = 0.04F;
    private static final float BOW_CHARGE_SHAKE_X_SCALE = 0.0F;
    private static final float BOW_CHARGE_SHAKE_Y_SCALE = 0.004F;
    private static final float BOW_CHARGE_SHAKE_Z_SCALE = 0.0F;
    private static final float BOW_CHARGE_Z_SCALE = 0.2F;
    private static final float BOW_MIN_SHAKE_CHARGE = 0.1F;
    private final Minecraft minecraft;
    private ItemStack mainHandItem = ItemStack.EMPTY;
    private ItemStack offHandItem = ItemStack.EMPTY;
    private float mainHandHeight;
    private float oMainHandHeight;
    private float offHandHeight;
    private float oOffHandHeight;
    private final EntityRenderDispatcher entityRenderDispatcher;
    private final ItemRenderer itemRenderer;

    public ItemInHandRenderer(Minecraft minecraft, EntityRenderDispatcher entityRenderDispatcher, ItemRenderer itemRenderer) {
        this.minecraft = minecraft;
        this.entityRenderDispatcher = entityRenderDispatcher;
        this.itemRenderer = itemRenderer;
    }

    public void renderItem(
        LivingEntity livingEntity,
        ItemStack itemStack,
        ItemTransforms.TransformType transformType,
        boolean leftHand,
        PoseStack poseStack,
        MultiBufferSource buffer,
        int combinedLight
    ) {
        if (!itemStack.isEmpty()) {
            this.itemRenderer
                .renderStatic(
                    livingEntity,
                    itemStack,
                    transformType,
                    leftHand,
                    poseStack,
                    buffer,
                    livingEntity.level,
                    combinedLight,
                    OverlayTexture.NO_OVERLAY,
                    livingEntity.getId() + transformType.ordinal()
                );
        }
    }

    /**
     * Return the angle to render the Map
     */
    private float calculateMapTilt(float pitch) {
        float f = 1.0F - pitch / 45.0F + 0.1F;
        f = Mth.clamp(f, 0.0F, 1.0F);
        return -Mth.cos(f * (float) Math.PI) * 0.5F + 0.5F;
    }

    private void renderMapHand(PoseStack matrixStack, MultiBufferSource buffer, int combinedLight, HumanoidArm side) {
        RenderSystem.setShaderTexture(0, this.minecraft.player.getSkinTextureLocation());
        PlayerRenderer playerRenderer = (PlayerRenderer)this.entityRenderDispatcher.<AbstractClientPlayer>getRenderer(this.minecraft.player);
        matrixStack.pushPose();
        float f = side == HumanoidArm.RIGHT ? 1.0F : -1.0F;
        matrixStack.mulPose(Vector3f.YP.rotationDegrees(92.0F));
        matrixStack.mulPose(Vector3f.XP.rotationDegrees(45.0F));
        matrixStack.mulPose(Vector3f.ZP.rotationDegrees(f * -41.0F));
        matrixStack.translate(f * 0.3F, -1.1F, 0.45F);
        if (side == HumanoidArm.RIGHT) {
            playerRenderer.renderRightHand(matrixStack, buffer, combinedLight, this.minecraft.player);
        } else {
            playerRenderer.renderLeftHand(matrixStack, buffer, combinedLight, this.minecraft.player);
        }

        matrixStack.popPose();
    }

    private void renderOneHandedMap(
        PoseStack matrixStack, MultiBufferSource buffer, int combinedLight, float equippedProgress, HumanoidArm hand, float swingProgress, ItemStack stack
    ) {
        float f = hand == HumanoidArm.RIGHT ? 1.0F : -1.0F;
        matrixStack.translate(f * 0.125F, -0.125, 0.0);
        if (!this.minecraft.player.isInvisible()) {
            matrixStack.pushPose();
            matrixStack.mulPose(Vector3f.ZP.rotationDegrees(f * 10.0F));
            this.renderPlayerArm(matrixStack, buffer, combinedLight, equippedProgress, swingProgress, hand);
            matrixStack.popPose();
        }

        matrixStack.pushPose();
        matrixStack.translate(f * 0.51F, -0.08F + equippedProgress * -1.2F, -0.75);
        float g = Mth.sqrt(swingProgress);
        float h = Mth.sin(g * (float) Math.PI);
        float i = -0.5F * h;
        float j = 0.4F * Mth.sin(g * (float) (Math.PI * 2));
        float k = -0.3F * Mth.sin(swingProgress * (float) Math.PI);
        matrixStack.translate(f * i, j - 0.3F * h, k);
        matrixStack.mulPose(Vector3f.XP.rotationDegrees(h * -45.0F));
        matrixStack.mulPose(Vector3f.YP.rotationDegrees(f * h * -30.0F));
        this.renderMap(matrixStack, buffer, combinedLight, stack);
        matrixStack.popPose();
    }

    private void renderTwoHandedMap(
        PoseStack matrixStack, MultiBufferSource buffer, int combinedLight, float pitch, float equippedProgress, float swingProgress
    ) {
        float f = Mth.sqrt(swingProgress);
        float g = -0.2F * Mth.sin(swingProgress * (float) Math.PI);
        float h = -0.4F * Mth.sin(f * (float) Math.PI);
        matrixStack.translate(0.0, -g / 2.0F, h);
        float i = this.calculateMapTilt(pitch);
        matrixStack.translate(0.0, 0.04F + equippedProgress * -1.2F + i * -0.5F, -0.72F);
        matrixStack.mulPose(Vector3f.XP.rotationDegrees(i * -85.0F));
        if (!this.minecraft.player.isInvisible()) {
            matrixStack.pushPose();
            matrixStack.mulPose(Vector3f.YP.rotationDegrees(90.0F));
            this.renderMapHand(matrixStack, buffer, combinedLight, HumanoidArm.RIGHT);
            this.renderMapHand(matrixStack, buffer, combinedLight, HumanoidArm.LEFT);
            matrixStack.popPose();
        }

        float j = Mth.sin(f * (float) Math.PI);
        matrixStack.mulPose(Vector3f.XP.rotationDegrees(j * 20.0F));
        matrixStack.scale(2.0F, 2.0F, 2.0F);
        this.renderMap(matrixStack, buffer, combinedLight, this.mainHandItem);
    }

    private void renderMap(PoseStack matrixStack, MultiBufferSource buffer, int combinedLight, ItemStack stack) {
        matrixStack.mulPose(Vector3f.YP.rotationDegrees(180.0F));
        matrixStack.mulPose(Vector3f.ZP.rotationDegrees(180.0F));
        matrixStack.scale(0.38F, 0.38F, 0.38F);
        matrixStack.translate(-0.5, -0.5, 0.0);
        matrixStack.scale(0.0078125F, 0.0078125F, 0.0078125F);
        Integer integer = MapItem.getMapId(stack);
        MapItemSavedData mapItemSavedData = MapItem.getSavedData(integer, this.minecraft.level);
        VertexConsumer vertexConsumer = buffer.getBuffer(mapItemSavedData == null ? MAP_BACKGROUND : MAP_BACKGROUND_CHECKERBOARD);
        Matrix4f matrix4f = matrixStack.last().pose();
        vertexConsumer.vertex(matrix4f, -7.0F, 135.0F, 0.0F).color(255, 255, 255, 255).uv(0.0F, 1.0F).uv2(combinedLight).endVertex();
        vertexConsumer.vertex(matrix4f, 135.0F, 135.0F, 0.0F).color(255, 255, 255, 255).uv(1.0F, 1.0F).uv2(combinedLight).endVertex();
        vertexConsumer.vertex(matrix4f, 135.0F, -7.0F, 0.0F).color(255, 255, 255, 255).uv(1.0F, 0.0F).uv2(combinedLight).endVertex();
        vertexConsumer.vertex(matrix4f, -7.0F, -7.0F, 0.0F).color(255, 255, 255, 255).uv(0.0F, 0.0F).uv2(combinedLight).endVertex();
        if (mapItemSavedData != null) {
            this.minecraft.gameRenderer.getMapRenderer().render(matrixStack, buffer, integer, mapItemSavedData, false, combinedLight);
        }
    }

    private void renderPlayerArm(
        PoseStack matrixStack, MultiBufferSource buffer, int combinedLight, float equippedProgress, float swingProgress, HumanoidArm side
    ) {
        boolean bl = side != HumanoidArm.LEFT;
        float f = bl ? 1.0F : -1.0F;
        float g = Mth.sqrt(swingProgress);
        float h = -0.3F * Mth.sin(g * (float) Math.PI);
        float i = 0.4F * Mth.sin(g * (float) (Math.PI * 2));
        float j = -0.4F * Mth.sin(swingProgress * (float) Math.PI);
        matrixStack.translate(f * (h + 0.64000005F), i + -0.6F + equippedProgress * -0.6F, j + -0.71999997F);
        matrixStack.mulPose(Vector3f.YP.rotationDegrees(f * 45.0F));
        float k = Mth.sin(swingProgress * swingProgress * (float) Math.PI);
        float l = Mth.sin(g * (float) Math.PI);
        matrixStack.mulPose(Vector3f.YP.rotationDegrees(f * l * 70.0F));
        matrixStack.mulPose(Vector3f.ZP.rotationDegrees(f * k * -20.0F));
        AbstractClientPlayer abstractClientPlayer = this.minecraft.player;
        RenderSystem.setShaderTexture(0, abstractClientPlayer.getSkinTextureLocation());
        matrixStack.translate(f * -1.0F, 3.6F, 3.5);
        matrixStack.mulPose(Vector3f.ZP.rotationDegrees(f * 120.0F));
        matrixStack.mulPose(Vector3f.XP.rotationDegrees(200.0F));
        matrixStack.mulPose(Vector3f.YP.rotationDegrees(f * -135.0F));
        matrixStack.translate(f * 5.6F, 0.0, 0.0);
        PlayerRenderer playerRenderer = (PlayerRenderer)this.entityRenderDispatcher.<AbstractClientPlayer>getRenderer(abstractClientPlayer);
        if (bl) {
            playerRenderer.renderRightHand(matrixStack, buffer, combinedLight, abstractClientPlayer);
        } else {
            playerRenderer.renderLeftHand(matrixStack, buffer, combinedLight, abstractClientPlayer);
        }
    }

    private void applyEatTransform(PoseStack matrixStack, float partialTicks, HumanoidArm hand, ItemStack stack) {
        float f = this.minecraft.player.getUseItemRemainingTicks() - partialTicks + 1.0F;
        float g = f / stack.getUseDuration();
        if (g < 0.8F) {
            float h = Mth.abs(Mth.cos(f / 4.0F * (float) Math.PI) * 0.1F);
            matrixStack.translate(0.0, h, 0.0);
        }

        float i = 1.0F - (float)Math.pow(g, 27.0);
        int j = hand == HumanoidArm.RIGHT ? 1 : -1;
        matrixStack.translate(i * 0.6F * j, i * -0.5F, i * 0.0F);
        matrixStack.mulPose(Vector3f.YP.rotationDegrees(j * i * 90.0F));
        matrixStack.mulPose(Vector3f.XP.rotationDegrees(i * 10.0F));
        matrixStack.mulPose(Vector3f.ZP.rotationDegrees(j * i * 30.0F));
    }

    private void applyItemArmAttackTransform(PoseStack matrixStack, HumanoidArm hand, float swingProgress) {
        int i = hand == HumanoidArm.RIGHT ? 1 : -1;
        float f = Mth.sin(swingProgress * swingProgress * (float) Math.PI);
        matrixStack.mulPose(Vector3f.YP.rotationDegrees(i * (45.0F + f * -20.0F)));
        float g = Mth.sin(Mth.sqrt(swingProgress) * (float) Math.PI);
        matrixStack.mulPose(Vector3f.ZP.rotationDegrees(i * g * -20.0F));
        matrixStack.mulPose(Vector3f.XP.rotationDegrees(g * -80.0F));
        matrixStack.mulPose(Vector3f.YP.rotationDegrees(i * -45.0F));
    }

    private void applyItemArmTransform(PoseStack matrixStack, HumanoidArm hand, float equippedProg) {
        int i = hand == HumanoidArm.RIGHT ? 1 : -1;
        matrixStack.translate(i * 0.56F, -0.52F + equippedProg * -0.6F, -0.72F);
    }

    public void renderHandsWithItems(
        float partialTicks, PoseStack matrixStack, MultiBufferSource.BufferSource buffer, LocalPlayer playerEntity, int combinedLight
    ) {
        float f = playerEntity.getAttackAnim(partialTicks);
        InteractionHand interactionHand = MoreObjects.firstNonNull(playerEntity.swingingArm, InteractionHand.MAIN_HAND);
        float g = Mth.lerp(partialTicks, playerEntity.xRotO, playerEntity.getXRot());
        ItemInHandRenderer.HandRenderSelection handRenderSelection = evaluateWhichHandsToRender(playerEntity);
        float h = Mth.lerp(partialTicks, playerEntity.xBobO, playerEntity.xBob);
        float i = Mth.lerp(partialTicks, playerEntity.yBobO, playerEntity.yBob);
        matrixStack.mulPose(Vector3f.XP.rotationDegrees((playerEntity.getViewXRot(partialTicks) - h) * 0.1F));
        matrixStack.mulPose(Vector3f.YP.rotationDegrees((playerEntity.getViewYRot(partialTicks) - i) * 0.1F));
        if (handRenderSelection.renderMainHand) {
            float j = interactionHand == InteractionHand.MAIN_HAND ? f : 0.0F;
            float k = 1.0F - Mth.lerp(partialTicks, this.oMainHandHeight, this.mainHandHeight);
            this.renderArmWithItem(playerEntity, partialTicks, g, InteractionHand.MAIN_HAND, j, this.mainHandItem, k, matrixStack, buffer, combinedLight);
        }

        if (handRenderSelection.renderOffHand) {
            float l = interactionHand == InteractionHand.OFF_HAND ? f : 0.0F;
            float m = 1.0F - Mth.lerp(partialTicks, this.oOffHandHeight, this.offHandHeight);
            this.renderArmWithItem(playerEntity, partialTicks, g, InteractionHand.OFF_HAND, l, this.offHandItem, m, matrixStack, buffer, combinedLight);
        }

        buffer.endBatch();
    }

    @VisibleForTesting
    static ItemInHandRenderer.HandRenderSelection evaluateWhichHandsToRender(LocalPlayer player) {
        ItemStack itemStack = player.getMainHandItem();
        ItemStack itemStack2 = player.getOffhandItem();
        boolean bl = itemStack.is(Items.BOW) || itemStack2.is(Items.BOW);
        boolean bl2 = itemStack.is(Items.CROSSBOW) || itemStack2.is(Items.CROSSBOW);
        if (!bl && !bl2) {
            return ItemInHandRenderer.HandRenderSelection.RENDER_BOTH_HANDS;
        } else if (player.isUsingItem()) {
            return selectionUsingItemWhileHoldingBowLike(player);
        } else {
            return isChargedCrossbow(itemStack)
                ? ItemInHandRenderer.HandRenderSelection.RENDER_MAIN_HAND_ONLY
                : ItemInHandRenderer.HandRenderSelection.RENDER_BOTH_HANDS;
        }
    }

    private static ItemInHandRenderer.HandRenderSelection selectionUsingItemWhileHoldingBowLike(LocalPlayer player) {
        ItemStack itemStack = player.getUseItem();
        InteractionHand interactionHand = player.getUsedItemHand();
        if (!itemStack.is(Items.BOW) && !itemStack.is(Items.CROSSBOW)) {
            return interactionHand == InteractionHand.MAIN_HAND && isChargedCrossbow(player.getOffhandItem())
                ? ItemInHandRenderer.HandRenderSelection.RENDER_MAIN_HAND_ONLY
                : ItemInHandRenderer.HandRenderSelection.RENDER_BOTH_HANDS;
        } else {
            return ItemInHandRenderer.HandRenderSelection.onlyForHand(interactionHand);
        }
    }

    private static boolean isChargedCrossbow(ItemStack stack) {
        return stack.is(Items.CROSSBOW) && CrossbowItem.isCharged(stack);
    }

    private void renderArmWithItem(
        AbstractClientPlayer player,
        float partialTicks,
        float pitch,
        InteractionHand hand,
        float swingProgress,
        ItemStack stack,
        float equippedProgress,
        PoseStack matrixStack,
        MultiBufferSource buffer,
        int combinedLight
    ) {
        if (!player.isScoping()) {
            boolean bl = hand == InteractionHand.MAIN_HAND;
            HumanoidArm humanoidArm = bl ? player.getMainArm() : player.getMainArm().getOpposite();
            matrixStack.pushPose();
            if (stack.isEmpty()) {
                if (bl && !player.isInvisible()) {
                    this.renderPlayerArm(matrixStack, buffer, combinedLight, equippedProgress, swingProgress, humanoidArm);
                }
            } else if (stack.is(Items.FILLED_MAP)) {
                if (bl && this.offHandItem.isEmpty()) {
                    this.renderTwoHandedMap(matrixStack, buffer, combinedLight, pitch, equippedProgress, swingProgress);
                } else {
                    this.renderOneHandedMap(matrixStack, buffer, combinedLight, equippedProgress, humanoidArm, swingProgress, stack);
                }
            } else if (stack.is(Items.CROSSBOW)) {
                boolean bl2 = CrossbowItem.isCharged(stack);
                boolean bl3 = humanoidArm == HumanoidArm.RIGHT;
                int i = bl3 ? 1 : -1;
                if (player.isUsingItem() && player.getUseItemRemainingTicks() > 0 && player.getUsedItemHand() == hand) {
                    this.applyItemArmTransform(matrixStack, humanoidArm, equippedProgress);
                    matrixStack.translate(i * -0.4785682F, -0.094387F, 0.05731531F);
                    matrixStack.mulPose(Vector3f.XP.rotationDegrees(-11.935F));
                    matrixStack.mulPose(Vector3f.YP.rotationDegrees(i * 65.3F));
                    matrixStack.mulPose(Vector3f.ZP.rotationDegrees(i * -9.785F));
                    float f = stack.getUseDuration() - (this.minecraft.player.getUseItemRemainingTicks() - partialTicks + 1.0F);
                    float g = f / CrossbowItem.getChargeDuration(stack);
                    if (g > 1.0F) {
                        g = 1.0F;
                    }

                    if (g > 0.1F) {
                        float h = Mth.sin((f - 0.1F) * 1.3F);
                        float j = g - 0.1F;
                        float k = h * j;
                        matrixStack.translate(k * 0.0F, k * 0.004F, k * 0.0F);
                    }

                    matrixStack.translate(g * 0.0F, g * 0.0F, g * 0.04F);
                    matrixStack.scale(1.0F, 1.0F, 1.0F + g * 0.2F);
                    matrixStack.mulPose(Vector3f.YN.rotationDegrees(i * 45.0F));
                } else {
                    float l = -0.4F * Mth.sin(Mth.sqrt(swingProgress) * (float) Math.PI);
                    float m = 0.2F * Mth.sin(Mth.sqrt(swingProgress) * (float) (Math.PI * 2));
                    float n = -0.2F * Mth.sin(swingProgress * (float) Math.PI);
                    matrixStack.translate(i * l, m, n);
                    this.applyItemArmTransform(matrixStack, humanoidArm, equippedProgress);
                    this.applyItemArmAttackTransform(matrixStack, humanoidArm, swingProgress);
                    if (bl2 && swingProgress < 0.001F && bl) {
                        matrixStack.translate(i * -0.641864F, 0.0, 0.0);
                        matrixStack.mulPose(Vector3f.YP.rotationDegrees(i * 10.0F));
                    }
                }

                this.renderItem(
                    player,
                    stack,
                    bl3 ? ItemTransforms.TransformType.FIRST_PERSON_RIGHT_HAND : ItemTransforms.TransformType.FIRST_PERSON_LEFT_HAND,
                    !bl3,
                    matrixStack,
                    buffer,
                    combinedLight
                );
            } else {
                boolean bl4 = humanoidArm == HumanoidArm.RIGHT;
                if (player.isUsingItem() && player.getUseItemRemainingTicks() > 0 && player.getUsedItemHand() == hand) {
                    int o = bl4 ? 1 : -1;
                    switch (stack.getUseAnimation()) {
                        case NONE:
                            this.applyItemArmTransform(matrixStack, humanoidArm, equippedProgress);
                            break;
                        case EAT:
                        case DRINK:
                            this.applyEatTransform(matrixStack, partialTicks, humanoidArm, stack);
                            this.applyItemArmTransform(matrixStack, humanoidArm, equippedProgress);
                            break;
                        case BLOCK:
                            this.applyItemArmTransform(matrixStack, humanoidArm, equippedProgress);
                            break;
                        case BOW:
                            this.applyItemArmTransform(matrixStack, humanoidArm, equippedProgress);
                            matrixStack.translate(o * -0.2785682F, 0.18344387F, 0.15731531F);
                            matrixStack.mulPose(Vector3f.XP.rotationDegrees(-13.935F));
                            matrixStack.mulPose(Vector3f.YP.rotationDegrees(o * 35.3F));
                            matrixStack.mulPose(Vector3f.ZP.rotationDegrees(o * -9.785F));
                            float p = stack.getUseDuration() - (this.minecraft.player.getUseItemRemainingTicks() - partialTicks + 1.0F);
                            float q = p / 20.0F;
                            q = (q * q + q * 2.0F) / 3.0F;
                            if (q > 1.0F) {
                                q = 1.0F;
                            }

                            if (q > 0.1F) {
                                float r = Mth.sin((p - 0.1F) * 1.3F);
                                float s = q - 0.1F;
                                float t = r * s;
                                matrixStack.translate(t * 0.0F, t * 0.004F, t * 0.0F);
                            }

                            matrixStack.translate(q * 0.0F, q * 0.0F, q * 0.04F);
                            matrixStack.scale(1.0F, 1.0F, 1.0F + q * 0.2F);
                            matrixStack.mulPose(Vector3f.YN.rotationDegrees(o * 45.0F));
                            break;
                        case SPEAR:
                            this.applyItemArmTransform(matrixStack, humanoidArm, equippedProgress);
                            matrixStack.translate(o * -0.5F, 0.7F, 0.1F);
                            matrixStack.mulPose(Vector3f.XP.rotationDegrees(-55.0F));
                            matrixStack.mulPose(Vector3f.YP.rotationDegrees(o * 35.3F));
                            matrixStack.mulPose(Vector3f.ZP.rotationDegrees(o * -9.785F));
                            float u = stack.getUseDuration() - (this.minecraft.player.getUseItemRemainingTicks() - partialTicks + 1.0F);
                            float v = u / 10.0F;
                            if (v > 1.0F) {
                                v = 1.0F;
                            }

                            if (v > 0.1F) {
                                float w = Mth.sin((u - 0.1F) * 1.3F);
                                float x = v - 0.1F;
                                float y = w * x;
                                matrixStack.translate(y * 0.0F, y * 0.004F, y * 0.0F);
                            }

                            matrixStack.translate(0.0, 0.0, v * 0.2F);
                            matrixStack.scale(1.0F, 1.0F, 1.0F + v * 0.2F);
                            matrixStack.mulPose(Vector3f.YN.rotationDegrees(o * 45.0F));
                    }
                } else if (player.isAutoSpinAttack()) {
                    this.applyItemArmTransform(matrixStack, humanoidArm, equippedProgress);
                    int z = bl4 ? 1 : -1;
                    matrixStack.translate(z * -0.4F, 0.8F, 0.3F);
                    matrixStack.mulPose(Vector3f.YP.rotationDegrees(z * 65.0F));
                    matrixStack.mulPose(Vector3f.ZP.rotationDegrees(z * -85.0F));
                } else {
                    float ab = -0.4F * Mth.sin(Mth.sqrt(swingProgress) * (float) Math.PI);
                    float bb = 0.2F * Mth.sin(Mth.sqrt(swingProgress) * (float) (Math.PI * 2));
                    float cb = -0.2F * Mth.sin(swingProgress * (float) Math.PI);
                    int db = bl4 ? 1 : -1;
                    matrixStack.translate(db * ab, bb, cb);
                    this.applyItemArmTransform(matrixStack, humanoidArm, equippedProgress);
                    this.applyItemArmAttackTransform(matrixStack, humanoidArm, swingProgress);
                }

                this.renderItem(
                    player,
                    stack,
                    bl4 ? ItemTransforms.TransformType.FIRST_PERSON_RIGHT_HAND : ItemTransforms.TransformType.FIRST_PERSON_LEFT_HAND,
                    !bl4,
                    matrixStack,
                    buffer,
                    combinedLight
                );
            }

            matrixStack.popPose();
        }
    }

    public void tick() {
        this.oMainHandHeight = this.mainHandHeight;
        this.oOffHandHeight = this.offHandHeight;
        LocalPlayer localPlayer = this.minecraft.player;
        ItemStack itemStack = localPlayer.getMainHandItem();
        ItemStack itemStack2 = localPlayer.getOffhandItem();
        if (ItemStack.matches(this.mainHandItem, itemStack)) {
            this.mainHandItem = itemStack;
        }

        if (ItemStack.matches(this.offHandItem, itemStack2)) {
            this.offHandItem = itemStack2;
        }

        if (localPlayer.isHandsBusy()) {
            this.mainHandHeight = Mth.clamp(this.mainHandHeight - 0.4F, 0.0F, 1.0F);
            this.offHandHeight = Mth.clamp(this.offHandHeight - 0.4F, 0.0F, 1.0F);
        } else {
            float f = localPlayer.getAttackStrengthScale(1.0F);
            this.mainHandHeight = this.mainHandHeight + Mth.clamp((this.mainHandItem == itemStack ? f * f * f : 0.0F) - this.mainHandHeight, -0.4F, 0.4F);
            this.offHandHeight = this.offHandHeight + Mth.clamp((this.offHandItem == itemStack2 ? 1 : 0) - this.offHandHeight, -0.4F, 0.4F);
        }

        if (this.mainHandHeight < 0.1F) {
            this.mainHandItem = itemStack;
        }

        if (this.offHandHeight < 0.1F) {
            this.offHandItem = itemStack2;
        }
    }

    public void itemUsed(InteractionHand hand) {
        if (hand == InteractionHand.MAIN_HAND) {
            this.mainHandHeight = 0.0F;
        } else {
            this.offHandHeight = 0.0F;
        }
    }

    @Environment(EnvType.CLIENT)
    @VisibleForTesting
    enum HandRenderSelection {
        RENDER_BOTH_HANDS(true, true),
        RENDER_MAIN_HAND_ONLY(true, false),
        RENDER_OFF_HAND_ONLY(false, true);

        final boolean renderMainHand;
        final boolean renderOffHand;

        HandRenderSelection(boolean renderMainHand, boolean renderOffHand) {
            this.renderMainHand = renderMainHand;
            this.renderOffHand = renderOffHand;
        }

        public static ItemInHandRenderer.HandRenderSelection onlyForHand(InteractionHand hand) {
            return hand == InteractionHand.MAIN_HAND ? RENDER_MAIN_HAND_ONLY : RENDER_OFF_HAND_ONLY;
        }
    }
}

