package net.minecraft.client.gl;

import com.mojang.blaze3d.opengl.GlConst;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL33C;

@Environment(EnvType.CLIENT)
public class GlSampler extends GpuSampler {
    private final int samplerId;
    private final AddressMode addressModeU;
    private final AddressMode addressModeV;
    private final FilterMode minFilterMode;
    private final FilterMode magFilterMode;
    private boolean closed;

    public GlSampler(AddressMode addressModeU, AddressMode addressModeV, FilterMode minFilterMode, FilterMode magFilterMode) {
        this.addressModeU = addressModeU;
        this.addressModeV = addressModeV;
        this.minFilterMode = minFilterMode;
        this.magFilterMode = magFilterMode;
        this.samplerId = GL33C.glGenSamplers();
        GL33C.glSamplerParameteri(this.samplerId, 10242, GlConst.toGl(addressModeU));
        GL33C.glSamplerParameteri(this.samplerId, 10243, GlConst.toGl(addressModeV));
        switch (minFilterMode) {
            case NEAREST:
                GL33C.glSamplerParameteri(this.samplerId, 10241, 9986);
                break;
            case LINEAR:
                GL33C.glSamplerParameteri(this.samplerId, 10241, 9987);
        }

        switch (magFilterMode) {
            case NEAREST:
                GL33C.glSamplerParameteri(this.samplerId, 10240, 9728);
                break;
            case LINEAR:
                GL33C.glSamplerParameteri(this.samplerId, 10240, 9729);
        }
    }

    public int getSamplerId() {
        return this.samplerId;
    }

    @Override
    public AddressMode getAddressModeU() {
        return this.addressModeU;
    }

    @Override
    public AddressMode getAddressModeV() {
        return this.addressModeV;
    }

    @Override
    public FilterMode getMinFilterMode() {
        return this.minFilterMode;
    }

    @Override
    public FilterMode getMagFilterMode() {
        return this.magFilterMode;
    }

    @Override
    public void close() {
        if (!this.closed) {
            this.closed = true;
            GL33C.glDeleteSamplers(this.samplerId);
        }
    }

    public boolean isClosed() {
        return this.closed;
    }
}

