package net.minecraft.client.gl;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class SamplerCache {
    private final GpuSampler[] samplers = new GpuSampler[16];

    public void init() {
        GpuDevice gpuDevice = RenderSystem.getDevice();
        if (AddressMode.values().length == 2 && FilterMode.values().length == 2) {
            for (AddressMode addressMode : AddressMode.values()) {
                for (AddressMode addressMode2 : AddressMode.values()) {
                    for (FilterMode filterMode : FilterMode.values()) {
                        for (FilterMode filterMode2 : FilterMode.values()) {
                            this.samplers[toIndex(addressMode, addressMode2, filterMode, filterMode2)] = gpuDevice.createSampler(
                                addressMode, addressMode2, filterMode, filterMode2, 1
                            );
                        }
                    }
                }
            }
        } else {
            throw new IllegalStateException("AddressMode and FilterMode enum sizes must be 2 - if you expanded them, please update SamplerCache");
        }
    }

    public GpuSampler get(AddressMode addressModeU, AddressMode addressModeV, FilterMode minFilterMode, FilterMode magFilterMode) {
        return this.samplers[toIndex(addressModeU, addressModeV, minFilterMode, magFilterMode)];
    }

    public GpuSampler get(FilterMode filterMode) {
        return this.get(AddressMode.CLAMP_TO_EDGE, AddressMode.CLAMP_TO_EDGE, filterMode, filterMode);
    }

    public GpuSampler getRepeated(FilterMode filterMode) {
        return this.get(AddressMode.REPEAT, AddressMode.REPEAT, filterMode, filterMode);
    }

    public void close() {
        for (GpuSampler gpuSampler : this.samplers) {
            gpuSampler.close();
        }
    }

    @VisibleForTesting
    static int toIndex(AddressMode addressModeU, AddressMode addressModeV, FilterMode minFilterMode, FilterMode magFilterMode) {
        int i = 0;
        i |= addressModeU.ordinal() & 1;
        i |= (addressModeV.ordinal() & 1) << 1;
        i |= (minFilterMode.ordinal() & 1) << 2;
        return i | (magFilterMode.ordinal() & 1) << 3;
    }
}

