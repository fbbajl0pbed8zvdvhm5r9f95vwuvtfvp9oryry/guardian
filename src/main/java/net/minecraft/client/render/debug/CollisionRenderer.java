package net.minecraft.client.render.debug;

import com.mojang.blaze3d.platform.GlStateManager;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.world.WorldRenderer;
import net.minecraft.util.Utils;

@Environment(EnvType.CLIENT)
public class CollisionRenderer implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft minecraft;
    private double lastUpdateTime = Double.MIN_VALUE;
    private List<VoxelShape> collisions = Collections.emptyList();

    public CollisionRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override
    public void render(long l) {
        Camera camera = this.minecraft.gameRenderer.m_8594964();
        double d = Utils.getTimeNanos();
        if (d - this.lastUpdateTime > 1.0E8) {
            this.lastUpdateTime = d;
            this.collisions = camera.m_6583901()
                .world
                .getCollisions(camera.m_6583901(), camera.m_6583901().getShape().expand(6.0), Collections.emptySet())
                .collect(Collectors.toList());
        }

        double e = camera.m_0477329().x;
        double f = camera.m_0477329().y;
        double g = camera.m_0477329().z;
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.lineWidth(2.0F);
        GlStateManager.disableTexture();
        GlStateManager.depthMask(false);

        for (VoxelShape voxelShape : this.collisions) {
            WorldRenderer.m_5361183(voxelShape, -e, -f, -g, 1.0F, 1.0F, 1.0F, 1.0F);
        }

        GlStateManager.depthMask(true);
        GlStateManager.enableTexture();
        GlStateManager.disableBlend();
    }
}

