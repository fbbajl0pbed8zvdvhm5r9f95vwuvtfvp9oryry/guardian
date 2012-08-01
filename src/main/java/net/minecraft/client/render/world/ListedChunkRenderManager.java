package net.minecraft.client.render.world;

import java.nio.Buffer;
import java.nio.IntBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.GlAllocationUtils;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ListedChunkRenderManager {
    private int field_1931;
    private int field_1932;
    private int field_1933;
    private double field_1934;
    private double field_1935;
    private double field_1936;
    private IntBuffer field_1937 = GlAllocationUtils.allocateIntBuffer(65536);
    private boolean field_1938 = false;
    private boolean field_1939 = false;

    public void method_1394(int var1, int var2, int var3, double var4, double var6, double var8) {
        this.field_1938 = true;
        ((Buffer)this.field_1937).clear();
        this.field_1931 = var1;
        this.field_1932 = var2;
        this.field_1933 = var3;
        this.field_1934 = var4;
        this.field_1935 = var6;
        this.field_1936 = var8;
    }

    public boolean method_1393(int var1, int var2, int var3) {
        return !this.field_1938 ? false : var1 == this.field_1931 && var2 == this.field_1932 && var3 == this.field_1933;
    }

    public void method_1392(int var1) {
        this.field_1937.put(var1);
        if (this.field_1937.remaining() == 0) {
            this.method_1391();
        }
    }

    public void method_1391() {
        if (this.field_1938) {
            if (!this.field_1939) {
                ((Buffer)this.field_1937).flip();
                this.field_1939 = true;
            }

            if (this.field_1937.remaining() > 0) {
                GL11.glPushMatrix();
                GL11.glTranslatef(
                    (float)(this.field_1931 - this.field_1934), (float)(this.field_1932 - this.field_1935), (float)(this.field_1933 - this.field_1936)
                );
                GL11.glCallLists(this.field_1937);
                GL11.glPopMatrix();
            }
        }
    }

    public void method_1395() {
        this.field_1938 = false;
        this.field_1939 = false;
    }
}

