package net.minecraft.client.render.block.entity;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11973;
import net.minecraft.block.entity.TrialSpawnerBlockEntity;
import net.minecraft.block.spawner.TrialSpawnerData;
import net.minecraft.block.spawner.TrialSpawnerLogic;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class TrialSpawnerBlockEntityRenderer implements BlockEntityRenderer<TrialSpawnerBlockEntity, class_11973> {
    private final EntityRenderManager entityRenderDispatcher;

    public TrialSpawnerBlockEntityRenderer(BlockEntityRendererFactory.Context context) {
        this.entityRenderDispatcher = context.entityRenderDispatcher();
    }

    public class_11973 method_74335() {
        return new class_11973();
    }

    public void method_74331(
        TrialSpawnerBlockEntity trialSpawnerBlockEntity,
        class_11973 lvt2,
        float f,
        Vec3d vec3d,
        @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand
    ) {
        BlockEntityRenderer.super.method_74331(trialSpawnerBlockEntity, lvt2, f, vec3d, crumblingOverlayCommand);
        if (trialSpawnerBlockEntity.getWorld() != null) {
            TrialSpawnerLogic trialSpawnerLogic = trialSpawnerBlockEntity.getSpawner();
            TrialSpawnerData trialSpawnerData = trialSpawnerLogic.getData();
            Entity entity = trialSpawnerData.setDisplayEntity(trialSpawnerLogic, trialSpawnerBlockEntity.getWorld(), trialSpawnerLogic.getSpawnerState());
            method_74396(
                lvt2, f, entity, this.entityRenderDispatcher, trialSpawnerData.getLastDisplayEntityRotation(), trialSpawnerData.getDisplayEntityRotation()
            );
        }
    }

    static void method_74396(class_11973 lvt0, float f, @Nullable Entity entity, EntityRenderManager entityRenderManager, double d, double e) {
        if (entity != null) {
            lvt0.field_62750 = entityRenderManager.getAndUpdateRenderState(entity, f);
            lvt0.field_62750.light = lvt0.field_62676;
            lvt0.field_62751 = (float)MathHelper.lerp(f, d, e) * 10.0F;
            lvt0.field_62752 = 0.53125F;
            float g = Math.max(entity.getWidth(), entity.getHeight());
            if (g > 1.0) {
                lvt0.field_62752 /= g;
            }
        }
    }

    public void render(class_11973 lvt1, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue) {
        if (lvt1.field_62750 != null) {
            MobSpawnerBlockEntityRenderer.render(
                matrixStack, orderedRenderCommandQueue, lvt1.field_62750, this.entityRenderDispatcher, lvt1.field_62751, lvt1.field_62752
            );
        }
    }
}

