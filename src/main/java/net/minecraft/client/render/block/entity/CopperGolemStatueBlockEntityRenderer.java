package net.minecraft.client.render.block.entity;

import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11962;
import net.minecraft.block.CopperGolemStatueBlock;
import net.minecraft.block.entity.CopperGolemStatueBlockEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.block.entity.model.CopperGolemStatueModel;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.LoadedEntityModels;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.passive.CopperGolemOxidationLevels;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class CopperGolemStatueBlockEntityRenderer implements BlockEntityRenderer<CopperGolemStatueBlockEntity, class_11962> {
    private final Map<CopperGolemStatueBlock.Pose, CopperGolemStatueModel> models = new HashMap<>();

    public CopperGolemStatueBlockEntityRenderer(BlockEntityRendererFactory.Context context) {
        LoadedEntityModels loadedEntityModels = context.loadedEntityModels();
        this.models.put(CopperGolemStatueBlock.Pose.STANDING, new CopperGolemStatueModel(loadedEntityModels.getModelPart(EntityModelLayers.COPPER_GOLEM)));
        this.models
            .put(CopperGolemStatueBlock.Pose.RUNNING, new CopperGolemStatueModel(loadedEntityModels.getModelPart(EntityModelLayers.COPPER_GOLEM_RUNNING)));
        this.models
            .put(CopperGolemStatueBlock.Pose.SITTING, new CopperGolemStatueModel(loadedEntityModels.getModelPart(EntityModelLayers.COPPER_GOLEM_SITTING)));
        this.models.put(CopperGolemStatueBlock.Pose.STAR, new CopperGolemStatueModel(loadedEntityModels.getModelPart(EntityModelLayers.COPPER_GOLEM_STAR)));
    }

    public class_11962 method_74335() {
        return new class_11962();
    }

    public void method_74331(
        CopperGolemStatueBlockEntity copperGolemStatueBlockEntity,
        class_11962 lvt2,
        float f,
        Vec3d vec3d,
        @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand
    ) {
        BlockEntityRenderer.super.method_74331(copperGolemStatueBlockEntity, lvt2, f, vec3d, crumblingOverlayCommand);
        lvt2.field_62712 = copperGolemStatueBlockEntity.getCachedState().get(CopperGolemStatueBlock.FACING);
        lvt2.field_62711 = copperGolemStatueBlockEntity.getCachedState().get(Properties.COPPER_GOLEM_POSE);
    }

    public void render(class_11962 lvt1, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue) {
        if (lvt1.field_62674.getBlock() instanceof CopperGolemStatueBlock copperGolemStatueBlock) {
            matrixStack.push();
            matrixStack.translate(0.5F, 0.0F, 0.5F);
            CopperGolemStatueModel copperGolemStatueModel = this.models.get(lvt1.field_62711);
            Direction direction = lvt1.field_62712;
            RenderLayer renderLayer = RenderLayer.getEntityCutoutNoCull(CopperGolemOxidationLevels.get(copperGolemStatueBlock.getOxidationLevel()).texture());
            orderedRenderCommandQueue.submitModel(
                copperGolemStatueModel, direction, matrixStack, renderLayer, lvt1.field_62676, OverlayTexture.DEFAULT_UV, 0, lvt1.field_62677
            );
            matrixStack.pop();
        }
    }
}

