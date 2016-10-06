package net.minecraft.client.render.debug;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.world.WorldRenderer;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class CollisionRenderer implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft minecraft;
    private PlayerEntity player;
    private double x;
    private double y;
    private double z;

    public CollisionRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override
    public void render(float f, long l) {
        this.player = this.minecraft.player;
        this.x = this.player.prevX + (this.player.x - this.player.prevX) * f;
        this.y = this.player.prevY + (this.player.y - this.player.prevY) * f;
        this.z = this.player.prevZ + (this.player.z - this.player.prevZ) * f;
        World world = this.minecraft.player.world;
        List<Box> list = world.getCollisions(this.player, this.player.getShape().grown(4.0, 4.0, 4.0));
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

        for (Box box : list) {
            WorldRenderer.renderOutlineShape(box.expand(0.002).moved(-this.x, -this.y, -this.z), 1.0F, 1.0F, 1.0F, 1.0F);
        }

        GlStateManager.depthMask(true);
        GlStateManager.enableTexture();
        GlStateManager.disableBlend();
    }
}

