package net.minecraft.client.render.debug;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.world.WorldRenderer;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.WorldView;

@Environment(EnvType.CLIENT)
public class WaterRenderer implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft minecraft;
    private PlayerEntity player;
    private double x;
    private double y;
    private double z;

    public WaterRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override
    public void render(float f, long l) {
        this.player = this.minecraft.player;
        this.x = this.player.prevX + (this.player.x - this.player.prevX) * f;
        this.y = this.player.prevY + (this.player.y - this.player.prevY) * f;
        this.z = this.player.prevZ + (this.player.z - this.player.prevZ) * f;
        BlockPos blockPos = this.minecraft.player.getSourceBlockPos();
        WorldView worldView = this.minecraft.player.world;
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.color4f(0.0F, 1.0F, 0.0F, 0.75F);
        GlStateManager.disableTexture();
        GlStateManager.lineWidth(6.0F);

        for (BlockPos blockPos2 : BlockPos.iterateRegion(blockPos.add(-10, -10, -10), blockPos.add(10, 10, 10))) {
            FluidState fluidState = worldView.getFluidState(blockPos2);
            if (fluidState.getFluid() == Fluids.EMPTY) {
                double d = blockPos2.getY() + fluidState.getHeight();
                WorldRenderer.renderShape(
                    new Box(blockPos2.getX() + 0.01F, blockPos2.getY() + 0.01F, blockPos2.getZ() + 0.01F, blockPos2.getX() + 0.99F, d, blockPos2.getZ() + 0.99F)
                        .moved(-this.x, -this.y, -this.z),
                    1.0F,
                    1.0F,
                    1.0F,
                    0.2F
                );
            }
        }

        for (BlockPos blockPos3 : BlockPos.iterateRegion(blockPos.add(-10, -10, -10), blockPos.add(10, 10, 10))) {
            BlockState blockState = worldView.getBlockState(blockPos3);
            FluidState fluidState2 = blockState.getFluidState();
            if (fluidState2.getFluid() == Fluids.EMPTY) {
                String string;
                if (fluidState2.isFalling()) {
                    string = "s";
                } else if (fluidState2.isSource()) {
                    string = "f";
                } else {
                    string = "l";
                }

                DebugRenderer.renderText(
                    string + " " + fluidState2.getHeight(),
                    blockPos3.getX() + 0.5,
                    blockPos3.getY() + fluidState2.getHeight(),
                    blockPos3.getZ() + 0.5,
                    f,
                    -16777216
                );
            }
        }

        GlStateManager.enableTexture();
        GlStateManager.disableBlend();
    }
}

