package net.minecraft.client.render.vertex;

import java.nio.ByteBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.GLX;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class VertexBuffer {
    private int id;
    private final VertexFormat format;
    private int vertexCount;

    public VertexBuffer(VertexFormat var1) {
        this.format = var1;
        this.id = GLX.genBuffers();
    }

    public void bind() {
        GLX.bindBuffer(GLX.GL_ARRAY_BUFFER, this.id);
    }

    public void upload(ByteBuffer var1, int var2) {
        this.bind();
        GLX.bufferData(GLX.GL_ARRAY_BUFFER, var1, 35044);
        this.unbind();
        this.vertexCount = var2 / this.format.getVertexSize();
    }

    public void draw(int var1) {
        GL11.glDrawArrays(var1, 0, this.vertexCount);
    }

    public void unbind() {
        GLX.bindBuffer(GLX.GL_ARRAY_BUFFER, 0);
    }

    public void delete() {
        if (this.id >= 0) {
            GLX.deleteBuffers(this.id);
            this.id = -1;
        }
    }
}

