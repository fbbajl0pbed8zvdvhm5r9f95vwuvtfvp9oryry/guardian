package net.minecraft.client.render.vertex;

import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.GLX;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class Tesselator {
    private BufferBuilder bufferBuilder;
    private static final Tesselator INSTANCE = new Tesselator(2097152);

    public static Tesselator getInstance() {
        return INSTANCE;
    }

    public Tesselator(int var1) {
        this.bufferBuilder = new BufferBuilder(var1);
    }

    public int end() {
        int var1 = this.bufferBuilder.end();
        if (var1 > 0) {
            VertexFormat var2 = this.bufferBuilder.getFormat();
            int var3 = var2.getVertexSize();
            ByteBuffer var4 = this.bufferBuilder.getBuffer();
            List var5 = var2.getElements();

            for (VertexFormatElement var7 : var5) {
                VertexFormatElement__Usage var8 = var7.getUsage();
                int var9 = var7.getType().getGlCode();
                int var10 = var7.getIndex();
                switch (var8) {
                    case POSITION:
                        ((Buffer)var4).position(var7.getFormatSize());
                        GL11.glVertexPointer(var7.getCount(), var9, var3, var4);
                        GL11.glEnableClientState(32884);
                        break;
                    case UV:
                        ((Buffer)var4).position(var7.getFormatSize());
                        GLX.clientActiveTexture(GLX.GL_TEXTURE0 + var10);
                        GL11.glTexCoordPointer(var7.getCount(), var9, var3, var4);
                        GL11.glEnableClientState(32888);
                        GLX.clientActiveTexture(GLX.GL_TEXTURE0);
                        break;
                    case COLOR:
                        ((Buffer)var4).position(var7.getFormatSize());
                        GL11.glColorPointer(var7.getCount(), var9, var3, var4);
                        GL11.glEnableClientState(32886);
                        break;
                    case NORMAL:
                        ((Buffer)var4).position(var7.getFormatSize());
                        GL11.glNormalPointer(var9, var3, var4);
                        GL11.glEnableClientState(32885);
                }
            }

            GL11.glDrawArrays(this.bufferBuilder.getDrawMode(), 0, this.bufferBuilder.getVertexCount());

            for (VertexFormatElement var12 : var5) {
                VertexFormatElement__Usage var13 = var12.getUsage();
                int var14 = var12.getIndex();
                switch (var13) {
                    case POSITION:
                        GL11.glDisableClientState(32884);
                        break;
                    case UV:
                        GLX.clientActiveTexture(GLX.GL_TEXTURE0 + var14);
                        GL11.glDisableClientState(32888);
                        GLX.clientActiveTexture(GLX.GL_TEXTURE0);
                        break;
                    case COLOR:
                        GL11.glDisableClientState(32886);
                        break;
                    case NORMAL:
                        GL11.glDisableClientState(32885);
                }
            }
        }

        this.bufferBuilder.clear();
        return var1;
    }

    public BufferBuilder__State buildState(float var1, float var2, float var3) {
        return this.bufferBuilder.buildState(var1, var2, var3);
    }

    public void setState(BufferBuilder__State var1) {
        this.bufferBuilder.setState(var1);
    }

    public void begin() {
        this.bufferBuilder.begin(7);
    }

    public void begin(int var1) {
        this.bufferBuilder.begin(var1);
    }

    public void brightness(int var1) {
        this.bufferBuilder.brightness(var1);
    }

    public void color(float var1, float var2, float var3) {
        this.bufferBuilder.color((int)(var1 * 255.0F), (int)(var2 * 255.0F), (int)(var3 * 255.0F));
    }

    public void color(float var1, float var2, float var3, float var4) {
        this.bufferBuilder.color((int)(var1 * 255.0F), (int)(var2 * 255.0F), (int)(var3 * 255.0F), (int)(var4 * 255.0F));
    }

    public void position(int var1, int var2, int var3, int var4) {
        this.bufferBuilder.lightColor(var1, var2, var3, var4);
    }

    public void postPosition(double var1, double var3, double var5) {
        this.bufferBuilder.postPosition(var1, var3, var5);
    }

    public void multiplyColor(float var1, float var2, float var3, int var4) {
        this.bufferBuilder.multiplyColor(var1, var2, var3, var4);
    }

    public void setColor(float var1, float var2, float var3, float var4, int var5) {
        this.bufferBuilder.setColor(var1, var2, var3, var4, var5);
    }

    public void color(int var1, int var2, int var3, int var4) {
        this.bufferBuilder.color(var1, var2, var3, var4);
    }

    public void vertex(double var1, double var3, double var5, double var7, double var9) {
        this.bufferBuilder.vertex(var1, var3, var5, var7, var9);
    }

    public void format(VertexFormat var1) {
        this.bufferBuilder.format(var1);
    }

    public void vertices(int[] var1) {
        this.bufferBuilder.vertices(var1);
    }

    public void vertex(double var1, double var3, double var5) {
        this.bufferBuilder.vertex(var1, var3, var5);
    }

    public void color(int var1) {
        this.bufferBuilder.color(var1);
    }

    public void color(int var1, int var2) {
        this.bufferBuilder.color(var1, var2);
    }

    public void uncolored() {
        this.bufferBuilder.uncolored();
    }

    public void normal(float var1, float var2, float var3) {
        this.bufferBuilder.normal(var1, var2, var3);
    }

    public void postNormal(float var1, float var2, float var3) {
        this.bufferBuilder.postNormal(var1, var2, var3);
    }

    public void offset(double var1, double var3, double var5) {
        this.bufferBuilder.offset(var1, var3, var5);
    }
}

