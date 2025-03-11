package net.minecraft.client.texture;

import com.mojang.blaze3d.textures.GpuTexture;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface Animator extends AutoCloseable {
    void method_45824(int i, int j, GpuTexture gpuTexture);

    @Override
    void close();
}

