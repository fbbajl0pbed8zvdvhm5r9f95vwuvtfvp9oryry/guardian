package net.minecraft.client.gl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface FramebufferManager {
    int createFramebuffer();

    void setupFramebuffer(int framebuffer, int colorAttachment, int depthAttachment, int mipLevel, boolean bindFramebuffer);
}

