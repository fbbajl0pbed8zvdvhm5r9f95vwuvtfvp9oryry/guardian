package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Camera;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.ConduitBlockEntity;

@Environment(EnvType.CLIENT)
public class ConduitRenderer implements BlockEntityRenderer<ConduitBlockEntity> {
    public static final Material SHELL_TEXTURE = new Material(TextureAtlas.LOCATION_BLOCKS, new ResourceLocation("entity/conduit/base"));
    public static final Material ACTIVE_SHELL_TEXTURE = new Material(TextureAtlas.LOCATION_BLOCKS, new ResourceLocation("entity/conduit/cage"));
    public static final Material WIND_TEXTURE = new Material(TextureAtlas.LOCATION_BLOCKS, new ResourceLocation("entity/conduit/wind"));
    public static final Material VERTICAL_WIND_TEXTURE = new Material(TextureAtlas.LOCATION_BLOCKS, new ResourceLocation("entity/conduit/wind_vertical"));
    public static final Material OPEN_EYE_TEXTURE = new Material(TextureAtlas.LOCATION_BLOCKS, new ResourceLocation("entity/conduit/open_eye"));
    public static final Material CLOSED_EYE_TEXTURE = new Material(TextureAtlas.LOCATION_BLOCKS, new ResourceLocation("entity/conduit/closed_eye"));
    private final ModelPart eye;
    private final ModelPart wind;
    private final ModelPart shell;
    private final ModelPart cage;
    private final BlockEntityRenderDispatcher renderer;

    public ConduitRenderer(BlockEntityRendererProvider.Context context) {
        this.renderer = context.getBlockEntityRenderDispatcher();
        this.eye = context.bakeLayer(ModelLayers.CONDUIT_EYE);
        this.wind = context.bakeLayer(ModelLayers.CONDUIT_WIND);
        this.shell = context.bakeLayer(ModelLayers.CONDUIT_SHELL);
        this.cage = context.bakeLayer(ModelLayers.CONDUIT_CAGE);
    }

    public static LayerDefinition createEyeLayer() {
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition partDefinition = meshDefinition.getRoot();
        partDefinition.addOrReplaceChild(
            "eye", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, new CubeDeformation(0.01F)), PartPose.ZERO
        );
        return LayerDefinition.create(meshDefinition, 16, 16);
    }

    public static LayerDefinition createWindLayer() {
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition partDefinition = meshDefinition.getRoot();
        partDefinition.addOrReplaceChild("wind", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -8.0F, -8.0F, 16.0F, 16.0F, 16.0F), PartPose.ZERO);
        return LayerDefinition.create(meshDefinition, 64, 32);
    }

    public static LayerDefinition createShellLayer() {
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition partDefinition = meshDefinition.getRoot();
        partDefinition.addOrReplaceChild("shell", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F), PartPose.ZERO);
        return LayerDefinition.create(meshDefinition, 32, 16);
    }

    public static LayerDefinition createCageLayer() {
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition partDefinition = meshDefinition.getRoot();
        partDefinition.addOrReplaceChild("shell", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.ZERO);
        return LayerDefinition.create(meshDefinition, 32, 16);
    }

    public void render(
        ConduitBlockEntity blockEntity, float partialTicks, PoseStack matrixStack, MultiBufferSource buffer, int combinedLight, int combinedOverlay
    ) {
        float f = blockEntity.tickCount + partialTicks;
        if (!blockEntity.isActive()) {
            float g = blockEntity.getActiveRotation(0.0F);
            VertexConsumer vertexConsumer = SHELL_TEXTURE.buffer(buffer, RenderType::entitySolid);
            matrixStack.pushPose();
            matrixStack.translate(0.5, 0.5, 0.5);
            matrixStack.mulPose(Vector3f.YP.rotationDegrees(g));
            this.shell.render(matrixStack, vertexConsumer, combinedLight, combinedOverlay);
            matrixStack.popPose();
        } else {
            float h = blockEntity.getActiveRotation(partialTicks) * (180.0F / (float)Math.PI);
            float i = Mth.sin(f * 0.1F) / 2.0F + 0.5F;
            i = i * i + i;
            matrixStack.pushPose();
            matrixStack.translate(0.5, 0.3F + i * 0.2F, 0.5);
            Vector3f vector3f = new Vector3f(0.5F, 1.0F, 0.5F);
            vector3f.normalize();
            matrixStack.mulPose(vector3f.rotationDegrees(h));
            this.cage.render(matrixStack, ACTIVE_SHELL_TEXTURE.buffer(buffer, RenderType::entityCutoutNoCull), combinedLight, combinedOverlay);
            matrixStack.popPose();
            int j = blockEntity.tickCount / 66 % 3;
            matrixStack.pushPose();
            matrixStack.translate(0.5, 0.5, 0.5);
            if (j == 1) {
                matrixStack.mulPose(Vector3f.XP.rotationDegrees(90.0F));
            } else if (j == 2) {
                matrixStack.mulPose(Vector3f.ZP.rotationDegrees(90.0F));
            }

            VertexConsumer vertexConsumer2 = (j == 1 ? VERTICAL_WIND_TEXTURE : WIND_TEXTURE).buffer(buffer, RenderType::entityCutoutNoCull);
            this.wind.render(matrixStack, vertexConsumer2, combinedLight, combinedOverlay);
            matrixStack.popPose();
            matrixStack.pushPose();
            matrixStack.translate(0.5, 0.5, 0.5);
            matrixStack.scale(0.875F, 0.875F, 0.875F);
            matrixStack.mulPose(Vector3f.XP.rotationDegrees(180.0F));
            matrixStack.mulPose(Vector3f.ZP.rotationDegrees(180.0F));
            this.wind.render(matrixStack, vertexConsumer2, combinedLight, combinedOverlay);
            matrixStack.popPose();
            Camera camera = this.renderer.camera;
            matrixStack.pushPose();
            matrixStack.translate(0.5, 0.3F + i * 0.2F, 0.5);
            matrixStack.scale(0.5F, 0.5F, 0.5F);
            float k = -camera.getYRot();
            matrixStack.mulPose(Vector3f.YP.rotationDegrees(k));
            matrixStack.mulPose(Vector3f.XP.rotationDegrees(camera.getXRot()));
            matrixStack.mulPose(Vector3f.ZP.rotationDegrees(180.0F));
            float l = 1.3333334F;
            matrixStack.scale(1.3333334F, 1.3333334F, 1.3333334F);
            this.eye
                .render(
                    matrixStack,
                    (blockEntity.isHunting() ? OPEN_EYE_TEXTURE : CLOSED_EYE_TEXTURE).buffer(buffer, RenderType::entityCutoutNoCull),
                    combinedLight,
                    combinedOverlay
                );
            matrixStack.popPose();
        }
    }
}

