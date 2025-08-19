package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.BellModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.MaterialSet;
import net.minecraft.world.level.block.entity.BellBlockEntity;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class BellRenderer implements BlockEntityRenderer<BellBlockEntity> {
    public static final Material BELL_RESOURCE_LOCATION = Sheets.BLOCK_ENTITIES_MAPPER.defaultNamespaceApply("bell/bell_body");
    private final MaterialSet materials;
    private final BellModel model;
    private final BellModel.State modelState = new BellModel.State();

    public BellRenderer(BlockEntityRendererProvider.Context context) {
        this.materials = context.materials();
        this.model = new BellModel(context.bakeLayer(ModelLayers.BELL));
    }

    public void submit(
        BellBlockEntity bellBlockEntity,
        float f,
        PoseStack poseStack,
        int i,
        int j,
        Vec3 vec3,
        @Nullable ModelFeatureRenderer.CrumblingOverlay crumblingOverlay,
        SubmitNodeCollector submitNodeCollector
    ) {
        this.modelState.ticks = bellBlockEntity.ticks + f;
        this.modelState.shakeDirection = bellBlockEntity.shaking ? bellBlockEntity.clickDirection : null;
        this.model.setupAnim(this.modelState);
        RenderType renderType = BELL_RESOURCE_LOCATION.renderType(RenderType::entitySolid);
        submitNodeCollector.submitModel(
            this.model, this.modelState, poseStack, renderType, i, j, -1, this.materials.get(BELL_RESOURCE_LOCATION), 0, crumblingOverlay
        );
    }
}

