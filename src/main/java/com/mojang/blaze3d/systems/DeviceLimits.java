package com.mojang.blaze3d.systems;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public record DeviceLimits(int maxAnisotropy, int minUniformOffsetAlignment, int maxTextureSize, int maxColorAttachments) {
}

