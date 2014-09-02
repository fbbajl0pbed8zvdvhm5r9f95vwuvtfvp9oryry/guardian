package net.minecraft.client.render;

import com.mojang.blaze3d.platform.GLX;
import java.nio.ByteBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class VertexBuffer {
    private int id;
    private final VertexFormat format;
    private int size;

    public VertexBuffer(VertexFormat var1) {
        this.format = var1;
        this.id = GLX.gl15GenBuffers();
    }

    public void bind() {
        GLX.gl15BindBuffer(GLX.arrayBuffer, this.id);
    }

    public void method_10329(ByteBuffer var1, int var2) {
        this.bind();
        GLX.gl15BufferData(GLX.arrayBuffer, var1, 35044);
        this.unbind();
        this.size = var2 / this.format.getVertexSize();
    }

    public void draw(int var1) {
        GL11.glDrawArrays(var1, 0, this.size);
    }

    public void unbind() {
        GLX.gl15BindBuffer(GLX.arrayBuffer, 0);
    }

    public void delete() {
        if (this.id >= 0) {
            GLX.gl15DeleteBuffers(this.id);
            this.id = -1;
        }
    }
}

