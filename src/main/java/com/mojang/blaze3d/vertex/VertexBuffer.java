package com.mojang.blaze3d.vertex;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import java.nio.ByteBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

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
        GLX.bindBuffer(GLX.f_85492075, this.id);
    }

    public void upload(ByteBuffer byteBuffer) {
        this.bind();
        GLX.bufferData(GLX.f_85492075, byteBuffer, 35044);
        unbind();
        this.vertexCount = byteBuffer.limit() / this.format.getVertexSize();
    }

    public void draw(int i) {
        GlStateManager.drawArrays(i, 0, this.vertexCount);
    }

    public static void unbind() {
        GLX.bindBuffer(GLX.f_85492075, 0);
    }

    public void delete() {
        if (this.id >= 0) {
            GLX.deleteBuffers(this.id);
            this.id = -1;
        }
    }
}

