package net.minecraft.client.render.block.entity;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.TrialSpawnerBlockEntity;
import net.minecraft.block.spawner.TrialSpawnerData;
import net.minecraft.block.spawner.TrialSpawnerLogic;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class TrialSpawnerBlockEntityRenderer implements BlockEntityRenderer<TrialSpawnerBlockEntity> {
    private final EntityRenderManager entityRenderDispatcher;

    public TrialSpawnerBlockEntityRenderer(BlockEntityRendererFactory.Context context) {
        this.entityRenderDispatcher = context.entityRenderDispatcher();
    }

    public void render(
        TrialSpawnerBlockEntity trialSpawnerBlockEntity,
        float f,
        MatrixStack matrixStack,
        int i,
        int j,
        Vec3d vec3d,
        @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand,
        OrderedRenderCommandQueue orderedRenderCommandQueue
    ) {
        World world = trialSpawnerBlockEntity.getWorld();
        if (world != null) {
            TrialSpawnerLogic trialSpawnerLogic = trialSpawnerBlockEntity.getSpawner();
            TrialSpawnerData trialSpawnerData = trialSpawnerLogic.getData();
            Entity entity = trialSpawnerData.setDisplayEntity(trialSpawnerLogic, world, trialSpawnerLogic.getSpawnerState());
            if (entity != null) {
                MobSpawnerBlockEntityRenderer.render(
                    f,
                    matrixStack,
                    orderedRenderCommandQueue,
                    entity,
                    this.entityRenderDispatcher,
                    trialSpawnerData.getLastDisplayEntityRotation(),
                    trialSpawnerData.getDisplayEntityRotation(),
                    i
                );
            }
        }
    }
}

