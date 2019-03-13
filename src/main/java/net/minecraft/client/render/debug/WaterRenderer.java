package net.minecraft.client.render.debug;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.world.WorldRenderer;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.WorldView;

@Environment(EnvType.CLIENT)
public class WaterRenderer implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft minecraft;

    public WaterRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override
    public void render(long l) {
        Camera camera = this.minecraft.gameRenderer.m_96156592();
        double d = camera.m_10610650().x;
        double e = camera.m_10610650().y;
        double f = camera.m_10610650().z;
        BlockPos blockPos = this.minecraft.player.getSourceBlockPos();
        WorldView worldView = this.minecraft.player.world;
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.color(0.0F, 1.0F, 0.0F, 0.75F);
        GlStateManager.disableBoundTexture();
        GlStateManager.lineWidth(6.0F);

        for (BlockPos blockPos2 : BlockPos.iterateRegion(blockPos.add(-10, -10, -10), blockPos.add(10, 10, 10))) {
            FluidState fluidState = worldView.getFluidState(blockPos2);
            if (fluidState.is(FluidTags.WATER)) {
                double g = blockPos2.getY() + fluidState.getHeight(worldView, blockPos2);
                WorldRenderer.renderShape(
                    new Box(blockPos2.getX() + 0.01F, blockPos2.getY() + 0.01F, blockPos2.getZ() + 0.01F, blockPos2.getX() + 0.99F, g, blockPos2.getZ() + 0.99F)
                        .moved(-d, -e, -f),
                    1.0F,
                    1.0F,
                    1.0F,
                    0.2F
                );
            }
        }

        for (BlockPos blockPos3 : BlockPos.iterateRegion(blockPos.add(-10, -10, -10), blockPos.add(10, 10, 10))) {
            FluidState fluidState2 = worldView.getFluidState(blockPos3);
            if (fluidState2.is(FluidTags.WATER)) {
                DebugRenderer.m_47639228(
                    String.valueOf(fluidState2.getLevel()),
                    blockPos3.getX() + 0.5,
                    blockPos3.getY() + fluidState2.getHeight(worldView, blockPos3),
                    blockPos3.getZ() + 0.5,
                    -16777216
                );
            }
        }

        GlStateManager.enableBoundTexture();
        GlStateManager.disableBlend();
    }
}

