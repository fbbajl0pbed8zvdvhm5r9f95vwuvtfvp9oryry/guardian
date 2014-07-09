package net.minecraft.client.render.world;

import java.nio.Buffer;
import java.nio.IntBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.MemoryTracker;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ChunkRenderer {
    private BlockPos origin = BlockPos.ORIGIN;
    private double offsetX;
    private double offsetY;
    private double offsetZ;
    private IntBuffer glListBuffer = MemoryTracker.createIntBuffer(65536);
    private boolean initialized;
    private boolean rendered;

    public void init(BlockPos var1, double var2, double var4, double var6) {
        this.initialized = true;
        ((Buffer)this.glListBuffer).clear();
        this.origin = new BlockPos(var1);
        this.offsetX = var2;
        this.offsetY = var4;
        this.offsetZ = var6;
    }

    public boolean isAt(BlockPos var1) {
        return !this.initialized ? false : var1.equals(this.origin);
    }

    public BlockPos getOrigin() {
        return this.origin;
    }

    public void addGlList(int var1) {
        this.glListBuffer.put(var1);
        if (this.glListBuffer.remaining() == 0) {
            this.render();
        }
    }

    public void render() {
        if (this.initialized) {
            if (!this.rendered) {
                ((Buffer)this.glListBuffer).flip();
                this.rendered = true;
            }

            if (this.glListBuffer.remaining() > 0) {
                GlStateManager.pushMatrix();
                GlStateManager.translatef(
                    (float)(this.origin.getX() - this.offsetX), (float)(this.origin.getY() - this.offsetY), (float)(this.origin.getZ() - this.offsetZ)
                );
                GL11.glCallLists(this.glListBuffer);
                GlStateManager.clearColor();
                GlStateManager.popMatrix();
            }
        }
    }

    public void clear() {
        this.initialized = false;
        this.rendered = false;
    }
}

