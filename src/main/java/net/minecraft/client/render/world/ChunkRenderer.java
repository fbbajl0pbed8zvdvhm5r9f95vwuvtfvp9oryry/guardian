package net.minecraft.client.render.world;

import com.google.common.collect.Lists;
import java.nio.Buffer;
import java.nio.IntBuffer;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.MemoryTracker;
import net.minecraft.client.render.vertex.VertexBuffer;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ChunkRenderer {
    private BlockPos origin = BlockPos.ORIGIN;
    private double offsetX;
    private double offsetY;
    private double offsetZ;
    private IntBuffer glListBuffer = MemoryTracker.createIntBuffer(65536);
    private List chunks = Lists.newArrayListWithCapacity(17424);
    private boolean initialized;
    private boolean rendered;

    public void init(BlockPos var1, double var2, double var4, double var6) {
        this.initialized = true;
        ((Buffer)this.glListBuffer).clear();
        this.chunks.clear();
        this.origin = new BlockPos(var1);
        this.offsetX = var2;
        this.offsetY = var4;
        this.offsetZ = var6;
    }

    public boolean isAt(BlockPos var1) {
        if (!this.initialized) {
            return false;
        } else if (var1.getX() != this.origin.getX()) {
            return false;
        } else {
            return var1.getY() != this.origin.getY() ? false : var1.getZ() == this.origin.getZ();
        }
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

    public void addChunk(RenderChunk var1) {
        this.chunks.add(var1);
    }

    public void renderLayer(BlockLayer var1) {
        if (GLX.useVbo()) {
            this.renderWithVbo(var1);
        } else {
            this.render();
        }
    }

    private void render() {
        if (this.initialized) {
            if (!this.rendered) {
                ((Buffer)this.glListBuffer).flip();
                this.rendered = true;
            }

            if (this.glListBuffer.remaining() > 0) {
                GlStateManager.pushMatrix();
                this.glTranslatef();
                GL11.glCallLists(this.glListBuffer);
                GlStateManager.clearColor();
                GlStateManager.popMatrix();
            }
        }
    }

    public void glTranslatef() {
        GlStateManager.translatef(
            (float)(this.origin.getX() - this.offsetX), (float)(this.origin.getY() - this.offsetY), (float)(this.origin.getZ() - this.offsetZ)
        );
    }

    private void renderWithVbo(BlockLayer var1) {
        if (this.initialized) {
            for (RenderChunk var3 : this.chunks) {
                VertexBuffer var4 = var3.getBuffer(var1.ordinal());
                GlStateManager.pushMatrix();
                this.glTranslatef();
                var3.glMultMatrix();
                var4.bind();
                this.m_42388738();
                var4.draw(7);
                GlStateManager.popMatrix();
            }

            GLX.bindBuffer(GLX.GL_ARRAY_BUFFER, 0);
            GlStateManager.clearColor();
        }
    }

    private void m_42388738() {
        GL11.glVertexPointer(3, 5126, 28, 0L);
        GL11.glColorPointer(4, 5121, 28, 12L);
        GL11.glTexCoordPointer(2, 5126, 28, 16L);
        GLX.clientActiveTexture(GLX.GL_TEXTURE1);
        GL11.glTexCoordPointer(2, 5122, 28, 24L);
        GLX.clientActiveTexture(GLX.GL_TEXTURE0);
    }

    public void clear() {
        this.initialized = false;
        this.rendered = false;
    }
}

