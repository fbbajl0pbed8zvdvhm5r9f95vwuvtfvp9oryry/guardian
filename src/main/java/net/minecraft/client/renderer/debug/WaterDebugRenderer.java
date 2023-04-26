package net.minecraft.client.renderer.debug;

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

    public void render(PoseStack poseStack, MultiBufferSource multiBufferSource, double d, double e, double f) {
        BlockPos blockPos = this.minecraft.player.blockPosition();
        LevelReader levelReader = this.minecraft.player.level();
        Iterator var11 = BlockPos.betweenClosed(blockPos.offset(-10, -10, -10), blockPos.offset(10, 10, 10)).iterator();

        BlockPos blockPos3;
        FluidState fluidState2;
        while(var11.hasNext()) {
            blockPos3 = (BlockPos)var11.next();
            fluidState2 = levelReader.getFluidState(blockPos3);
            if (fluidState2.is(FluidTags.WATER)) {
                double g = (double)((float)blockPos3.getY() + fluidState2.getHeight(levelReader, blockPos3));
                DebugRenderer.renderFilledBox(poseStack, multiBufferSource, (new AABB((double)((float)blockPos3.getX() + 0.01F), (double)((float)blockPos3.getY() + 0.01F), (double)((float)blockPos3.getZ() + 0.01F), (double)((float)blockPos3.getX() + 0.99F), g, (double)((float)blockPos3.getZ() + 0.99F))).move(-d, -e, -f), 0.0F, 1.0F, 0.0F, 0.15F);
            }
        }

        var11 = BlockPos.betweenClosed(blockPos.offset(-10, -10, -10), blockPos.offset(10, 10, 10)).iterator();

        while(var11.hasNext()) {
            blockPos3 = (BlockPos)var11.next();
            fluidState2 = levelReader.getFluidState(blockPos3);
            if (fluidState2.is(FluidTags.WATER)) {
                DebugRenderer.renderFloatingText(poseStack, multiBufferSource, String.valueOf(fluidState2.getAmount()), (double)blockPos3.getX() + 0.5, (double)((float)blockPos3.getY() + fluidState2.getHeight(levelReader, blockPos3)), (double)blockPos3.getZ() + 0.5, -16777216);
            }
        }

    }
}

