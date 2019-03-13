package net.minecraft.client.render.debug;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.world.WorldRenderer;
import net.minecraft.util.math.BlockPos;

@Environment(EnvType.CLIENT)
public class WorldGenAttemptRenderer implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft minecraft;
    private final List<BlockPos> positions = Lists.newArrayList();
    private final List<Float> scale = Lists.newArrayList();
    private final List<Float> alpha = Lists.newArrayList();
    private final List<Float> red = Lists.newArrayList();
    private final List<Float> green = Lists.newArrayList();
    private final List<Float> blue = Lists.newArrayList();

    public WorldGenAttemptRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    public void add(BlockPos blockPos, float f, float g, float h, float i, float j) {
        this.positions.add(blockPos);
        this.scale.add(f);
        this.alpha.add(j);
        this.red.add(g);
        this.green.add(h);
        this.blue.add(i);
    }

    @Override
    public void render(long l) {
        Camera camera = this.minecraft.gameRenderer.m_96156592();
        double d = camera.m_10610650().x;
        double e = camera.m_10610650().y;
        double f = camera.m_10610650().z;
        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.disableBoundTexture();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        bufferBuilder.begin(5, DefaultVertexFormat.POSITION_COLOR);

        for (int i = 0; i < this.positions.size(); i++) {
            BlockPos blockPos = this.positions.get(i);
            Float float_ = this.scale.get(i);
            float g = float_ / 2.0F;
            WorldRenderer.addVerticesForShape(
                bufferBuilder,
                blockPos.getX() + 0.5F - g - d,
                blockPos.getY() + 0.5F - g - e,
                blockPos.getZ() + 0.5F - g - f,
                blockPos.getX() + 0.5F + g - d,
                blockPos.getY() + 0.5F + g - e,
                blockPos.getZ() + 0.5F + g - f,
                this.red.get(i),
                this.green.get(i),
                this.blue.get(i),
                this.alpha.get(i)
            );
        }

        tessellator.end();
        GlStateManager.enableBoundTexture();
        GlStateManager.popMatrix();
    }
}

