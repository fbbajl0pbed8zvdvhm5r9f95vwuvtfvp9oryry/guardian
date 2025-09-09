package net.minecraft.client.render.command;

import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.Queue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11977$class_12051;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.particle.BillboardParticleSubmittable;
import net.minecraft.client.texture.TextureManager;

@Environment(EnvType.CLIENT)
public class LayeredCustomCommandRenderer implements AutoCloseable {
    private final Queue<class_11977$class_12051> field_62989 = new ArrayDeque<>();
    private final List<class_11977$class_12051> field_62990 = new ArrayList<>();

    public void render(BatchingRenderCommandQueue queue) {
        if (!queue.getLayeredCustomCommands().isEmpty()) {
            GpuDevice gpuDevice = RenderSystem.getDevice();
            MinecraftClient minecraftClient = MinecraftClient.getInstance();
            TextureManager textureManager = minecraftClient.getTextureManager();
            Framebuffer framebuffer = minecraftClient.getFramebuffer();
            Framebuffer framebuffer2 = minecraftClient.worldRenderer.getParticlesFramebuffer();

            for (OrderedRenderCommandQueue.LayeredCustom layeredCustom : queue.getLayeredCustomCommands()) {
                class_11977$class_12051 autoCloseable = this.field_62989.poll();
                if (autoCloseable == null) {
                    autoCloseable = new class_11977$class_12051();
                }

                this.field_62990.add(autoCloseable);
                BillboardParticleSubmittable.class_12041 record = layeredCustom.method_74755(autoCloseable);
                if (record != null) {
                    try (RenderPass renderPass = gpuDevice.createCommandEncoder()
                            .createRenderPass(
                                () -> "Particles - Main",
                                framebuffer.getColorAttachmentView(),
                                OptionalInt.empty(),
                                framebuffer.getDepthAttachmentView(),
                                OptionalDouble.empty()
                            )) {
                        this.method_74831(renderPass);
                        layeredCustom.draw(record, autoCloseable, renderPass, textureManager, false);
                        if (framebuffer2 == null) {
                            layeredCustom.draw(record, autoCloseable, renderPass, textureManager, true);
                        }
                    }

                    if (framebuffer2 != null) {
                        try (RenderPass renderPass2 = gpuDevice.createCommandEncoder()
                                .createRenderPass(
                                    () -> "Particles - Transparent",
                                    framebuffer2.getColorAttachmentView(),
                                    OptionalInt.empty(),
                                    framebuffer2.getDepthAttachmentView(),
                                    OptionalDouble.empty()
                                )) {
                            this.method_74831(renderPass2);
                            layeredCustom.draw(record, autoCloseable, renderPass2, textureManager, true);
                        }
                    }
                }
            }
        }
    }

    public void method_74830() {
        for (class_11977$class_12051 autoCloseable : this.field_62990) {
            autoCloseable.method_74836();
        }

        this.field_62989.addAll(this.field_62990);
        this.field_62990.clear();
    }

    private void method_74831(RenderPass renderPass) {
        renderPass.setUniform("Projection", RenderSystem.getProjectionMatrixBuffer());
        renderPass.setUniform("Fog", RenderSystem.getShaderFog());
        renderPass.bindSampler("Sampler2", MinecraftClient.getInstance().gameRenderer.getLightmapTextureManager().getGlTextureView());
    }

    @Override
    public void close() {
        this.field_62989.forEach(class_11977$class_12051::close);
    }
}

