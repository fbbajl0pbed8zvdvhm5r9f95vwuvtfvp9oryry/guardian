package net.minecraft.client.render.debug;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4538;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.fluid.FluidState;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

@Environment(EnvType.CLIENT)
public class WaterDebugRenderer implements DebugRenderer.Renderer {
    private final MinecraftClient client;

    public WaterDebugRenderer(MinecraftClient minecraftClient) {
        this.client = minecraftClient;
    }

    @Override
    public void method_23109(long l) {
        Camera camera = this.client.gameRenderer.getCamera();
        double d = camera.getPos().x;
        double e = camera.getPos().y;
        double f = camera.getPos().z;
        BlockPos blockPos = this.client.player.getBlockPos();
        class_4538 blockRenderView = this.client.player.world;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.color4f(0.0F, 1.0F, 0.0F, 0.75F);
        RenderSystem.disableTexture();
        RenderSystem.lineWidth(6.0F);

        for (BlockPos blockPos2 : BlockPos.iterate(blockPos.add(-10, -10, -10), blockPos.add(10, 10, 10))) {
            FluidState fluidState = blockRenderView.getFluidState(blockPos2);
            if (fluidState.matches(FluidTags.WATER)) {
                double g = blockPos2.getY() + fluidState.getHeight(blockRenderView, blockPos2);
                DebugRenderer.method_23102(
                    new Box(blockPos2.getX() + 0.01F, blockPos2.getY() + 0.01F, blockPos2.getZ() + 0.01F, blockPos2.getX() + 0.99F, g, blockPos2.getZ() + 0.99F)
                        .offset(-d, -e, -f),
                    1.0F,
                    1.0F,
                    1.0F,
                    0.2F
                );
            }
        }

        for (BlockPos blockPos3 : BlockPos.iterate(blockPos.add(-10, -10, -10), blockPos.add(10, 10, 10))) {
            FluidState fluidState2 = blockRenderView.getFluidState(blockPos3);
            if (fluidState2.matches(FluidTags.WATER)) {
                DebugRenderer.method_23105(
                    String.valueOf(fluidState2.getLevel()),
                    blockPos3.getX() + 0.5,
                    blockPos3.getY() + fluidState2.getHeight(blockRenderView, blockPos3),
                    blockPos3.getZ() + 0.5,
                    -16777216
                );
            }
        }

        RenderSystem.enableTexture();
        RenderSystem.disableBlend();
    }
}

