package com.mojang.realmsclient.util;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.util.Base64;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class RealmsTextureManager {
    private static final Map<String, RealmsTexture> TEXTURES = Maps.newHashMap();
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ResourceLocation TEMPLATE_ICON_LOCATION = new ResourceLocation("textures/gui/presets/isles.png");

    public static ResourceLocation worldTemplate(String string, @Nullable String string2) {
        return string2 == null ? TEMPLATE_ICON_LOCATION : getTexture(string, string2);
    }

    private static ResourceLocation getTexture(String string, String string2) {
        RealmsTexture realmsTexture = (RealmsTexture)TEXTURES.get(string);
        if (realmsTexture != null && realmsTexture.image().equals(string2)) {
            return realmsTexture.textureId;
        } else {
            NativeImage nativeImage = loadImage(string2);
            ResourceLocation resourceLocation2;
            if (nativeImage == null) {
                resourceLocation2 = MissingTextureAtlasSprite.getLocation();
                TEXTURES.put(string, new RealmsTexture(string2, resourceLocation2));
                return resourceLocation2;
            } else {
                resourceLocation2 = new ResourceLocation("realms", "dynamic/" + string);
                Minecraft.getInstance().getTextureManager().register((ResourceLocation)resourceLocation2, (AbstractTexture)(new DynamicTexture(nativeImage)));
                TEXTURES.put(string, new RealmsTexture(string2, resourceLocation2));
                return resourceLocation2;
            }
        }
    }

    @Nullable
    private static NativeImage loadImage(String string) {
        byte[] bs = Base64.getDecoder().decode(string);
        ByteBuffer byteBuffer = MemoryUtil.memAlloc(bs.length);

        try {
            NativeImage var3 = NativeImage.read(byteBuffer.put(bs).flip());
            return var3;
        } catch (IOException var7) {
            LOGGER.warn((String)"Failed to load world image: {}", (Object)string, (Object)var7);
        } finally {
            MemoryUtil.memFree((Buffer)byteBuffer);
        }

        return null;
    }

    @Environment(EnvType.CLIENT)
    public static record RealmsTexture(String image, ResourceLocation textureId) {
        public RealmsTexture(String string, ResourceLocation resourceLocation) {
            this.image = string;
            this.textureId = resourceLocation;
        }

        public String image() {
            return this.image;
        }

        public ResourceLocation textureId() {
            return this.textureId;
        }
    }
}

