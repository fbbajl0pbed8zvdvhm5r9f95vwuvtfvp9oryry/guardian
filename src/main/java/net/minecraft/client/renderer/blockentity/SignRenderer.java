package net.minecraft.client.renderer.blockentity;

import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.resources.model.Material;
import net.minecraft.util.FastColor;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class SignRenderer implements BlockEntityRenderer<SignBlockEntity> {
    private static final String STICK = "stick";
    private static final int BLACK_TEXT_OUTLINE_COLOR = -988212;
    private static final int OUTLINE_RENDER_DISTANCE = Mth.square(16);
    private final Map<WoodType, SignRenderer.SignModel> signModels;
    private final Font font;

    public SignRenderer(BlockEntityRendererProvider.Context context) {
        this.signModels = WoodType.values()
            .collect(
                ImmutableMap.toImmutableMap(
                    woodType -> (WoodType)woodType, woodType -> new SignRenderer.SignModel(context.bakeLayer(ModelLayers.createSignModelName(woodType)))
                )
            );
        this.font = context.getFont();
    }

    public void render(SignBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        BlockState blockState = blockEntity.getBlockState();
        poseStack.pushPose();
        float f = 0.6666667F;
        WoodType woodType = SignBlock.getWoodType(blockState.getBlock());
        SignRenderer.SignModel signModel = this.signModels.get(woodType);
        if (blockState.getBlock() instanceof StandingSignBlock) {
            poseStack.translate(0.5F, 0.5F, 0.5F);
            float g = -RotationSegment.convertToDegrees(blockState.getValue(StandingSignBlock.ROTATION));
            poseStack.mulPose(Axis.YP.rotationDegrees(g));
            signModel.stick.visible = true;
        } else {
            poseStack.translate(0.5F, 0.5F, 0.5F);
            float h = -blockState.getValue(WallSignBlock.FACING).toYRot();
            poseStack.mulPose(Axis.YP.rotationDegrees(h));
            poseStack.translate(0.0F, -0.3125F, -0.4375F);
            signModel.stick.visible = false;
        }

        this.renderSign(poseStack, bufferSource, packedLight, packedOverlay, 0.6666667F, woodType, signModel);
        this.renderSignText(blockEntity, poseStack, bufferSource, packedLight, 0.6666667F);
    }

    void renderSign(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay, float scale, WoodType woodType, Model model) {
        poseStack.pushPose();
        poseStack.scale(scale, -scale, -scale);
        Material material = this.getSignMaterial(woodType);
        VertexConsumer vertexConsumer = material.buffer(bufferSource, model::renderType);
        this.renderSignModel(poseStack, packedLight, packedOverlay, model, vertexConsumer);
        poseStack.popPose();
    }

    void renderSignModel(PoseStack poseStack, int packedLight, int packedOverlay, Model model, VertexConsumer vertexConsumer) {
        SignRenderer.SignModel signModel = (SignRenderer.SignModel)model;
        signModel.root.render(poseStack, vertexConsumer, packedLight, packedOverlay);
    }

    Material getSignMaterial(WoodType woodType) {
        return Sheets.getSignMaterial(woodType);
    }

    void renderSignText(SignBlockEntity blockEntity, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, float scale) {
        float f = 0.015625F * scale;
        Vec3 vec3 = this.getTextOffset(scale);
        poseStack.translate(vec3.x, vec3.y, vec3.z);
        poseStack.scale(f, -f, f);
        int i = getDarkColor(blockEntity);
        int j = 4 * blockEntity.getTextLineHeight() / 2;
        FormattedCharSequence[] formattedCharSequences = blockEntity.getRenderMessages(Minecraft.getInstance().isTextFilteringEnabled(), message -> {
            List<FormattedCharSequence> list = this.font.split(message, blockEntity.getMaxTextLineWidth());
            return list.isEmpty() ? FormattedCharSequence.EMPTY : list.get(0);
        });
        int k;
        boolean bl;
        int l;
        if (blockEntity.hasGlowingText()) {
            k = blockEntity.getColor().getTextColor();
            bl = isOutlineVisible(blockEntity, k);
            l = 15728880;
        } else {
            k = i;
            bl = false;
            l = packedLight;
        }

        for (int o = 0; o < 4; o++) {
            FormattedCharSequence formattedCharSequence = formattedCharSequences[o];
            float g = -this.font.width(formattedCharSequence) / 2;
            if (bl) {
                this.font
                    .drawInBatch8xOutline(formattedCharSequence, g, o * blockEntity.getTextLineHeight() - j, k, i, poseStack.last().pose(), bufferSource, l);
            } else {
                this.font
                    .drawInBatch(
                        formattedCharSequence,
                        g,
                        o * blockEntity.getTextLineHeight() - j,
                        k,
                        false,
                        poseStack.last().pose(),
                        bufferSource,
                        Font.DisplayMode.NORMAL,
                        0,
                        l
                    );
            }
        }

        poseStack.popPose();
    }

    Vec3 getTextOffset(float scale) {
        return new Vec3(0.0, 0.5F * scale, 0.07F * scale);
    }

    static boolean isOutlineVisible(SignBlockEntity blockEntity, int textColor) {
        if (textColor == DyeColor.BLACK.getTextColor()) {
            return true;
        }

        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer localPlayer = minecraft.player;
        if (localPlayer != null && minecraft.options.getCameraType().isFirstPerson() && localPlayer.isScoping()) {
            return true;
        }

        Entity entity = minecraft.getCameraEntity();
        return entity != null && entity.distanceToSqr(Vec3.atCenterOf(blockEntity.getBlockPos())) < OUTLINE_RENDER_DISTANCE;
    }

    static int getDarkColor(SignBlockEntity blockEntity) {
        int i = blockEntity.getColor().getTextColor();
        if (i == DyeColor.BLACK.getTextColor() && blockEntity.hasGlowingText()) {
            return -988212;
        }

        double d = 0.4;
        int j = (int)(FastColor.ARGB32.red(i) * 0.4);
        int k = (int)(FastColor.ARGB32.green(i) * 0.4);
        int l = (int)(FastColor.ARGB32.blue(i) * 0.4);
        return FastColor.ARGB32.color(0, j, k, l);
    }

    public static SignRenderer.SignModel createSignModel(EntityModelSet entityModelSet, WoodType woodType) {
        return new SignRenderer.SignModel(entityModelSet.bakeLayer(ModelLayers.createSignModelName(woodType)));
    }

    public static LayerDefinition createSignLayer() {
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition partDefinition = meshDefinition.getRoot();
        partDefinition.addOrReplaceChild("sign", CubeListBuilder.create().texOffs(0, 0).addBox(-12.0F, -14.0F, -1.0F, 24.0F, 12.0F, 2.0F), PartPose.ZERO);
        partDefinition.addOrReplaceChild("stick", CubeListBuilder.create().texOffs(0, 14).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 14.0F, 2.0F), PartPose.ZERO);
        return LayerDefinition.create(meshDefinition, 64, 32);
    }

    @Environment(EnvType.CLIENT)
    public static final class SignModel extends Model {
        public final ModelPart root;
        public final ModelPart stick;

        public SignModel(ModelPart root) {
            super(RenderType::entityCutoutNoCull);
            this.root = root;
            this.stick = root.getChild("stick");
        }

        @Override
        public void renderToBuffer(
            PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha
        ) {
            this.root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        }
    }
}

