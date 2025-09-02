package net.minecraft.client.render.block.entity;

import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11970;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.TexturedRenderLayers;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.LoadedEntityModels;
import net.minecraft.client.render.item.model.special.SpecialModelRenderer;
import net.minecraft.client.texture.SpriteHolder;
import net.minecraft.client.util.SpriteIdentifier;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.DyeColor;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class ShulkerBoxBlockEntityRenderer implements BlockEntityRenderer<ShulkerBoxBlockEntity, class_11970> {
    private final SpriteHolder field_61794;
    private final ShulkerBoxBlockEntityRenderer.ShulkerBoxBlockModel model;

    public ShulkerBoxBlockEntityRenderer(BlockEntityRendererFactory.Context ctx) {
        this(ctx.loadedEntityModels(), ctx.materials());
    }

    public ShulkerBoxBlockEntityRenderer(SpecialModelRenderer.BakeContext bakeContext) {
        this(bakeContext.entityModelSet(), bakeContext.materials());
    }

    public ShulkerBoxBlockEntityRenderer(LoadedEntityModels models, SpriteHolder spriteHolder) {
        this.field_61794 = spriteHolder;
        this.model = new ShulkerBoxBlockEntityRenderer.ShulkerBoxBlockModel(models.getModelPart(EntityModelLayers.SHULKER_BOX));
    }

    public class_11970 method_74335() {
        return new class_11970();
    }

    public void method_74331(
        ShulkerBoxBlockEntity shulkerBoxBlockEntity,
        class_11970 lvt2,
        float f,
        Vec3d vec3d,
        @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand
    ) {
        BlockEntityRenderer.super.method_74331(shulkerBoxBlockEntity, lvt2, f, vec3d, crumblingOverlayCommand);
        lvt2.field_62736 = shulkerBoxBlockEntity.getCachedState().get(ShulkerBoxBlock.FACING, Direction.UP);
        lvt2.field_62737 = shulkerBoxBlockEntity.getColor();
        lvt2.field_62738 = shulkerBoxBlockEntity.getAnimationProgress(f);
    }

    public void render(class_11970 lvt1, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue) {
        DyeColor dyeColor = lvt1.field_62737;
        SpriteIdentifier spriteIdentifier;
        if (dyeColor == null) {
            spriteIdentifier = TexturedRenderLayers.SHULKER_TEXTURE_ID;
        } else {
            spriteIdentifier = TexturedRenderLayers.getShulkerBoxTextureId(dyeColor);
        }

        this.render(
            matrixStack,
            orderedRenderCommandQueue,
            lvt1.field_62676,
            OverlayTexture.DEFAULT_UV,
            lvt1.field_62736,
            lvt1.field_62738,
            lvt1.field_62677,
            spriteIdentifier
        );
    }

    public void render(
        MatrixStack matrixStack,
        OrderedRenderCommandQueue orderedRenderCommandQueue,
        int light,
        int overlay,
        Direction facing,
        float openness,
        @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand,
        SpriteIdentifier spriteIdentifier
    ) {
        matrixStack.push();
        this.setTransforms(matrixStack, facing, openness);
        orderedRenderCommandQueue.submitModel(
            this.model,
            openness,
            matrixStack,
            spriteIdentifier.getRenderLayer(this.model::getLayer),
            light,
            overlay,
            -1,
            this.field_61794.getSprite(spriteIdentifier),
            0,
            crumblingOverlayCommand
        );
        matrixStack.pop();
    }

    private void setTransforms(MatrixStack matrices, Direction facing, float openness) {
        matrices.translate(0.5F, 0.5F, 0.5F);
        float f = 0.9995F;
        matrices.scale(0.9995F, 0.9995F, 0.9995F);
        matrices.multiply(facing.getRotationQuaternion());
        matrices.scale(1.0F, -1.0F, -1.0F);
        matrices.translate(0.0F, -1.0F, 0.0F);
        this.model.setAngles(openness);
    }

    public void collectVertices(Direction facing, float openness, Set<Vector3f> vertices) {
        MatrixStack matrixStack = new MatrixStack();
        this.setTransforms(matrixStack, facing, openness);
        this.model.getRootPart().collectVertices(matrixStack, vertices);
    }

    @Environment(EnvType.CLIENT)
    static class ShulkerBoxBlockModel extends Model<Float> {
        private final ModelPart lid;

        public ShulkerBoxBlockModel(ModelPart root) {
            super(root, RenderLayer::getEntityCutoutNoCull);
            this.lid = root.getChild("lid");
        }

        public void setAngles(Float float_) {
            super.setAngles(float_);
            this.lid.setOrigin(0.0F, 24.0F - float_ * 0.5F * 16.0F, 0.0F);
            this.lid.yaw = 270.0F * float_ * (float) (Math.PI / 180.0);
        }
    }
}

