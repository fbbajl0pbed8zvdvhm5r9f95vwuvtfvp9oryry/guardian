package net.minecraft;

import java.io.IOException;
import java.io.InputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.SplashScreen;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.ResourceTexture;
import net.minecraft.resource.DefaultResourcePack;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;

@Environment(EnvType.CLIENT)
class class_425$class_4070 extends ResourceTexture {
    public class_425$class_4070() {
        super(SplashScreen.method_18639());
    }

    @Override
    protected ResourceTexture.TextureData loadTextureData(ResourceManager resourceManager) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        DefaultResourcePack defaultResourcePack = minecraftClient.getResourcePackDownloader().getPack();

        try (InputStream inputStream = defaultResourcePack.open(ResourceType.CLIENT_RESOURCES, SplashScreen.method_18639())) {
            return new ResourceTexture.TextureData(null, NativeImage.read(inputStream));
        } catch (IOException iOException) {
            return new ResourceTexture.TextureData(iOException);
        }
    }
}

