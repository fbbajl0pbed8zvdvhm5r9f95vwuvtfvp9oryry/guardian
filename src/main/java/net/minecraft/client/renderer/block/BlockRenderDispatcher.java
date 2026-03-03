package net.minecraft.client.renderer.block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.blaze3d.vertex.SheetedDecalTextureGenerator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

@Environment(EnvType.CLIENT)
public class BlockRenderDispatcher implements ResourceManagerReloadListener {
    private static final Direction[] DIRECTIONS = Direction.values();
    private final ModelManager modelManager;
    private final SpriteGetter sprites;
    private @Nullable LiquidBlockRenderer liquidBlockRenderer;
    private final RandomSource singleThreadRandom = RandomSource.create();
    private final List<BlockStateModelPart> singleThreadPartList = new ArrayList<>();

    public BlockRenderDispatcher(final ModelManager modelManager, final SpriteGetter sprites, final BlockColors blockColors) {
        this.modelManager = modelManager;
        this.sprites = sprites;
    }

    public void renderBreakingTexture(
        final BlockState state, final BlockPos pos, final PoseStack poseStack, final MultiBufferSource bufferSource, final int progress
    ) {
        if (state.getRenderShape() == RenderShape.MODEL) {
            PoseStack.Pose pose = poseStack.last();
            VertexConsumer buffer = new SheetedDecalTextureGenerator(bufferSource.getBuffer(ModelBakery.DESTROY_TYPES.get(progress)), pose, 1.0F);
            BlockStateModel model = this.modelManager.getBlockStateModelSet().get(state);
            this.singleThreadRandom.setSeed(state.getSeed(pos));
            this.singleThreadPartList.clear();
            model.collectParts(this.singleThreadRandom, this.singleThreadPartList);
            QuadInstance instance = new QuadInstance();

            for (BlockStateModelPart part : this.singleThreadPartList) {
                for (Direction direction : DIRECTIONS) {
                    for (BakedQuad quad : part.getQuads(direction)) {
                        buffer.putBakedQuad(pose, quad, instance);
                    }
                }

                for (BakedQuad quad : part.getQuads(null)) {
                    buffer.putBakedQuad(pose, quad, instance);
                }
            }
        }
    }

    public BlockStateModelSet getModelSet() {
        return this.modelManager.getBlockStateModelSet();
    }

    public LiquidBlockRenderer getLiquidRenderer() {
        return Objects.requireNonNull(this.liquidBlockRenderer, "Liquid renderer not initialized");
    }

    public BlockStateModel getBlockModel(final BlockState state) {
        return this.modelManager.getBlockStateModelSet().get(state);
    }

    @Override
    public void onResourceManagerReload(final ResourceManager resourceManager) {
        this.liquidBlockRenderer = new LiquidBlockRenderer(this.sprites);
    }
}

