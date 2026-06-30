package com.mojang.blaze3d.pipeline;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface CompiledRenderPipeline extends AutoCloseable {
    RenderPipeline info();

    boolean isClosed();

    @Override
    void close();
}

