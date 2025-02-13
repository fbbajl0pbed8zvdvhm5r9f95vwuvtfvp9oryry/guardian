package net.minecraft.client.gl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.ClosableFactory;
import net.minecraft.util.math.ColorHelper;

@Environment(EnvType.CLIENT)
public record SimpleFramebufferFactory(int width, int height, boolean useDepth, int clearColor) implements ClosableFactory<Framebuffer> {
    public Framebuffer create() {
        return new SimpleFramebuffer(null, this.width, this.height, this.useDepth);
    }

    public void prepare(Framebuffer framebuffer) {
        framebuffer.clear(
            ColorHelper.getRedFloat(this.clearColor),
            ColorHelper.getGreenFloat(this.clearColor),
            ColorHelper.getBlueFloat(this.clearColor),
            ColorHelper.getAlphaFloat(this.clearColor)
        );
    }

    public void close(Framebuffer framebuffer) {
        framebuffer.delete();
    }

    @Override
    public boolean equals(ClosableFactory<?> factory) {
        return !(factory instanceof SimpleFramebufferFactory simpleFramebufferFactory)
            ? false
            : this.width == simpleFramebufferFactory.width
                && this.height == simpleFramebufferFactory.height
                && this.useDepth == simpleFramebufferFactory.useDepth;
    }
}

