package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.Model;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.MaterialSet;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public abstract class AbstractSignRenderer implements BlockEntityRenderer<SignBlockEntity> {
    private static final int BLACK_TEXT_OUTLINE_COLOR = -988212;
    private static final int OUTLINE_RENDER_DISTANCE = Mth.square(16);
    private final Font font;
    private final MaterialSet materials;

    public AbstractSignRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.font();
        this.materials = context.materials();
    }

    protected abstract Model.Simple getSignModel(BlockState blockState, WoodType woodType);

    protected abstract Material getSignMaterial(WoodType woodType);

    protected abstract float getSignModelRenderScale();

    protected abstract float getSignTextRenderScale();

    protected abstract Vec3 getTextOffset();

    protected abstract void translateSign(PoseStack poseStack, float f, BlockState blockState);

    public void submit(
        SignBlockEntity signBlockEntity,
        float f,
        PoseStack poseStack,
        int i,
        int j,
        Vec3 vec3,
        @Nullable ModelFeatureRenderer.CrumblingOverlay crumblingOverlay,
        SubmitNodeCollector submitNodeCollector
    ) {
        BlockState blockState = signBlockEntity.getBlockState();
        SignBlock signBlock = (SignBlock)blockState.getBlock();
        Model.Simple simple = this.getSignModel(blockState, signBlock.type());
        this.submitSignWithText(signBlockEntity, poseStack, i, j, blockState, signBlock, signBlock.type(), simple, crumblingOverlay, submitNodeCollector);
    }

    private void submitSignWithText(
        SignBlockEntity signBlockEntity,
        PoseStack poseStack,
        int i,
        int j,
        BlockState blockState,
        SignBlock signBlock,
        WoodType woodType,
        Model.Simple simple,
        @Nullable ModelFeatureRenderer.CrumblingOverlay crumblingOverlay,
        SubmitNodeCollector submitNodeCollector
    ) {
        poseStack.pushPose();
        this.translateSign(poseStack, -signBlock.getYRotationDegrees(blockState), blockState);
        this.submitSign(poseStack, i, j, woodType, simple, crumblingOverlay, submitNodeCollector);
        this.submitSignText(
            signBlockEntity.getBlockPos(),
            signBlockEntity.getFrontText(),
            poseStack,
            submitNodeCollector,
            i,
            signBlockEntity.getTextLineHeight(),
            signBlockEntity.getMaxTextLineWidth(),
            true
        );
        this.submitSignText(
            signBlockEntity.getBlockPos(),
            signBlockEntity.getBackText(),
            poseStack,
            submitNodeCollector,
            i,
            signBlockEntity.getTextLineHeight(),
            signBlockEntity.getMaxTextLineWidth(),
            false
        );
        poseStack.popPose();
    }

    protected void submitSign(
        PoseStack poseStack,
        int i,
        int j,
        WoodType woodType,
        Model.Simple simple,
        @Nullable ModelFeatureRenderer.CrumblingOverlay crumblingOverlay,
        SubmitNodeCollector submitNodeCollector
    ) {
        poseStack.pushPose();
        float f = this.getSignModelRenderScale();
        poseStack.scale(f, -f, -f);
        Material material = this.getSignMaterial(woodType);
        RenderType renderType = material.renderType(simple::renderType);
        submitNodeCollector.submitModel(simple, Unit.INSTANCE, poseStack, renderType, i, j, -1, this.materials.get(material), 0, crumblingOverlay);
        poseStack.popPose();
    }

    private void submitSignText(
        BlockPos blockPos, SignText signText, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int i, int j, int k, boolean bl
    ) {
        poseStack.pushPose();
        this.translateSignText(poseStack, bl, this.getTextOffset());
        int l = getDarkColor(signText);
        int m = 4 * j / 2;
        FormattedCharSequence[] formattedCharSequences = signText.getRenderMessages(Minecraft.getInstance().isTextFilteringEnabled(), component -> {
            List<FormattedCharSequence> list = this.font.split(component, k);
            return list.isEmpty() ? FormattedCharSequence.EMPTY : list.get(0);
        });
        int n;
        boolean bl2;
        int o;
        if (signText.hasGlowingText()) {
            n = signText.getColor().getTextColor();
            bl2 = isOutlineVisible(blockPos, n);
            o = 15728880;
        } else {
            n = l;
            bl2 = false;
            o = i;
        }

        for (int r = 0; r < 4; r++) {
            FormattedCharSequence formattedCharSequence = formattedCharSequences[r];
            float f = -this.font.width(formattedCharSequence) / 2;
            submitNodeCollector.submitText(poseStack, f, r * j - m, formattedCharSequence, false, Font.DisplayMode.POLYGON_OFFSET, o, n, 0, bl2 ? l : 0);
        }

        poseStack.popPose();
    }

    private void translateSignText(PoseStack poseStack, boolean bl, Vec3 vec3) {
        if (!bl) {
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        }

        float f = 0.015625F * this.getSignTextRenderScale();
        poseStack.translate(vec3);
        poseStack.scale(f, -f, f);
    }

    private static boolean isOutlineVisible(BlockPos blockPos, int i) {
        if (i == DyeColor.BLACK.getTextColor()) {
            return true;
        }

        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer localPlayer = minecraft.player;
        if (localPlayer != null && minecraft.options.getCameraType().isFirstPerson() && localPlayer.isScoping()) {
            return true;
        }

        Entity entity = minecraft.getCameraEntity();
        return entity != null && entity.distanceToSqr(Vec3.atCenterOf(blockPos)) < OUTLINE_RENDER_DISTANCE;
    }

    public static int getDarkColor(SignText signText) {
        int i = signText.getColor().getTextColor();
        return i == DyeColor.BLACK.getTextColor() && signText.hasGlowingText() ? -988212 : ARGB.scaleRGB(i, 0.4F);
    }
}

