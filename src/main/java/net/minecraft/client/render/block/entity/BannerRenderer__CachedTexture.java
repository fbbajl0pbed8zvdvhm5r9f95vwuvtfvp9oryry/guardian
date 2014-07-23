package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
class BannerRenderer__CachedTexture {
    public long cachedTime;
    public Identifier texture;

    private BannerRenderer__CachedTexture() {
    }
}

