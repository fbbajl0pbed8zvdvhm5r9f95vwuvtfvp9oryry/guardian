package net.minecraft.client.renderer.debug;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;

@Environment(EnvType.CLIENT)
public class CaveDebugRenderer implements DebugRenderer.SimpleDebugRenderer {
    private final Map<BlockPos, BlockPos> tunnelsList = Maps.newHashMap();
    private final Map<BlockPos, Float> thicknessMap = Maps.newHashMap();
    private final List<BlockPos> startPoses = Lists.newArrayList();

    public void addTunnel(BlockPos blockPos, List<BlockPos> list, List<Float> list2) {
        for (int i = 0; i < list.size(); i++) {
            this.tunnelsList.put(list.get(i), blockPos);
            this.thicknessMap.put(list.get(i), list2.get(i));
        }

        this.startPoses.add(blockPos);
    }

    @Override
    public void render(PoseStack matrixStack, MultiBufferSource buffer, double camX, double camY, double camZ) {
        RenderSystem.pushMatrix();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableTexture();
        BlockPos blockPos = new BlockPos(camX, 0.0, camZ);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();
        bufferBuilder.begin(5, DefaultVertexFormat.POSITION_COLOR);

        for (Entry<BlockPos, BlockPos> entry : this.tunnelsList.entrySet()) {
            BlockPos blockPos2 = entry.getKey();
            BlockPos blockPos3 = entry.getValue();
            float f = blockPos3.getX() * 128 % 256 / 256.0F;
            float g = blockPos3.getY() * 128 % 256 / 256.0F;
            float h = blockPos3.getZ() * 128 % 256 / 256.0F;
            float i = this.thicknessMap.get(blockPos2);
            if (blockPos.closerThan(blockPos2, 160.0)) {
                LevelRenderer.addChainedFilledBoxVertices(
                    bufferBuilder,
                    blockPos2.getX() + 0.5F - camX - i,
                    blockPos2.getY() + 0.5F - camY - i,
                    blockPos2.getZ() + 0.5F - camZ - i,
                    blockPos2.getX() + 0.5F - camX + i,
                    blockPos2.getY() + 0.5F - camY + i,
                    blockPos2.getZ() + 0.5F - camZ + i,
                    f,
                    g,
                    h,
                    0.5F
                );
            }
        }

        for (BlockPos blockPos4 : this.startPoses) {
            if (blockPos.closerThan(blockPos4, 160.0)) {
                LevelRenderer.addChainedFilledBoxVertices(
                    bufferBuilder,
                    blockPos4.getX() - camX,
                    blockPos4.getY() - camY,
                    blockPos4.getZ() - camZ,
                    blockPos4.getX() + 1.0F - camX,
                    blockPos4.getY() + 1.0F - camY,
                    blockPos4.getZ() + 1.0F - camZ,
                    1.0F,
                    1.0F,
                    1.0F,
                    1.0F
                );
            }
        }

        tesselator.end();
        RenderSystem.enableDepthTest();
        RenderSystem.enableTexture();
        RenderSystem.popMatrix();
    }
}

