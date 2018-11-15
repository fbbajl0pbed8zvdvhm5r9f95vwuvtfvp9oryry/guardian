package net.minecraft.client.render.debug;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.world.WorldRenderer;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;

@Environment(EnvType.CLIENT)
public class CaveRenderer implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft minecraft;
    private final Map<BlockPos, BlockPos> tunnels = Maps.newHashMap();
    private final Map<BlockPos, Float> thickness = Maps.newHashMap();
    private final List<BlockPos> startPositions = Lists.newArrayList();

    public CaveRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    public void add(BlockPos blockPos, List<BlockPos> list, List<Float> list2) {
        for (int i = 0; i < list.size(); i++) {
            this.tunnels.put(list.get(i), blockPos);
            this.thickness.put(list.get(i), list2.get(i));
        }

        this.startPositions.add(blockPos);
    }

    @Override
    public void render(float f, long l) {
        PlayerEntity playerEntity = this.minecraft.player;
        BlockView blockView = this.minecraft.world;
        double d = MathHelper.m_23874002(f, playerEntity.prevX, playerEntity.x);
        double e = MathHelper.m_23874002(f, playerEntity.prevY, playerEntity.y);
        double g = MathHelper.m_23874002(f, playerEntity.prevZ, playerEntity.z);
        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.disableBoundTexture();
        BlockPos blockPos = new BlockPos(playerEntity.x, 0.0, playerEntity.z);
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        bufferBuilder.begin(5, DefaultVertexFormat.POSITION_COLOR);

        for (Entry<BlockPos, BlockPos> entry : this.tunnels.entrySet()) {
            BlockPos blockPos2 = entry.getKey();
            BlockPos blockPos3 = entry.getValue();
            float h = blockPos3.getX() * 128 % 256 / 256.0F;
            float i = blockPos3.getY() * 128 % 256 / 256.0F;
            float j = blockPos3.getZ() * 128 % 256 / 256.0F;
            float k = this.thickness.get(blockPos2);
            if (blockPos.distanceTo(blockPos2) < 160.0) {
                WorldRenderer.addVerticesForShape(
                    bufferBuilder,
                    blockPos2.getX() + 0.5F - d - k,
                    blockPos2.getY() + 0.5F - e - k,
                    blockPos2.getZ() + 0.5F - g - k,
                    blockPos2.getX() + 0.5F - d + k,
                    blockPos2.getY() + 0.5F - e + k,
                    blockPos2.getZ() + 0.5F - g + k,
                    h,
                    i,
                    j,
                    0.5F
                );
            }
        }

        for (BlockPos blockPos4 : this.startPositions) {
            if (blockPos.distanceTo(blockPos4) < 160.0) {
                WorldRenderer.addVerticesForShape(
                    bufferBuilder,
                    blockPos4.getX() - d,
                    blockPos4.getY() - e,
                    blockPos4.getZ() - g,
                    blockPos4.getX() + 1.0F - d,
                    blockPos4.getY() + 1.0F - e,
                    blockPos4.getZ() + 1.0F - g,
                    1.0F,
                    1.0F,
                    1.0F,
                    1.0F
                );
            }
        }

        tessellator.end();
        GlStateManager.enableDepth();
        GlStateManager.enableBoundTexture();
        GlStateManager.popMatrix();
    }
}

