package net.minecraft.client.texture;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.textures.GpuTexture;
import java.nio.ByteBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_7764$class_12298;
import net.minecraft.client.render.SpriteTexturedVertexConsumer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public class Sprite implements AutoCloseable {
    private final Identifier atlasId;
    private final SpriteContents contents;
    private final int x;
    private final int y;
    private final float minU;
    private final float maxU;
    private final float minV;
    private final float maxV;
    private final int field_64248;

    protected Sprite(Identifier atlasId, SpriteContents contents, int atlasWidth, int atlasHeight, int i, int y, int j) {
        this.atlasId = atlasId;
        this.contents = contents;
        this.field_64248 = j;
        this.x = i;
        this.y = y;
        this.minU = (float)(i + j) / atlasWidth;
        this.maxU = (float)(i + j + contents.getWidth()) / atlasWidth;
        this.minV = (float)(y + j) / atlasHeight;
        this.maxV = (float)(y + j + contents.getHeight()) / atlasHeight;
    }

    public int getX() {
        return this.x;
    }

    public int getY() {
        return this.y;
    }

    public float getMinU() {
        return this.minU;
    }

    public float getMaxU() {
        return this.maxU;
    }

    public SpriteContents getContents() {
        return this.contents;
    }

    public class_7764.@Nullable class_7764$class_12298 method_76319(GpuBufferSlice gpuBufferSlice, int i) {
        return this.contents.createAnimator(gpuBufferSlice, i);
    }

    public float getFrameU(float frame) {
        float f = this.maxU - this.minU;
        return this.minU + f * frame;
    }

    public float getMinV() {
        return this.minV;
    }

    public float getMaxV() {
        return this.maxV;
    }

    public float getFrameV(float frame) {
        float f = this.maxV - this.minV;
        return this.minV + f * frame;
    }

    public Identifier getAtlasId() {
        return this.atlasId;
    }

    @Override
    public String toString() {
        return "TextureAtlasSprite{contents='" + this.contents + "', u0=" + this.minU + ", u1=" + this.maxU + ", v0=" + this.minV + ", v1=" + this.maxV + "}";
    }

    public void upload(GpuTexture texture, int i) {
        this.contents.upload(texture, i);
    }

    public VertexConsumer getTextureSpecificVertexConsumer(VertexConsumer consumer) {
        return new SpriteTexturedVertexConsumer(consumer, this);
    }

    boolean isAnimated() {
        return this.contents.isAnimated();
    }

    public void method_76320(ByteBuffer byteBuffer, int i, int j, int k, int l, int m) {
        for (int n = 0; n <= j; n++) {
            Std140Builder.intoBuffer(MemoryUtil.memSlice(byteBuffer, i + n * m, m))
                .putMat4f(new Matrix4f().ortho2D(0.0F, k >> n, 0.0F, l >> n))
                .putMat4f(
                    new Matrix4f()
                        .translate(this.x >> n, this.y >> n, 0.0F)
                        .scale(this.contents.getWidth() + this.field_64248 * 2 >> n, this.contents.getHeight() + this.field_64248 * 2 >> n, 1.0F)
                )
                .putFloat((float)this.field_64248 / this.contents.getWidth())
                .putFloat((float)this.field_64248 / this.contents.getHeight())
                .putInt(n);
        }
    }

    @Override
    public void close() {
        this.contents.close();
    }
}

