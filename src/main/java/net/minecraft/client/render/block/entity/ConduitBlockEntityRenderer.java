package net.minecraft.client.render.block.entity;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11961;
import net.minecraft.block.entity.ConduitBlockEntity;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.texture.SpriteHolder;
import net.minecraft.client.util.SpriteIdentifier;
import net.minecraft.client.util.SpriteMapper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class ConduitBlockEntityRenderer implements BlockEntityRenderer<ConduitBlockEntity, class_11961> {
    public static final SpriteMapper SPRITE_MAPPER = new SpriteMapper(SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE, "entity/conduit");
    public static final SpriteIdentifier BASE_TEXTURE = SPRITE_MAPPER.mapVanilla("base");
    public static final SpriteIdentifier CAGE_TEXTURE = SPRITE_MAPPER.mapVanilla("cage");
    public static final SpriteIdentifier WIND_TEXTURE = SPRITE_MAPPER.mapVanilla("wind");
    public static final SpriteIdentifier WIND_VERTICAL_TEXTURE = SPRITE_MAPPER.mapVanilla("wind_vertical");
    public static final SpriteIdentifier OPEN_EYE_TEXTURE = SPRITE_MAPPER.mapVanilla("open_eye");
    public static final SpriteIdentifier CLOSED_EYE_TEXTURE = SPRITE_MAPPER.mapVanilla("closed_eye");
    private final SpriteHolder field_61785;
    private final ModelPart conduitEye;
    private final ModelPart conduitWind;
    private final ModelPart conduitShell;
    private final ModelPart conduit;
    private final BlockEntityRenderManager dispatcher;

    public ConduitBlockEntityRenderer(BlockEntityRendererFactory.Context ctx) {
        this.field_61785 = ctx.materials();
        this.dispatcher = ctx.renderDispatcher();
        this.conduitEye = ctx.getLayerModelPart(EntityModelLayers.CONDUIT_EYE);
        this.conduitWind = ctx.getLayerModelPart(EntityModelLayers.CONDUIT_WIND);
        this.conduitShell = ctx.getLayerModelPart(EntityModelLayers.CONDUIT_SHELL);
        this.conduit = ctx.getLayerModelPart(EntityModelLayers.CONDUIT);
    }

    public static TexturedModelData getEyeTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData modelPartData = modelData.getRoot();
        modelPartData.addChild("eye", ModelPartBuilder.create().uv(0, 0).cuboid(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, new Dilation(0.01F)), ModelTransform.NONE);
        return TexturedModelData.of(modelData, 16, 16);
    }

    public static TexturedModelData getWindTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData modelPartData = modelData.getRoot();
        modelPartData.addChild("wind", ModelPartBuilder.create().uv(0, 0).cuboid(-8.0F, -8.0F, -8.0F, 16.0F, 16.0F, 16.0F), ModelTransform.NONE);
        return TexturedModelData.of(modelData, 64, 32);
    }

    public static TexturedModelData getShellTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData modelPartData = modelData.getRoot();
        modelPartData.addChild("shell", ModelPartBuilder.create().uv(0, 0).cuboid(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F), ModelTransform.NONE);
        return TexturedModelData.of(modelData, 32, 16);
    }

    public static TexturedModelData getPlainTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData modelPartData = modelData.getRoot();
        modelPartData.addChild("shell", ModelPartBuilder.create().uv(0, 0).cuboid(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), ModelTransform.NONE);
        return TexturedModelData.of(modelData, 32, 16);
    }

    public class_11961 method_74335() {
        return new class_11961();
    }

    public void method_74331(
        ConduitBlockEntity conduitBlockEntity,
        class_11961 lvt2,
        float f,
        Vec3d vec3d,
        @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand
    ) {
        BlockEntityRenderer.super.method_74331(conduitBlockEntity, lvt2, f, vec3d, crumblingOverlayCommand);
        lvt2.field_62707 = conduitBlockEntity.isActive();
        lvt2.field_62708 = conduitBlockEntity.getRotation(conduitBlockEntity.isActive() ? f : 0.0F);
        lvt2.field_62706 = conduitBlockEntity.ticks + f;
        lvt2.field_62709 = conduitBlockEntity.ticks / 66 % 3;
        lvt2.field_62707 = conduitBlockEntity.isEyeOpen();
    }

    public void render(class_11961 lvt1, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue) {
        if (!lvt1.field_62707) {
            matrixStack.push();
            matrixStack.translate(0.5F, 0.5F, 0.5F);
            matrixStack.multiply(new Quaternionf().rotationY(lvt1.field_62708 * (float) (Math.PI / 180.0)));
            orderedRenderCommandQueue.submitModelPart(
                this.conduitShell,
                matrixStack,
                BASE_TEXTURE.getRenderLayer(RenderLayer::getEntitySolid),
                lvt1.field_62676,
                OverlayTexture.DEFAULT_UV,
                this.field_61785.getSprite(BASE_TEXTURE)
            );
            matrixStack.pop();
        } else {
            float f = lvt1.field_62708 * (180.0F / (float)Math.PI);
            float g = MathHelper.sin(lvt1.field_62706 * 0.1F) / 2.0F + 0.5F;
            g = g * g + g;
            matrixStack.push();
            matrixStack.translate(0.5F, 0.3F + g * 0.2F, 0.5F);
            Vector3f vector3f = new Vector3f(0.5F, 1.0F, 0.5F).normalize();
            matrixStack.multiply(new Quaternionf().rotationAxis(f * (float) (Math.PI / 180.0), vector3f));
            orderedRenderCommandQueue.submitModelPart(
                this.conduit,
                matrixStack,
                CAGE_TEXTURE.getRenderLayer(RenderLayer::getEntityCutoutNoCull),
                lvt1.field_62676,
                OverlayTexture.DEFAULT_UV,
                this.field_61785.getSprite(CAGE_TEXTURE)
            );
            matrixStack.pop();
            matrixStack.push();
            matrixStack.translate(0.5F, 0.5F, 0.5F);
            if (lvt1.field_62709 == 1) {
                matrixStack.multiply(new Quaternionf().rotationX((float) (Math.PI / 2)));
            } else if (lvt1.field_62709 == 2) {
                matrixStack.multiply(new Quaternionf().rotationZ((float) (Math.PI / 2)));
            }

            SpriteIdentifier spriteIdentifier = lvt1.field_62709 == 1 ? WIND_VERTICAL_TEXTURE : WIND_TEXTURE;
            RenderLayer renderLayer = spriteIdentifier.getRenderLayer(RenderLayer::getEntityCutoutNoCull);
            Sprite sprite = this.field_61785.getSprite(spriteIdentifier);
            orderedRenderCommandQueue.submitModelPart(this.conduitWind, matrixStack, renderLayer, lvt1.field_62676, OverlayTexture.DEFAULT_UV, sprite);
            matrixStack.pop();
            matrixStack.push();
            matrixStack.translate(0.5F, 0.5F, 0.5F);
            matrixStack.scale(0.875F, 0.875F, 0.875F);
            matrixStack.multiply(new Quaternionf().rotationXYZ((float) Math.PI, 0.0F, (float) Math.PI));
            orderedRenderCommandQueue.submitModelPart(this.conduitWind, matrixStack, renderLayer, lvt1.field_62676, OverlayTexture.DEFAULT_UV, sprite);
            matrixStack.pop();
            Camera camera = this.dispatcher.camera;
            matrixStack.push();
            matrixStack.translate(0.5F, 0.3F + g * 0.2F, 0.5F);
            matrixStack.scale(0.5F, 0.5F, 0.5F);
            float h = -camera.getYaw();
            matrixStack.multiply(new Quaternionf().rotationYXZ(h * (float) (Math.PI / 180.0), camera.getPitch() * (float) (Math.PI / 180.0), (float) Math.PI));
            float i = 1.3333334F;
            matrixStack.scale(1.3333334F, 1.3333334F, 1.3333334F);
            SpriteIdentifier spriteIdentifier2 = lvt1.field_62710 ? OPEN_EYE_TEXTURE : CLOSED_EYE_TEXTURE;
            orderedRenderCommandQueue.submitModelPart(
                this.conduitEye,
                matrixStack,
                spriteIdentifier2.getRenderLayer(RenderLayer::getEntityCutoutNoCull),
                lvt1.field_62676,
                OverlayTexture.DEFAULT_UV,
                this.field_61785.getSprite(spriteIdentifier2)
            );
            matrixStack.pop();
        }
    }
}

