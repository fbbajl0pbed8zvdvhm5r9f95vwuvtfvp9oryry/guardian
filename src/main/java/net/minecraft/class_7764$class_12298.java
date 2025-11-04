package net.minecraft;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.texture.SpriteContents;

@Environment(EnvType.CLIENT)
public class class_7764$class_12298 implements AutoCloseable {
    private int field_64236;
    private int field_64237;
    private final SpriteContents.Animation field_64238;
    private final Int2ObjectMap<GpuTextureView> field_64239;
    private final GpuBufferSlice[] field_64240;
    private boolean field_64241;

    class_7764$class_12298(
        final SpriteContents spriteContents,
        final SpriteContents.Animation animation,
        final Int2ObjectMap int2ObjectMap,
        final GpuBufferSlice[] gpuBufferSlices
    ) {
        this.field_64238 = animation;
        this.field_64239 = int2ObjectMap;
        this.field_64240 = gpuBufferSlices;
    }

    public void method_76307() {
        this.field_64237++;
        this.field_64241 = false;
        SpriteContents.AnimationFrame animationFrame = this.field_64238.frames.get(this.field_64236);
        if (this.field_64237 >= animationFrame.time) {
            int i = animationFrame.index;
            this.field_64236 = (this.field_64236 + 1) % this.field_64238.frames.size();
            this.field_64237 = 0;
            int j = this.field_64238.frames.get(this.field_64236).index;
            if (i != j) {
                this.field_64241 = true;
            }
        }
    }

    public GpuBufferSlice method_76308(int i) {
        return this.field_64240[i];
    }

    public boolean method_76310() {
        return this.field_64238.interpolation || this.field_64241;
    }

    public void method_76309(RenderPass renderPass, GpuBufferSlice gpuBufferSlice) {
        GpuSampler gpuSampler = RenderSystem.getSamplerCache().method_76520(FilterMode.NEAREST, true);
        List<SpriteContents.AnimationFrame> list = this.field_64238.frames;
        int i = list.get(this.field_64236).index;
        float f = (float)this.field_64237 / this.field_64238.frames.get(this.field_64236).time;
        int j = (int)(f * 1000.0F);
        if (this.field_64238.interpolation) {
            int k = list.get((this.field_64236 + 1) % list.size()).index;
            renderPass.setPipeline(RenderPipelines.ANIMATE_SPRITE_INTERPOLATE);
            renderPass.bindTexture("CurrentSprite", this.field_64239.get(i), gpuSampler);
            renderPass.bindTexture("NextSprite", this.field_64239.get(k), gpuSampler);
        } else if (this.field_64241) {
            renderPass.setPipeline(RenderPipelines.ANIMATE_SPRITE_BLIT);
            renderPass.bindTexture("Sprite", this.field_64239.get(i), gpuSampler);
        }

        renderPass.setUniform("SpriteAnimationInfo", gpuBufferSlice);
        renderPass.draw(j << 3, 6);
    }

    @Override
    public void close() {
        for (GpuTextureView gpuTextureView : this.field_64239.values()) {
            gpuTextureView.texture().close();
            gpuTextureView.close();
        }
    }
}

