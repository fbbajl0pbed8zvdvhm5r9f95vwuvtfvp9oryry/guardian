package net.minecraft.client.render.world;

import java.nio.Buffer;
import java.nio.IntBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.MemoryTracker;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ChunkRenderer {
    private int x;
    private int y;
    private int z;
    private double offsetX;
    private double offsetY;
    private double offsetZ;
    private IntBuffer glListBuffer = MemoryTracker.createIntBuffer(65536);
    private boolean initialized = false;
    private boolean rendered = false;

    public void init(int var1, int var2, int var3, double var4, double var6, double var8) {
        this.initialized = true;
        ((Buffer)this.glListBuffer).clear();
        this.x = var1;
        this.y = var2;
        this.z = var3;
        this.offsetX = var4;
        this.offsetY = var6;
        this.offsetZ = var8;
    }

    public boolean isAt(int var1, int var2, int var3) {
        return !this.initialized ? false : var1 == this.x && var2 == this.y && var3 == this.z;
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
                GL11.glPushMatrix();
                GL11.glTranslatef((float)(this.x - this.offsetX), (float)(this.y - this.offsetY), (float)(this.z - this.offsetZ));
                GL11.glCallLists(this.glListBuffer);
                GL11.glPopMatrix();
            }
        }
    }

    public void clear() {
        this.initialized = false;
        this.rendered = false;
    }
}

