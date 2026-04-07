package com.mojang.blaze3d.opengl;

import com.mojang.blaze3d.systems.CommandEncoderBackend;
import com.mojang.blaze3d.systems.GpuSurface;
import com.mojang.blaze3d.systems.GpuSurfaceBackend;
import com.mojang.blaze3d.systems.SurfaceException;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.glfw.GLFW;

@Environment(EnvType.CLIENT)
public class GlSurface implements GpuSurfaceBackend {
    private final long windowHandle;

    public GlSurface(final long windowHandle) {
        this.windowHandle = windowHandle;
    }

    @Override
    public void configure(final GpuSurface.Configuration config) throws SurfaceException {
        GLFW.glfwSwapInterval(config.vsync() ? 1 : 0);
    }

    @Override
    public boolean isSuboptimal() {
        return false;
    }

    @Override
    public void acquireNextTexture() {
    }

    @Override
    public void blitFromTexture(final CommandEncoderBackend commandEncoder, final GpuTextureView textureView) {
        ((GlCommandEncoder)commandEncoder).presentTexture(textureView);
    }

    @Override
    public void present() {
        GLFW.glfwSwapBuffers(this.windowHandle);
    }

    @Override
    public void close() {
    }
}

