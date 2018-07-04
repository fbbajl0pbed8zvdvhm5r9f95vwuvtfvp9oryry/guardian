package net.minecraft.client.render;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.banner.BannerPattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.texture.LayeredColorMaskTexture;
import net.minecraft.client.render.texture.MissingTextureAtlasSprite;
import net.minecraft.item.DyeColor;
import net.minecraft.resource.Identifier;
import net.minecraft.util.Utils;

@Environment(EnvType.CLIENT)
public class BannerTextures {
    public static final BannerTextures.Cache BANNER_CACHE = new BannerTextures.Cache(
        "banner_", new Identifier("textures/entity/banner_base.png"), "textures/entity/banner/"
    );
    public static final BannerTextures.Cache SHIELD_CACHE = new BannerTextures.Cache(
        "shield_", new Identifier("textures/entity/shield_base.png"), "textures/entity/shield/"
    );
    public static final Identifier NO_PATTERN_SHIELD = new Identifier("textures/entity/shield_base_nopattern.png");
    public static final Identifier DEFAULT_PATTERN_BANNER = new Identifier("textures/entity/banner/base.png");

    @Environment(EnvType.CLIENT)
    public static class Cache {
        private final Map<String, BannerTextures.CachedTexture> textures = Maps.newLinkedHashMap();
        private final Identifier baseLocation;
        private final String basePatternName;
        private final String prefix;

        public Cache(String string, Identifier identifier, String string2) {
            this.prefix = string;
            this.baseLocation = identifier;
            this.basePatternName = string2;
        }

        @Nullable
        public Identifier get(String string, List<BannerPattern> list, List<DyeColor> list2) {
            if (string.isEmpty()) {
                return null;
            }

            if (!list.isEmpty() && !list2.isEmpty()) {
                string = this.prefix + string;
                BannerTextures.CachedTexture cachedTexture = this.textures.get(string);
                if (cachedTexture == null) {
                    if (this.textures.size() >= 256 && !this.freeCacheSlot()) {
                        return BannerTextures.DEFAULT_PATTERN_BANNER;
                    }

                    List<String> list3 = Lists.newArrayList();

                    for (BannerPattern bannerPattern : list) {
                        list3.add(this.basePatternName + bannerPattern.getName() + ".png");
                    }

                    cachedTexture = new BannerTextures.CachedTexture();
                    cachedTexture.location = new Identifier(string);
                    Minecraft.getInstance().getTextureManager().register(cachedTexture.location, new LayeredColorMaskTexture(this.baseLocation, list3, list2));
                    this.textures.put(string, cachedTexture);
                }

                cachedTexture.timestamp = Utils.getTimeMillis();
                return cachedTexture.location;
            } else {
                return MissingTextureAtlasSprite.getLocation();
            }
        }

        private boolean freeCacheSlot() {
            long l = Utils.getTimeMillis();
            Iterator<String> iterator = this.textures.keySet().iterator();

            while (iterator.hasNext()) {
                String string = iterator.next();
                BannerTextures.CachedTexture cachedTexture = this.textures.get(string);
                if (l - cachedTexture.timestamp > 5000L) {
                    Minecraft.getInstance().getTextureManager().close(cachedTexture.location);
                    iterator.remove();
                    return true;
                }
            }

            return this.textures.size() < 256;
        }
    }

    @Environment(EnvType.CLIENT)
    static class CachedTexture {
        public long timestamp;
        public Identifier location;

        private CachedTexture() {
        }
    }
}

