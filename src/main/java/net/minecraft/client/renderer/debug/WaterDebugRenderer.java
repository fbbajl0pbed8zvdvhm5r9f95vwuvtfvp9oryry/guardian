package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Iterator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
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

    public void render(long l) {
        Camera camera = this.minecraft.gameRenderer.getMainCamera();
        double d = camera.getPosition().x;
        double e = camera.getPosition().y;
        double f = camera.getPosition().z;
        BlockPos blockPos = this.minecraft.player.getCommandSenderBlockPosition();
        LevelReader levelReader = this.minecraft.player.level;
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        RenderSystem.color4f(0.0F, 1.0F, 0.0F, 0.75F);
        RenderSystem.disableTexture();
        RenderSystem.lineWidth(6.0F);
        Iterator var12 = BlockPos.betweenClosed(blockPos.offset(-10, -10, -10), blockPos.offset(10, 10, 10)).iterator();

        BlockPos blockPos3;
        FluidState fluidState2;
        while(var12.hasNext()) {
            blockPos3 = (BlockPos)var12.next();
            fluidState2 = levelReader.getFluidState(blockPos3);
            if (fluidState2.is(FluidTags.WATER)) {
                double g = (double)((float)blockPos3.getY() + fluidState2.getHeight(levelReader, blockPos3));
                DebugRenderer.renderFilledBox((new AABB((double)((float)blockPos3.getX() + 0.01F), (double)((float)blockPos3.getY() + 0.01F), (double)((float)blockPos3.getZ() + 0.01F), (double)((float)blockPos3.getX() + 0.99F), g, (double)((float)blockPos3.getZ() + 0.99F))).move(-d, -e, -f), 1.0F, 1.0F, 1.0F, 0.2F);
            }
        }

        var12 = BlockPos.betweenClosed(blockPos.offset(-10, -10, -10), blockPos.offset(10, 10, 10)).iterator();

        while(var12.hasNext()) {
            blockPos3 = (BlockPos)var12.next();
            fluidState2 = levelReader.getFluidState(blockPos3);
            if (fluidState2.is(FluidTags.WATER)) {
                DebugRenderer.renderFloatingText(String.valueOf(fluidState2.getAmount()), (double)blockPos3.getX() + 0.5, (double)((float)blockPos3.getY() + fluidState2.getHeight(levelReader, blockPos3)), (double)blockPos3.getZ() + 0.5, -16777216);
            }
        }

        RenderSystem.enableTexture();
        RenderSystem.disableBlend();
    }
}

