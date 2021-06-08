package net.minecraft.client.renderer.block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

@Environment(EnvType.CLIENT)
public class BlockRenderDispatcher implements ResourceManagerReloadListener {
    private final BlockModelShaper blockModelShaper;
    private final ModelBlockRenderer modelRenderer;
    private final BlockEntityWithoutLevelRenderer blockEntityRenderer;
    private final LiquidBlockRenderer liquidBlockRenderer;
    private final Random random = new Random();
    private final BlockColors blockColors;

    public BlockRenderDispatcher(BlockModelShaper blockModelShaper, BlockEntityWithoutLevelRenderer blockEntityWithoutLevelRenderer, BlockColors blockColors) {
        this.blockModelShaper = blockModelShaper;
        this.blockEntityRenderer = blockEntityWithoutLevelRenderer;
        this.blockColors = blockColors;
        this.modelRenderer = new ModelBlockRenderer(this.blockColors);
        this.liquidBlockRenderer = new LiquidBlockRenderer();
    }

    public BlockModelShaper getBlockModelShaper() {
        return this.blockModelShaper;
    }

    public void renderBreakingTexture(BlockState blockState, BlockPos pos, BlockAndTintGetter lightReader, PoseStack matrixStack, VertexConsumer vertexBuilder) {
        if (blockState.getRenderShape() == RenderShape.MODEL) {
            BakedModel bakedModel = this.blockModelShaper.getBlockModel(blockState);
            long l = blockState.getSeed(pos);
            this.modelRenderer
                .tesselateBlock(lightReader, bakedModel, blockState, pos, matrixStack, vertexBuilder, true, this.random, l, OverlayTexture.NO_OVERLAY);
        }
    }

    public boolean renderBatched(
        BlockState blockState,
        BlockPos pos,
        BlockAndTintGetter lightReader,
        PoseStack matrixStack,
        VertexConsumer vertexBuilder,
        boolean checkSides,
        Random rand
    ) {
        try {
            RenderShape renderShape = blockState.getRenderShape();
            return renderShape != RenderShape.MODEL
                ? false
                : this.modelRenderer
                    .tesselateBlock(
                        lightReader,
                        this.getBlockModel(blockState),
                        blockState,
                        pos,
                        matrixStack,
                        vertexBuilder,
                        checkSides,
                        rand,
                        blockState.getSeed(pos),
                        OverlayTexture.NO_OVERLAY
                    );
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.forThrowable(throwable, "Tesselating block in world");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Block being tesselated");
            CrashReportCategory.populateBlockDetails(crashReportCategory, lightReader, pos, blockState);
            throw new ReportedException(crashReport);
        }
    }

    public boolean renderLiquid(BlockPos pos, BlockAndTintGetter lightReader, VertexConsumer vertexBuilder, FluidState fluidState) {
        try {
            return this.liquidBlockRenderer.tesselate(lightReader, pos, vertexBuilder, fluidState);
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.forThrowable(throwable, "Tesselating liquid in world");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Block being tesselated");
            CrashReportCategory.populateBlockDetails(crashReportCategory, lightReader, pos, null);
            throw new ReportedException(crashReport);
        }
    }

    public ModelBlockRenderer getModelRenderer() {
        return this.modelRenderer;
    }

    public BakedModel getBlockModel(BlockState state) {
        return this.blockModelShaper.getBlockModel(state);
    }

    public void renderSingleBlock(BlockState blockState, PoseStack matrixStack, MultiBufferSource bufferType, int combinedLight, int combinedOverlay) {
        RenderShape renderShape = blockState.getRenderShape();
        if (renderShape != RenderShape.INVISIBLE) {
            switch (renderShape) {
                case MODEL:
                    BakedModel bakedModel = this.getBlockModel(blockState);
                    int i = this.blockColors.getColor(blockState, null, null, 0);
                    float f = (i >> 16 & 0xFF) / 255.0F;
                    float g = (i >> 8 & 0xFF) / 255.0F;
                    float h = (i & 0xFF) / 255.0F;
                    this.modelRenderer
                        .renderModel(
                            matrixStack.last(),
                            bufferType.getBuffer(ItemBlockRenderTypes.getRenderType(blockState, false)),
                            blockState,
                            bakedModel,
                            f,
                            g,
                            h,
                            combinedLight,
                            combinedOverlay
                        );
                    break;
                case ENTITYBLOCK_ANIMATED:
                    this.blockEntityRenderer
                        .renderByItem(
                            new ItemStack(blockState.getBlock()), ItemTransforms.TransformType.NONE, matrixStack, bufferType, combinedLight, combinedOverlay
                        );
            }
        }
    }

    @Override
    public void onResourceManagerReload(ResourceManager resourceManager) {
        this.liquidBlockRenderer.setupSprites();
    }
}

