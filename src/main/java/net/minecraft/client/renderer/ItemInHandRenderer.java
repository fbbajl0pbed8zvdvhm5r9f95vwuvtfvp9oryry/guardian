package net.minecraft.client.renderer;

import com.google.common.base.MoreObjects;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;
import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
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
    private static final ResourceLocation MAP_BACKGROUND_LOCATION = new ResourceLocation("textures/map/map_background.png");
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

    public void renderItem(LivingEntity livingEntity, ItemStack itemStack, ItemTransforms.TransformType transformType, boolean bl, PoseStack poseStack, MultiBufferSource multiBufferSource) {
        if (!itemStack.isEmpty()) {
            this.itemRenderer.renderStatic(livingEntity, itemStack, transformType, bl, poseStack, multiBufferSource, livingEntity.level, livingEntity.getLightColor());
        }
    }

    private float calculateMapTilt(float f) {
        float g = 1.0F - f / 45.0F + 0.1F;
        g = Mth.clamp(g, 0.0F, 1.0F);
        g = -Mth.cos(g * 3.1415927F) * 0.5F + 0.5F;
        return g;
    }

    private void renderMapHand(PoseStack poseStack, MultiBufferSource multiBufferSource, HumanoidArm humanoidArm) {
        this.minecraft.getTextureManager().bind(this.minecraft.player.getSkinTextureLocation());
        PlayerRenderer playerRenderer = (PlayerRenderer)this.entityRenderDispatcher.getRenderer(this.minecraft.player);
        poseStack.pushPose();
        float f = humanoidArm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
        poseStack.mulPose(Vector3f.YP.rotation(92.0F, true));
        poseStack.mulPose(Vector3f.XP.rotation(45.0F, true));
        poseStack.mulPose(Vector3f.ZP.rotation(f * -41.0F, true));
        poseStack.translate((double)(f * 0.3F), -1.100000023841858, 0.44999998807907104);
        if (humanoidArm == HumanoidArm.RIGHT) {
            playerRenderer.renderRightHand(poseStack, multiBufferSource, this.minecraft.player);
        } else {
            playerRenderer.renderLeftHand(poseStack, multiBufferSource, this.minecraft.player);
        }

        poseStack.popPose();
    }

    private void renderOneHandedMap(PoseStack poseStack, MultiBufferSource multiBufferSource, float f, HumanoidArm humanoidArm, float g, ItemStack itemStack) {
        float h = humanoidArm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
        poseStack.translate((double)(h * 0.125F), -0.125, 0.0);
        if (!this.minecraft.player.isInvisible()) {
            poseStack.pushPose();
            poseStack.mulPose(Vector3f.ZP.rotation(h * 10.0F, true));
            this.renderPlayerArm(poseStack, multiBufferSource, f, g, humanoidArm);
            poseStack.popPose();
        }

        poseStack.pushPose();
        poseStack.translate((double)(h * 0.51F), (double)(-0.08F + f * -1.2F), -0.75);
        float i = Mth.sqrt(g);
        float j = Mth.sin(i * 3.1415927F);
        float k = -0.5F * j;
        float l = 0.4F * Mth.sin(i * 6.2831855F);
        float m = -0.3F * Mth.sin(g * 3.1415927F);
        poseStack.translate((double)(h * k), (double)(l - 0.3F * j), (double)m);
        poseStack.mulPose(Vector3f.XP.rotation(j * -45.0F, true));
        poseStack.mulPose(Vector3f.YP.rotation(h * j * -30.0F, true));
        this.renderMap(poseStack, multiBufferSource, itemStack);
        poseStack.popPose();
    }

    private void renderTwoHandedMap(PoseStack poseStack, MultiBufferSource multiBufferSource, float f, float g, float h) {
        float i = Mth.sqrt(h);
        float j = -0.2F * Mth.sin(h * 3.1415927F);
        float k = -0.4F * Mth.sin(i * 3.1415927F);
        poseStack.translate(0.0, (double)(-j / 2.0F), (double)k);
        float l = this.calculateMapTilt(f);
        poseStack.translate(0.0, (double)(0.04F + g * -1.2F + l * -0.5F), -0.7200000286102295);
        poseStack.mulPose(Vector3f.XP.rotation(l * -85.0F, true));
        if (!this.minecraft.player.isInvisible()) {
            poseStack.pushPose();
            poseStack.mulPose(Vector3f.YP.rotation(90.0F, true));
            this.renderMapHand(poseStack, multiBufferSource, HumanoidArm.RIGHT);
            this.renderMapHand(poseStack, multiBufferSource, HumanoidArm.LEFT);
            poseStack.popPose();
        }

        float m = Mth.sin(i * 3.1415927F);
        poseStack.mulPose(Vector3f.XP.rotation(m * 20.0F, true));
        poseStack.scale(2.0F, 2.0F, 2.0F);
        this.renderMap(poseStack, multiBufferSource, this.mainHandItem);
    }

    private void renderMap(PoseStack poseStack, MultiBufferSource multiBufferSource, ItemStack itemStack) {
        poseStack.mulPose(Vector3f.YP.rotation(180.0F, true));
        poseStack.mulPose(Vector3f.ZP.rotation(180.0F, true));
        poseStack.scale(0.38F, 0.38F, 0.38F);
        this.minecraft.getTextureManager().bind(MAP_BACKGROUND_LOCATION);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();
        poseStack.translate(-0.5, -0.5, 0.0);
        poseStack.scale(0.0078125F, 0.0078125F, 0.0078125F);
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
        Matrix4f matrix4f = poseStack.getPose();
        bufferBuilder.vertex(matrix4f, -7.0F, 135.0F, 0.0F).uv(0.0F, 1.0F).endVertex();
        bufferBuilder.vertex(matrix4f, 135.0F, 135.0F, 0.0F).uv(1.0F, 1.0F).endVertex();
        bufferBuilder.vertex(matrix4f, 135.0F, -7.0F, 0.0F).uv(1.0F, 0.0F).endVertex();
        bufferBuilder.vertex(matrix4f, -7.0F, -7.0F, 0.0F).uv(0.0F, 0.0F).endVertex();
        tesselator.end();
        MapItemSavedData mapItemSavedData = MapItem.getOrCreateSavedData(itemStack, this.minecraft.level);
        if (mapItemSavedData != null) {
            this.minecraft.gameRenderer.getMapRenderer().render(poseStack, multiBufferSource, mapItemSavedData, false);
        }

    }

    private void renderPlayerArm(PoseStack poseStack, MultiBufferSource multiBufferSource, float f, float g, HumanoidArm humanoidArm) {
        boolean bl = humanoidArm != HumanoidArm.LEFT;
        float h = bl ? 1.0F : -1.0F;
        float i = Mth.sqrt(g);
        float j = -0.3F * Mth.sin(i * 3.1415927F);
        float k = 0.4F * Mth.sin(i * 6.2831855F);
        float l = -0.4F * Mth.sin(g * 3.1415927F);
        poseStack.translate((double)(h * (j + 0.64000005F)), (double)(k + -0.6F + f * -0.6F), (double)(l + -0.71999997F));
        poseStack.mulPose(Vector3f.YP.rotation(h * 45.0F, true));
        float m = Mth.sin(g * g * 3.1415927F);
        float n = Mth.sin(i * 3.1415927F);
        poseStack.mulPose(Vector3f.YP.rotation(h * n * 70.0F, true));
        poseStack.mulPose(Vector3f.ZP.rotation(h * m * -20.0F, true));
        AbstractClientPlayer abstractClientPlayer = this.minecraft.player;
        this.minecraft.getTextureManager().bind(abstractClientPlayer.getSkinTextureLocation());
        poseStack.translate((double)(h * -1.0F), 3.5999999046325684, 3.5);
        poseStack.mulPose(Vector3f.ZP.rotation(h * 120.0F, true));
        poseStack.mulPose(Vector3f.XP.rotation(200.0F, true));
        poseStack.mulPose(Vector3f.YP.rotation(h * -135.0F, true));
        poseStack.translate((double)(h * 5.6F), 0.0, 0.0);
        PlayerRenderer playerRenderer = (PlayerRenderer)this.entityRenderDispatcher.getRenderer(abstractClientPlayer);
        if (bl) {
            playerRenderer.renderRightHand(poseStack, multiBufferSource, abstractClientPlayer);
        } else {
            playerRenderer.renderLeftHand(poseStack, multiBufferSource, abstractClientPlayer);
        }

    }

    private void applyEatTransform(PoseStack poseStack, float f, HumanoidArm humanoidArm, ItemStack itemStack) {
        float g = (float)this.minecraft.player.getUseItemRemainingTicks() - f + 1.0F;
        float h = g / (float)itemStack.getUseDuration();
        float j;
        if (h < 0.8F) {
            j = Mth.abs(Mth.cos(g / 4.0F * 3.1415927F) * 0.1F);
            poseStack.translate(0.0, (double)j, 0.0);
        }

        j = 1.0F - (float)Math.pow((double)h, 27.0);
        int k = humanoidArm == HumanoidArm.RIGHT ? 1 : -1;
        poseStack.translate((double)(j * 0.6F * (float)k), (double)(j * -0.5F), (double)(j * 0.0F));
        poseStack.mulPose(Vector3f.YP.rotation((float)k * j * 90.0F, true));
        poseStack.mulPose(Vector3f.XP.rotation(j * 10.0F, true));
        poseStack.mulPose(Vector3f.ZP.rotation((float)k * j * 30.0F, true));
    }

    private void applyItemArmAttackTransform(PoseStack poseStack, HumanoidArm humanoidArm, float f) {
        int i = humanoidArm == HumanoidArm.RIGHT ? 1 : -1;
        float g = Mth.sin(f * f * 3.1415927F);
        poseStack.mulPose(Vector3f.YP.rotation((float)i * (45.0F + g * -20.0F), true));
        float h = Mth.sin(Mth.sqrt(f) * 3.1415927F);
        poseStack.mulPose(Vector3f.ZP.rotation((float)i * h * -20.0F, true));
        poseStack.mulPose(Vector3f.XP.rotation(h * -80.0F, true));
        poseStack.mulPose(Vector3f.YP.rotation((float)i * -45.0F, true));
    }

    private void applyItemArmTransform(PoseStack poseStack, HumanoidArm humanoidArm, float f) {
        int i = humanoidArm == HumanoidArm.RIGHT ? 1 : -1;
        poseStack.translate((double)((float)i * 0.56F), (double)(-0.52F + f * -0.6F), -0.7200000286102295);
    }

    public void renderHandsWithItems(float f, PoseStack poseStack, MultiBufferSource.BufferSource bufferSource) {
        LocalPlayer localPlayer = this.minecraft.player;
        float g = localPlayer.getAttackAnim(f);
        InteractionHand interactionHand = (InteractionHand)MoreObjects.firstNonNull(localPlayer.swingingArm, InteractionHand.MAIN_HAND);
        float h = Mth.lerp(f, localPlayer.xRotO, localPlayer.xRot);
        boolean bl = true;
        boolean bl2 = true;
        ItemStack itemStack3;
        if (localPlayer.isUsingItem()) {
            itemStack3 = localPlayer.getUseItem();
            if (itemStack3.getItem() == Items.BOW || itemStack3.getItem() == Items.CROSSBOW) {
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
            itemStack3 = localPlayer.getMainHandItem();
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
        poseStack.mulPose(Vector3f.XP.rotation((localPlayer.getViewXRot(f) - i) * 0.1F, true));
        poseStack.mulPose(Vector3f.YP.rotation((localPlayer.getViewYRot(f) - j) * 0.1F, true));
        float n;
        float m;
        if (bl) {
            m = interactionHand == InteractionHand.MAIN_HAND ? g : 0.0F;
            n = 1.0F - Mth.lerp(f, this.oMainHandHeight, this.mainHandHeight);
            this.renderArmWithItem(localPlayer, f, h, InteractionHand.MAIN_HAND, m, this.mainHandItem, n, poseStack, bufferSource);
        }

        if (bl2) {
            m = interactionHand == InteractionHand.OFF_HAND ? g : 0.0F;
            n = 1.0F - Mth.lerp(f, this.oOffHandHeight, this.offHandHeight);
            this.renderArmWithItem(localPlayer, f, h, InteractionHand.OFF_HAND, m, this.offHandItem, n, poseStack, bufferSource);
        }

        bufferSource.endBatch();
    }

    private void renderArmWithItem(AbstractClientPlayer abstractClientPlayer, float f, float g, InteractionHand interactionHand, float h, ItemStack itemStack, float i, PoseStack poseStack, MultiBufferSource multiBufferSource) {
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
                    this.applyItemArmTransform(poseStack, humanoidArm, i);
                    poseStack.translate((double)((float)j * -0.4785682F), -0.0943870022892952, 0.05731530860066414);
                    poseStack.mulPose(Vector3f.XP.rotation(-11.935F, true));
                    poseStack.mulPose(Vector3f.YP.rotation((float)j * 65.3F, true));
                    poseStack.mulPose(Vector3f.ZP.rotation((float)j * -9.785F, true));
                    z = (float)itemStack.getUseDuration() - ((float)this.minecraft.player.getUseItemRemainingTicks() - f + 1.0F);
                    ab = z / (float)CrossbowItem.getChargeDuration(itemStack);
                    if (ab > 1.0F) {
                        ab = 1.0F;
                    }

                    if (ab > 0.1F) {
                        bb = Mth.sin((z - 0.1F) * 1.3F);
                        cb = ab - 0.1F;
                        float o = bb * cb;
                        poseStack.translate((double)(o * 0.0F), (double)(o * 0.004F), (double)(o * 0.0F));
                    }

                    poseStack.translate((double)(ab * 0.0F), (double)(ab * 0.0F), (double)(ab * 0.04F));
                    poseStack.scale(1.0F, 1.0F, 1.0F + ab * 0.2F);
                    poseStack.mulPose(Vector3f.YN.rotation((float)j * 45.0F, true));
                } else {
                    z = -0.4F * Mth.sin(Mth.sqrt(h) * 3.1415927F);
                    ab = 0.2F * Mth.sin(Mth.sqrt(h) * 6.2831855F);
                    bb = -0.2F * Mth.sin(h * 3.1415927F);
                    poseStack.translate((double)((float)j * z), (double)ab, (double)bb);
                    this.applyItemArmTransform(poseStack, humanoidArm, i);
                    this.applyItemArmAttackTransform(poseStack, humanoidArm, h);
                    if (bl4 && h < 0.001F) {
                        poseStack.translate((double)((float)j * -0.641864F), 0.0, 0.0);
                        poseStack.mulPose(Vector3f.YP.rotation((float)j * 10.0F, true));
                    }
                }

                this.renderItem(abstractClientPlayer, itemStack, bl3 ? ItemTransforms.TransformType.FIRST_PERSON_RIGHT_HAND : ItemTransforms.TransformType.FIRST_PERSON_LEFT_HAND, !bl3, poseStack, multiBufferSource);
            } else {
                bl4 = humanoidArm == HumanoidArm.RIGHT;
                int s;
                float y;
                if (abstractClientPlayer.isUsingItem() && abstractClientPlayer.getUseItemRemainingTicks() > 0 && abstractClientPlayer.getUsedItemHand() == interactionHand) {
                    s = bl4 ? 1 : -1;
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
                            poseStack.translate((double)((float)s * -0.2785682F), 0.18344387412071228, 0.15731531381607056);
                            poseStack.mulPose(Vector3f.XP.rotation(-13.935F, true));
                            poseStack.mulPose(Vector3f.YP.rotation((float)s * 35.3F, true));
                            poseStack.mulPose(Vector3f.ZP.rotation((float)s * -9.785F, true));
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
                                poseStack.translate((double)(cb * 0.0F), (double)(cb * 0.004F), (double)(cb * 0.0F));
                            }

                            poseStack.translate((double)(z * 0.0F), (double)(z * 0.0F), (double)(z * 0.04F));
                            poseStack.scale(1.0F, 1.0F, 1.0F + z * 0.2F);
                            poseStack.mulPose(Vector3f.YN.rotation((float)s * 45.0F, true));
                            break;
                        case SPEAR:
                            this.applyItemArmTransform(poseStack, humanoidArm, i);
                            poseStack.translate((double)((float)s * -0.5F), 0.699999988079071, 0.10000000149011612);
                            poseStack.mulPose(Vector3f.XP.rotation(-55.0F, true));
                            poseStack.mulPose(Vector3f.YP.rotation((float)s * 35.3F, true));
                            poseStack.mulPose(Vector3f.ZP.rotation((float)s * -9.785F, true));
                            y = (float)itemStack.getUseDuration() - ((float)this.minecraft.player.getUseItemRemainingTicks() - f + 1.0F);
                            z = y / 10.0F;
                            if (z > 1.0F) {
                                z = 1.0F;
                            }

                            if (z > 0.1F) {
                                ab = Mth.sin((y - 0.1F) * 1.3F);
                                bb = z - 0.1F;
                                cb = ab * bb;
                                poseStack.translate((double)(cb * 0.0F), (double)(cb * 0.004F), (double)(cb * 0.0F));
                            }

                            poseStack.translate(0.0, 0.0, (double)(z * 0.2F));
                            poseStack.scale(1.0F, 1.0F, 1.0F + z * 0.2F);
                            poseStack.mulPose(Vector3f.YN.rotation((float)s * 45.0F, true));
                    }
                } else if (abstractClientPlayer.isAutoSpinAttack()) {
                    this.applyItemArmTransform(poseStack, humanoidArm, i);
                    s = bl4 ? 1 : -1;
                    poseStack.translate((double)((float)s * -0.4F), 0.800000011920929, 0.30000001192092896);
                    poseStack.mulPose(Vector3f.YP.rotation((float)s * 65.0F, true));
                    poseStack.mulPose(Vector3f.ZP.rotation((float)s * -85.0F, true));
                } else {
                    float eb = -0.4F * Mth.sin(Mth.sqrt(h) * 3.1415927F);
                    y = 0.2F * Mth.sin(Mth.sqrt(h) * 6.2831855F);
                    z = -0.2F * Mth.sin(h * 3.1415927F);
                    int hb = bl4 ? 1 : -1;
                    poseStack.translate((double)((float)hb * eb), (double)y, (double)z);
                    this.applyItemArmTransform(poseStack, humanoidArm, i);
                    this.applyItemArmAttackTransform(poseStack, humanoidArm, h);
                }

                this.renderItem(abstractClientPlayer, itemStack, bl4 ? ItemTransforms.TransformType.FIRST_PERSON_RIGHT_HAND : ItemTransforms.TransformType.FIRST_PERSON_LEFT_HAND, !bl4, poseStack, multiBufferSource);
            }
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

