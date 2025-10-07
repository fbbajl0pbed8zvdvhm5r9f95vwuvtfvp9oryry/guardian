package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BlockEntityWithBoundingBoxRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BoundingBoxRenderable;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BitSetDiscreteVoxelShape;
import net.minecraft.world.phys.shapes.DiscreteVoxelShape;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class BlockEntityWithBoundingBoxRenderer<T extends BlockEntity & BoundingBoxRenderable>
    implements BlockEntityRenderer<T, BlockEntityWithBoundingBoxRenderState> {
    public BlockEntityWithBoundingBoxRenderState createRenderState() {
        return new BlockEntityWithBoundingBoxRenderState();
    }

    public void extractRenderState(
        T blockEntity,
        BlockEntityWithBoundingBoxRenderState blockEntityWithBoundingBoxRenderState,
        float f,
        Vec3 vec3,
        @Nullable ModelFeatureRenderer.CrumblingOverlay crumblingOverlay
    ) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, blockEntityWithBoundingBoxRenderState, f, vec3, crumblingOverlay);
        extract(blockEntity, blockEntityWithBoundingBoxRenderState);
    }

    public static <T extends BlockEntity & BoundingBoxRenderable> void extract(T blockEntity, BlockEntityWithBoundingBoxRenderState renderState) {
        LocalPlayer localPlayer = Minecraft.getInstance().player;
        renderState.isVisible = localPlayer.canUseGameMasterBlocks() || localPlayer.isSpectator();
        renderState.box = blockEntity.getRenderableBox();
        renderState.mode = blockEntity.renderMode();
        BlockPos blockPos = renderState.box.localPos();
        Vec3i vec3i = renderState.box.size();
        BlockPos blockPos2 = renderState.blockPos;
        BlockPos blockPos3 = blockPos2.offset(blockPos);
        if (renderState.isVisible && blockEntity.getLevel() != null && renderState.mode == BoundingBoxRenderable.Mode.BOX_AND_INVISIBLE_BLOCKS) {
            renderState.invisibleBlocks = new BlockEntityWithBoundingBoxRenderState.InvisibleBlockType[vec3i.getX() * vec3i.getY() * vec3i.getZ()];

            for (int i = 0; i < vec3i.getX(); i++) {
                for (int j = 0; j < vec3i.getY(); j++) {
                    for (int k = 0; k < vec3i.getZ(); k++) {
                        int l = k * vec3i.getX() * vec3i.getY() + j * vec3i.getX() + i;
                        BlockState blockState = blockEntity.getLevel().getBlockState(blockPos3.offset(i, j, k));
                        if (blockState.isAir()) {
                            renderState.invisibleBlocks[l] = BlockEntityWithBoundingBoxRenderState.InvisibleBlockType.AIR;
                        } else if (blockState.is(Blocks.STRUCTURE_VOID)) {
                            renderState.invisibleBlocks[l] = BlockEntityWithBoundingBoxRenderState.InvisibleBlockType.STRUCUTRE_VOID;
                        } else if (blockState.is(Blocks.BARRIER)) {
                            renderState.invisibleBlocks[l] = BlockEntityWithBoundingBoxRenderState.InvisibleBlockType.BARRIER;
                        } else if (blockState.is(Blocks.LIGHT)) {
                            renderState.invisibleBlocks[l] = BlockEntityWithBoundingBoxRenderState.InvisibleBlockType.LIGHT;
                        }
                    }
                }
            }
        } else {
            renderState.invisibleBlocks = null;
        }

        if (renderState.isVisible) {
        }

        renderState.structureVoids = null;
    }

    public void submit(
        BlockEntityWithBoundingBoxRenderState blockEntityWithBoundingBoxRenderState,
        PoseStack poseStack,
        SubmitNodeCollector submitNodeCollector,
        CameraRenderState cameraRenderState
    ) {
        if (blockEntityWithBoundingBoxRenderState.isVisible) {
            BoundingBoxRenderable.Mode mode = blockEntityWithBoundingBoxRenderState.mode;
            if (mode != BoundingBoxRenderable.Mode.NONE) {
                BoundingBoxRenderable.RenderableBox renderableBox = blockEntityWithBoundingBoxRenderState.box;
                BlockPos blockPos = renderableBox.localPos();
                Vec3i vec3i = renderableBox.size();
                if (vec3i.getX() >= 1 && vec3i.getY() >= 1 && vec3i.getZ() >= 1) {
                    float f = 1.0F;
                    float g = 0.9F;
                    float h = 0.5F;
                    BlockPos blockPos2 = blockPos.offset(vec3i);
                    submitNodeCollector.submitCustomGeometry(
                        poseStack,
                        RenderType.lines(),
                        (pose, vertexConsumer) -> ShapeRenderer.renderLineBox(
                            pose,
                            vertexConsumer,
                            blockPos.getX(),
                            blockPos.getY(),
                            blockPos.getZ(),
                            blockPos2.getX(),
                            blockPos2.getY(),
                            blockPos2.getZ(),
                            0.9F,
                            0.9F,
                            0.9F,
                            1.0F,
                            0.5F,
                            0.5F,
                            0.5F
                        )
                    );
                    this.submitInvisibleBlocks(blockEntityWithBoundingBoxRenderState, blockPos, vec3i, submitNodeCollector, poseStack);
                }
            }
        }
    }

    private void submitInvisibleBlocks(
        BlockEntityWithBoundingBoxRenderState renderState, BlockPos localPos, Vec3i size, SubmitNodeCollector nodeCollector, PoseStack poseStack
    ) {
        if (renderState.invisibleBlocks != null) {
            BlockPos blockPos = renderState.blockPos;
            BlockPos blockPos2 = blockPos.offset(localPos);
            nodeCollector.submitCustomGeometry(poseStack, RenderType.lines(), (pose, vertexConsumer) -> {
                for (int i = 0; i < size.getX(); i++) {
                    for (int j = 0; j < size.getY(); j++) {
                        for (int k = 0; k < size.getZ(); k++) {
                            int l = k * size.getX() * size.getY() + j * size.getX() + i;
                            BlockEntityWithBoundingBoxRenderState.InvisibleBlockType invisibleBlockType = renderState.invisibleBlocks[l];
                            if (invisibleBlockType != null) {
                                float f = invisibleBlockType == BlockEntityWithBoundingBoxRenderState.InvisibleBlockType.AIR ? 0.05F : 0.0F;
                                double d = blockPos2.getX() + i - blockPos.getX() + 0.45F - f;
                                double e = blockPos2.getY() + j - blockPos.getY() + 0.45F - f;
                                double g = blockPos2.getZ() + k - blockPos.getZ() + 0.45F - f;
                                double h = blockPos2.getX() + i - blockPos.getX() + 0.55F + f;
                                double m = blockPos2.getY() + j - blockPos.getY() + 0.55F + f;
                                double n = blockPos2.getZ() + k - blockPos.getZ() + 0.55F + f;
                                if (invisibleBlockType == BlockEntityWithBoundingBoxRenderState.InvisibleBlockType.AIR) {
                                    ShapeRenderer.renderLineBox(pose, vertexConsumer, d, e, g, h, m, n, 0.5F, 0.5F, 1.0F, 1.0F, 0.5F, 0.5F, 1.0F);
                                } else if (invisibleBlockType == BlockEntityWithBoundingBoxRenderState.InvisibleBlockType.STRUCUTRE_VOID) {
                                    ShapeRenderer.renderLineBox(pose, vertexConsumer, d, e, g, h, m, n, 1.0F, 0.75F, 0.75F, 1.0F, 1.0F, 0.75F, 0.75F);
                                } else if (invisibleBlockType == BlockEntityWithBoundingBoxRenderState.InvisibleBlockType.BARRIER) {
                                    ShapeRenderer.renderLineBox(pose, vertexConsumer, d, e, g, h, m, n, 1.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F, 0.0F);
                                } else if (invisibleBlockType == BlockEntityWithBoundingBoxRenderState.InvisibleBlockType.LIGHT) {
                                    ShapeRenderer.renderLineBox(pose, vertexConsumer, d, e, g, h, m, n, 1.0F, 1.0F, 0.0F, 1.0F, 1.0F, 1.0F, 0.0F);
                                }
                            }
                        }
                    }
                }
            });
        }
    }

    private void renderStructureVoids(BlockEntityWithBoundingBoxRenderState renderState, BlockPos localPos, Vec3i size, VertexConsumer consumer, Matrix4f pose) {
        if (renderState.structureVoids != null) {
            BlockPos blockPos = renderState.blockPos;
            DiscreteVoxelShape discreteVoxelShape = new BitSetDiscreteVoxelShape(size.getX(), size.getY(), size.getZ());

            for (int i = 0; i < size.getX(); i++) {
                for (int j = 0; j < size.getY(); j++) {
                    for (int k = 0; k < size.getZ(); k++) {
                        int l = k * size.getX() * size.getY() + j * size.getX() + i;
                        if (renderState.structureVoids[l]) {
                            discreteVoxelShape.fill(i, j, k);
                        }
                    }
                }
            }

            discreteVoxelShape.forAllFaces((direction, ix, jx, kx) -> {
                float f = 0.48F;
                float g = ix + localPos.getX() - blockPos.getX() + 0.5F - 0.48F;
                float h = jx + localPos.getY() - blockPos.getY() + 0.5F - 0.48F;
                float lx = kx + localPos.getZ() - blockPos.getZ() + 0.5F - 0.48F;
                float m = ix + localPos.getX() - blockPos.getX() + 0.5F + 0.48F;
                float n = jx + localPos.getY() - blockPos.getY() + 0.5F + 0.48F;
                float o = kx + localPos.getZ() - blockPos.getZ() + 0.5F + 0.48F;
                ShapeRenderer.renderFace(pose, consumer, direction, g, h, lx, m, n, o, 0.75F, 0.75F, 1.0F, 0.2F);
            });
        }
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 96;
    }
}

