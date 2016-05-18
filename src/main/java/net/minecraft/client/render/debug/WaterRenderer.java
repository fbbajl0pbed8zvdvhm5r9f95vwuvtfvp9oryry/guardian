package net.minecraft.client.render.debug;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.world.WorldRenderer;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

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
        BlockPos blockPos = this.minecraft.player.getCommandSourceBlockPos();
        World world = this.minecraft.player.world;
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

        for (BlockPos blockPos2 : BlockPos.PooledMutable.iterateRegion(blockPos.add(-10, -10, -10), blockPos.add(10, 10, 10))) {
            BlockState blockState = world.getBlockState(blockPos2);
            if (blockState.getBlock() == Blocks.WATER || blockState.getBlock() == Blocks.FLOWING_WATER) {
                double d = BoatEntity.m_08161443(blockState, world, blockPos2);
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

        for (BlockPos blockPos3 : BlockPos.PooledMutable.iterateRegion(blockPos.add(-10, -10, -10), blockPos.add(10, 10, 10))) {
            BlockState blockState2 = world.getBlockState(blockPos3);
            if (blockState2.getBlock() == Blocks.WATER || blockState2.getBlock() == Blocks.FLOWING_WATER) {
                Integer integer = blockState2.get(LiquidBlock.LEVEL);
                double e = integer > 7 ? 0.9 : 1.0 - 0.11 * integer.intValue();
                String string = blockState2.getBlock() == Blocks.FLOWING_WATER ? "f" : "s";
                DebugRenderer.renderText(string + " " + integer, blockPos3.getX() + 0.5, blockPos3.getY() + e, blockPos3.getZ() + 0.5, f, -16777216);
            }
        }

        GlStateManager.enableTexture();
        GlStateManager.disableBlend();
    }
}

