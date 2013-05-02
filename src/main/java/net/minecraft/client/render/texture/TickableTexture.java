package net.minecraft.client.render.texture;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Tickable;

@Environment(EnvType.CLIENT)
public interface TickableTexture extends Texture, Tickable {
}

