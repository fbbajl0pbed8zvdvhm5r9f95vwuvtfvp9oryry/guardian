package net.minecraft.client.resource.skin;

import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Identifier;

@Environment(EnvType.CLIENT)
public interface SkinManager__SkinTextureCallback {
    void textureAvailable(Type type, Identifier identifier);
}

