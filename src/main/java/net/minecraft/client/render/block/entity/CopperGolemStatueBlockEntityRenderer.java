package net.minecraft.client.render.block.entity;

import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11783;
import net.minecraft.block.CopperGolemStatueBlock;
import net.minecraft.block.entity.CopperGolemStatueBlockEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.command.EntityRenderCommandQueue;
import net.minecraft.client.render.entity.command.ModelCommandRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.LoadedEntityModels;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.passive.CopperGolemOxidationLevels;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class CopperGolemStatueBlockEntityRenderer implements BlockEntityRenderer<CopperGolemStatueBlockEntity> {
    private final Map<CopperGolemStatueBlock.Pose, class_11783> models = new HashMap<>();

    public CopperGolemStatueBlockEntityRenderer(BlockEntityRendererFactory.Context context) {
        LoadedEntityModels loadedEntityModels = context.loadedEntityModels();
        this.models.put(CopperGolemStatueBlock.Pose.STANDING, new class_11783(loadedEntityModels.getModelPart(EntityModelLayers.COPPER_GOLEM)));
        this.models.put(CopperGolemStatueBlock.Pose.RUNNING, new class_11783(loadedEntityModels.getModelPart(EntityModelLayers.COPPER_GOLEM_RUNNING)));
        this.models.put(CopperGolemStatueBlock.Pose.SITTING, new class_11783(loadedEntityModels.getModelPart(EntityModelLayers.COPPER_GOLEM_SITTING)));
        this.models.put(CopperGolemStatueBlock.Pose.STAR, new class_11783(loadedEntityModels.getModelPart(EntityModelLayers.COPPER_GOLEM_STAR)));
    }

    public void render(
        CopperGolemStatueBlockEntity copperGolemStatueBlockEntity,
        float f,
        MatrixStack matrixStack,
        int i,
        int j,
        Vec3d vec3d,
        @Nullable ModelCommandRenderer.class_11792 record,
        EntityRenderCommandQueue entityRenderCommandQueue
    ) {
        if (copperGolemStatueBlockEntity.getCachedState().getBlock() instanceof CopperGolemStatueBlock copperGolemStatueBlock) {
            matrixStack.push();
            matrixStack.translate(0.5F, 0.0F, 0.5F);
            class_11783 model = this.models.get(copperGolemStatueBlockEntity.getCachedState().get(Properties.COPPER_GOLEM_POSE));
            Direction direction = copperGolemStatueBlockEntity.getCachedState().get(CopperGolemStatueBlock.FACING);
            RenderLayer renderLayer = RenderLayer.getEntityCutoutNoCull(CopperGolemOxidationLevels.get(copperGolemStatueBlock.getOxidationLevel()).texture());
            entityRenderCommandQueue.method_73489(model, direction, matrixStack, renderLayer, i, OverlayTexture.DEFAULT_UV, 0, record);
            matrixStack.pop();
        }
    }
}

