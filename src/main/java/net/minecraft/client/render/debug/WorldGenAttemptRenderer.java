package net.minecraft.client.render.debug;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.render.world.WorldRenderer;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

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
    public void render(float f, long l) {
        PlayerEntity playerEntity = this.minecraft.player;
        BlockView blockView = this.minecraft.world;
        double d = playerEntity.prevX + (playerEntity.x - playerEntity.prevX) * f;
        double e = playerEntity.prevY + (playerEntity.y - playerEntity.prevY) * f;
        double g = playerEntity.prevZ + (playerEntity.z - playerEntity.prevZ) * f;
        GlStateManager.m_55305366();
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.disableTexture();
        new BlockPos(playerEntity.x, 0.0, playerEntity.z);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();
        bufferBuilder.begin(5, DefaultVertexFormat.POSITION_COLOR);

        for (int i = 0; i < this.positions.size(); i++) {
            BlockPos blockPos2 = this.positions.get(i);
            Float float_ = this.scale.get(i);
            float h = float_ / 2.0F;
            WorldRenderer.addVerticesForShape(
                bufferBuilder,
                blockPos2.getX() + 0.5F - h - d,
                blockPos2.getY() + 0.5F - h - e,
                blockPos2.getZ() + 0.5F - h - g,
                blockPos2.getX() + 0.5F + h - d,
                blockPos2.getY() + 0.5F + h - e,
                blockPos2.getZ() + 0.5F + h - g,
                this.red.get(i),
                this.green.get(i),
                this.blue.get(i),
                this.alpha.get(i)
            );
        }

        tesselator.end();
        GlStateManager.enableTexture();
        GlStateManager.m_23590488();
    }
}

