package com.mojang.blaze3d.systems;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class SamplerCache {
    private final GpuSampler[] samplers = new GpuSampler[16];

    public void initialize() {
        GpuDevice gpuDevice = RenderSystem.getDevice();
        if (AddressMode.values().length == 2 && FilterMode.values().length == 2) {
            for (AddressMode addressMode : AddressMode.values()) {
                for (AddressMode addressMode2 : AddressMode.values()) {
                    for (FilterMode filterMode : FilterMode.values()) {
                        for (FilterMode filterMode2 : FilterMode.values()) {
                            this.samplers[encode(addressMode, addressMode2, filterMode, filterMode2)] = gpuDevice.createSampler(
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

    public GpuSampler getSampler(AddressMode addressMode, AddressMode addressMode2, FilterMode filterMode, FilterMode filterMode2) {
        return this.samplers[encode(addressMode, addressMode2, filterMode, filterMode2)];
    }

    public GpuSampler getClampToEdge(FilterMode filterMode) {
        return this.getSampler(AddressMode.CLAMP_TO_EDGE, AddressMode.CLAMP_TO_EDGE, filterMode, filterMode);
    }

    public GpuSampler getRepeat(FilterMode filterMode) {
        return this.getSampler(AddressMode.REPEAT, AddressMode.REPEAT, filterMode, filterMode);
    }

    public void close() {
        for (GpuSampler gpuSampler : this.samplers) {
            gpuSampler.close();
        }
    }

    @VisibleForTesting
    static int encode(AddressMode addressMode, AddressMode addressMode2, FilterMode filterMode, FilterMode filterMode2) {
        int i = 0;
        i |= addressMode.ordinal() & 1;
        i |= (addressMode2.ordinal() & 1) << 1;
        i |= (filterMode.ordinal() & 1) << 2;
        return i | (filterMode2.ordinal() & 1) << 3;
    }
}

