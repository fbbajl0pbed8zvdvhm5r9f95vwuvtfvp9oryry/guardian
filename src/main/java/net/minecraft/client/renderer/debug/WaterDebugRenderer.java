package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Iterator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;

@Environment(EnvType.CLIENT)
public class WaterDebugRenderer implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft minecraft;

    public WaterDebugRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    public void render(PoseStack poseStack, MultiBufferSource multiBufferSource, double d, double e, double f, long l) {
        BlockPos blockPos = this.minecraft.player.getCommandSenderBlockPosition();
        LevelReader levelReader = this.minecraft.player.level;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.color4f(0.0F, 1.0F, 0.0F, 0.75F);
        RenderSystem.disableTexture();
        RenderSystem.lineWidth(6.0F);
        Iterator var13 = BlockPos.betweenClosed(blockPos.offset(-10, -10, -10), blockPos.offset(10, 10, 10)).iterator();

        BlockPos blockPos3;
        FluidState fluidState2;
        while(var13.hasNext()) {
            blockPos3 = (BlockPos)var13.next();
            fluidState2 = levelReader.getFluidState(blockPos3);
            if (fluidState2.is(FluidTags.WATER)) {
                double g = (double)((float)blockPos3.getY() + fluidState2.getHeight(levelReader, blockPos3));
                DebugRenderer.renderFilledBox((new AABB((double)((float)blockPos3.getX() + 0.01F), (double)((float)blockPos3.getY() + 0.01F), (double)((float)blockPos3.getZ() + 0.01F), (double)((float)blockPos3.getX() + 0.99F), g, (double)((float)blockPos3.getZ() + 0.99F))).move(-d, -e, -f), 1.0F, 1.0F, 1.0F, 0.2F);
            }
        }

        var13 = BlockPos.betweenClosed(blockPos.offset(-10, -10, -10), blockPos.offset(10, 10, 10)).iterator();

        while(var13.hasNext()) {
            blockPos3 = (BlockPos)var13.next();
            fluidState2 = levelReader.getFluidState(blockPos3);
            if (fluidState2.is(FluidTags.WATER)) {
                DebugRenderer.renderFloatingText(String.valueOf(fluidState2.getAmount()), (double)blockPos3.getX() + 0.5, (double)((float)blockPos3.getY() + fluidState2.getHeight(levelReader, blockPos3)), (double)blockPos3.getZ() + 0.5, -16777216);
            }
        }

        RenderSystem.enableTexture();
        RenderSystem.disableBlend();
    }
}

