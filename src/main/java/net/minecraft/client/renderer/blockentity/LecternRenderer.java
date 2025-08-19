package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.BookModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.resources.model.MaterialSet;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class LecternRenderer implements BlockEntityRenderer<LecternBlockEntity> {
    private final MaterialSet materials;
    private final BookModel bookModel;
    private final BookModel.State bookState = new BookModel.State();

    public LecternRenderer(BlockEntityRendererProvider.Context context) {
        this.materials = context.materials();
        this.bookModel = new BookModel(context.bakeLayer(ModelLayers.BOOK));
        this.bookState.animationPos = 0.0F;
        this.bookState.pageFlip1 = 0.1F;
        this.bookState.pageFlip2 = 0.9F;
        this.bookState.open = 1.2F;
    }

    public void submit(
        LecternBlockEntity lecternBlockEntity,
        float f,
        PoseStack poseStack,
        int i,
        int j,
        Vec3 vec3,
        @Nullable ModelFeatureRenderer.CrumblingOverlay crumblingOverlay,
        SubmitNodeCollector submitNodeCollector
    ) {
        BlockState blockState = lecternBlockEntity.getBlockState();
        if (blockState.getValue(LecternBlock.HAS_BOOK)) {
            poseStack.pushPose();
            poseStack.translate(0.5F, 1.0625F, 0.5F);
            float g = blockState.getValue(LecternBlock.FACING).getClockWise().toYRot();
            poseStack.mulPose(Axis.YP.rotationDegrees(-g));
            poseStack.mulPose(Axis.ZP.rotationDegrees(67.5F));
            poseStack.translate(0.0F, -0.125F, 0.0F);
            submitNodeCollector.submitModel(
                this.bookModel,
                this.bookState,
                poseStack,
                EnchantTableRenderer.BOOK_LOCATION.renderType(RenderType::entitySolid),
                i,
                j,
                -1,
                this.materials.get(EnchantTableRenderer.BOOK_LOCATION),
                0,
                crumblingOverlay
            );
            poseStack.popPose();
        }
    }
}

