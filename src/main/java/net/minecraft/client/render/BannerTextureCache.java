package net.minecraft.client.render;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.texture.LayeredColorMaskTexture;
import net.minecraft.item.DyeColor;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class BannerTextureCache {
    private static final Map<String, BannerTextureCache.CachedTexture> TEXTURES = Maps.newHashMap();
    private static final Identifier BASE_LOCATION = new Identifier("textures/entity/banner_base.png");

    public static Identifier get(String string, List<BannerBlockEntity.Pattern> list, List<DyeColor> list2) {
        if (string.isEmpty()) {
            return null;
        }

        BannerTextureCache.CachedTexture cachedTexture = TEXTURES.get(string);
        if (cachedTexture == null) {
            if (TEXTURES.size() >= 256) {
                long l = System.currentTimeMillis();
                Iterator<String> iterator = TEXTURES.keySet().iterator();

                while (iterator.hasNext()) {
                    String string2 = iterator.next();
                    BannerTextureCache.CachedTexture cachedTexture2 = TEXTURES.get(string2);
                    if (l - cachedTexture2.timestamp > 60000L) {
                        Minecraft.getInstance().getTextureManager().close(cachedTexture2.location);
                        iterator.remove();
                    }
                }

                if (TEXTURES.size() >= 256) {
                    return null;
                }
            }

            List<String> list3 = Lists.newArrayList();

            for (BannerBlockEntity.Pattern pattern : list) {
                list3.add("textures/entity/banner/" + pattern.getKey() + ".png");
            }

            cachedTexture = new BannerTextureCache.CachedTexture();
            cachedTexture.location = new Identifier(string);
            Minecraft.getInstance().getTextureManager().register(cachedTexture.location, new LayeredColorMaskTexture(BASE_LOCATION, list3, list2));
            TEXTURES.put(string, cachedTexture);
        }

        cachedTexture.timestamp = System.currentTimeMillis();
        return cachedTexture.location;
    }

    @Environment(EnvType.CLIENT)
    static class CachedTexture {
        public long timestamp;
        public Identifier location;

        private CachedTexture() {
        }
    }
}

