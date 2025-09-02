package net.minecraft.client.render.block.entity;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11955;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.StructureBoxRendering;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.shape.BitSetVoxelSet;
import net.minecraft.util.shape.VoxelSet;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class StructureBlockBlockEntityRenderer<T extends BlockEntity & StructureBoxRendering> implements BlockEntityRenderer<T, class_11955> {
    public class_11955 method_74335() {
        return new class_11955();
    }

    public void method_74331(
        T blockEntity, class_11955 lvt2, float f, Vec3d vec3d, @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand
    ) {
        BlockEntityRenderer.super.method_74331(blockEntity, lvt2, f, vec3d, crumblingOverlayCommand);
        method_74357(blockEntity, lvt2);
    }

    public static <T extends BlockEntity & StructureBoxRendering> void method_74357(T blockEntity, class_11955 lvt1) {
        lvt1.field_62678 = MinecraftClient.getInstance().player.isCreativeLevelTwoOp() && !MinecraftClient.getInstance().player.isSpectator();
        lvt1.field_62680 = blockEntity.getStructureBox();
        lvt1.field_62679 = blockEntity.getRenderMode();
        BlockPos blockPos = lvt1.field_62680.localPos();
        Vec3i vec3i = lvt1.field_62680.size();
        BlockPos blockPos2 = lvt1.field_62673;
        BlockPos blockPos3 = blockPos2.add(blockPos);
        if (blockEntity.getWorld() != null && lvt1.field_62679 == StructureBoxRendering.RenderMode.BOX_AND_INVISIBLE_BLOCKS) {
            lvt1.field_62681 = new class_11955.class_11956[vec3i.getX() * vec3i.getY() * vec3i.getZ()];

            for (int i = 0; i < vec3i.getX(); i++) {
                for (int j = 0; j < vec3i.getY(); j++) {
                    for (int k = 0; k < vec3i.getZ(); k++) {
                        int l = k * vec3i.getX() * vec3i.getY() + j * vec3i.getX() + i;
                        BlockState blockState = blockEntity.getWorld().getBlockState(blockPos3.add(i, j, k));
                        if (blockState.isAir()) {
                            lvt1.field_62681[l] = class_11955.class_11956.AIR;
                        } else if (blockState.isOf(Blocks.STRUCTURE_VOID)) {
                            lvt1.field_62681[l] = class_11955.class_11956.STRUCUTRE_VOID;
                        } else if (blockState.isOf(Blocks.BARRIER)) {
                            lvt1.field_62681[l] = class_11955.class_11956.BARRIER;
                        } else if (blockState.isOf(Blocks.LIGHT)) {
                            lvt1.field_62681[l] = class_11955.class_11956.LIGHT;
                        }
                    }
                }
            }
        } else {
            lvt1.field_62681 = null;
        }

        lvt1.field_62682 = null;
    }

    public void render(class_11955 lvt1, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue) {
        if (lvt1.field_62678) {
            StructureBoxRendering.RenderMode renderMode = lvt1.field_62679;
            if (renderMode != StructureBoxRendering.RenderMode.NONE) {
                StructureBoxRendering.StructureBox structureBox = lvt1.field_62680;
                BlockPos blockPos = structureBox.localPos();
                Vec3i vec3i = structureBox.size();
                if (vec3i.getX() >= 1 && vec3i.getY() >= 1 && vec3i.getZ() >= 1) {
                    float f = 1.0F;
                    float g = 0.9F;
                    float h = 0.5F;
                    BlockPos blockPos2 = blockPos.add(vec3i);
                    orderedRenderCommandQueue.submitCustom(
                        matrixStack,
                        RenderLayer.getLines(),
                        (entry, vertexConsumer) -> VertexRendering.drawBox(
                            entry,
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
                    this.renderInvisibleBlocks(lvt1, blockPos, vec3i, orderedRenderCommandQueue, matrixStack);
                }
            }
        }
    }

    private void renderInvisibleBlocks(
        class_11955 lvt1, BlockPos blockPos, Vec3i vec3i, OrderedRenderCommandQueue orderedRenderCommandQueue, MatrixStack matrixStack
    ) {
        if (lvt1.field_62681 != null) {
            BlockPos blockPos2 = lvt1.field_62673;
            BlockPos blockPos3 = blockPos2.add(blockPos);
            orderedRenderCommandQueue.submitCustom(matrixStack, RenderLayer.getLines(), (entry, vertexConsumer) -> {
                for (int i = 0; i < vec3i.getX(); i++) {
                    for (int j = 0; j < vec3i.getY(); j++) {
                        for (int k = 0; k < vec3i.getZ(); k++) {
                            int l = k * vec3i.getX() * vec3i.getY() + j * vec3i.getX() + i;
                            class_11955.class_11956 enum_ = lvt1.field_62681[l];
                            if (enum_ != null) {
                                float f = enum_ == class_11955.class_11956.AIR ? 0.05F : 0.0F;
                                double d = blockPos3.getX() + i - blockPos2.getX() + 0.45F - f;
                                double e = blockPos3.getY() + j - blockPos2.getY() + 0.45F - f;
                                double g = blockPos3.getZ() + k - blockPos2.getZ() + 0.45F - f;
                                double h = blockPos3.getX() + i - blockPos2.getX() + 0.55F + f;
                                double m = blockPos3.getY() + j - blockPos2.getY() + 0.55F + f;
                                double n = blockPos3.getZ() + k - blockPos2.getZ() + 0.55F + f;
                                if (enum_ == class_11955.class_11956.AIR) {
                                    VertexRendering.drawBox(entry, vertexConsumer, d, e, g, h, m, n, 0.5F, 0.5F, 1.0F, 1.0F, 0.5F, 0.5F, 1.0F);
                                } else if (enum_ == class_11955.class_11956.STRUCUTRE_VOID) {
                                    VertexRendering.drawBox(entry, vertexConsumer, d, e, g, h, m, n, 1.0F, 0.75F, 0.75F, 1.0F, 1.0F, 0.75F, 0.75F);
                                } else if (enum_ == class_11955.class_11956.BARRIER) {
                                    VertexRendering.drawBox(entry, vertexConsumer, d, e, g, h, m, n, 1.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F, 0.0F);
                                } else if (enum_ == class_11955.class_11956.LIGHT) {
                                    VertexRendering.drawBox(entry, vertexConsumer, d, e, g, h, m, n, 1.0F, 1.0F, 0.0F, 1.0F, 1.0F, 1.0F, 0.0F);
                                }
                            }
                        }
                    }
                }
            });
        }
    }

    private void renderStructureVoids(class_11955 lvt1, BlockPos pos, Vec3i size, VertexConsumer vertexConsumer, Matrix4f matrix4f) {
        if (lvt1.field_62682 != null) {
            BlockPos blockPos = lvt1.field_62673;
            VoxelSet voxelSet = new BitSetVoxelSet(size.getX(), size.getY(), size.getZ());

            for (int i = 0; i < size.getX(); i++) {
                for (int j = 0; j < size.getY(); j++) {
                    for (int k = 0; k < size.getZ(); k++) {
                        int l = k * size.getX() * size.getY() + j * size.getX() + i;
                        if (lvt1.field_62682[l]) {
                            voxelSet.set(i, j, k);
                        }
                    }
                }
            }

            voxelSet.forEachDirection((direction, x, y, z) -> {
                float f = 0.48F;
                float g = x + pos.getX() - blockPos.getX() + 0.5F - 0.48F;
                float h = y + pos.getY() - blockPos.getY() + 0.5F - 0.48F;
                float ix = z + pos.getZ() - blockPos.getZ() + 0.5F - 0.48F;
                float jx = x + pos.getX() - blockPos.getX() + 0.5F + 0.48F;
                float kx = y + pos.getY() - blockPos.getY() + 0.5F + 0.48F;
                float lx = z + pos.getZ() - blockPos.getZ() + 0.5F + 0.48F;
                VertexRendering.drawSide(matrix4f, vertexConsumer, direction, g, h, ix, jx, kx, lx, 0.75F, 0.75F, 1.0F, 0.2F);
            });
        }
    }

    @Override
    public boolean rendersOutsideBoundingBox() {
        return true;
    }

    @Override
    public int getRenderDistance() {
        return 96;
    }
}

