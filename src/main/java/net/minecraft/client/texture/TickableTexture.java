package net.minecraft.client.texture;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.ClientTickable;

@Environment(EnvType.CLIENT)
public interface TickableTexture extends Texture, ClientTickable {
}

