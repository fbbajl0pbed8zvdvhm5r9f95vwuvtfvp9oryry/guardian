package net.minecraft.client.resource.skin;

import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public interface SkinManager__SkinTextureCallback {
    void textureAvailable(Type type, Identifier identifier, MinecraftProfileTexture minecraftProfileTexture);
}

