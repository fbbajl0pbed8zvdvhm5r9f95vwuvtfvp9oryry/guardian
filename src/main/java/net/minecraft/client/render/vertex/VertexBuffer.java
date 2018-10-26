package net.minecraft.client.render.vertex;

import java.nio.ByteBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.system.GLX;
import net.minecraft.client.renderer.system.GlStateManager;

@Environment(EnvType.CLIENT)
public class VertexBuffer {
    private int id;
    private final VertexFormat format;
    private int vertexCount;

    public VertexBuffer(VertexFormat vertexFormat) {
        this.format = vertexFormat;
        this.id = GLX.genBuffers();
    }

    public void bind() {
        GLX.bindBuffer(GLX.GL_ARRAY_BUFFER, this.id);
    }

    public void upload(ByteBuffer byteBuffer) {
        this.bind();
        GLX.findBuffer(GLX.GL_ARRAY_BUFFER, byteBuffer, 35044);
        this.unbind();
        this.vertexCount = byteBuffer.limit() / this.format.getVertexSize();
    }

    public void draw(int i) {
        GlStateManager.m_24285567(i, 0, this.vertexCount);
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

