package net.minecraft.client.render.font;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.unmapped.C_5410101;
import net.minecraft.util.Utils;
import net.minecraft.util.math.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class FontSet {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final EmptyGlyph f_7214706 = new EmptyGlyph(0);
    private final TextureManager textureManager;
    private final Identifier key;
    private final List<C_5410101> glyphInfos = Lists.newArrayList();
    private final List<GlyphProvider> providers = Lists.newArrayList();
    private final GlyphInfo[] f_6223798 = new GlyphInfo[65535];
    private final Int2ObjectMap<List<GlyphInfo>> glyphsByWidth = new Int2ObjectArrayMap<>();
    private final List<FontTexture> textures = Lists.newArrayList();

    public FontSet(TextureManager textureManager, Identifier identifier, Collection<C_5410101> collection) {
        this.textureManager = textureManager;
        this.key = identifier;
        this.glyphInfos.addAll(collection);
    }

    public void closeTextures(ResourceManager resourceManager) {
        for (GlyphProvider glyphProvider : this.providers) {
            glyphProvider.close();
        }

        this.providers.clear();

        for (FontTexture fontTexture : this.textures) {
            fontTexture.close();
        }

        this.textures.clear();

        for (int i = 0; i < this.f_6223798.length; i++) {
            this.f_6223798[i] = null;
        }

        this.glyphsByWidth.clear();

        for (C_5410101 c_5410101 : this.glyphInfos) {
            GlyphProvider glyphProvider2 = c_5410101.m_9673130(resourceManager);
            if (glyphProvider2 != null) {
                this.providers.add(glyphProvider2);
            }
        }
    }

    public GlyphInfo getGlyphInfo(char c) {
        GlyphInfo glyphInfo = this.f_6223798[c];
        if (glyphInfo == null) {
            glyphInfo = this.getRawGlyph(c);
            this.f_6223798[c] = glyphInfo;
            List<GlyphInfo> list = this.glyphsByWidth.computeIfAbsent(MathHelper.floor(glyphInfo.m_8530833()), integer -> new ArrayList<>());
            list.add(glyphInfo);
        }

        return glyphInfo;
    }

    private GlyphInfo getRawGlyph(char c) {
        if (c == ' ') {
            return new EmptyGlyph(4);
        }

        for (GlyphProvider glyphProvider : this.providers) {
            RawGlyph rawGlyph = glyphProvider.getGlyph(c);
            if (rawGlyph != null) {
                GlyphInfo glyphInfo = this.stitch(rawGlyph);
                if (glyphInfo != null) {
                    return glyphInfo;
                }
            }
        }

        LOGGER.warn("Couldn't find glyph for character {}", c);
        return f_7214706;
    }

    @Nullable
    private BakedGlyph stitch(RawGlyph rawGlyph) {
        for (FontTexture fontTexture : this.textures) {
            BakedGlyph bakedGlyph = fontTexture.add(rawGlyph);
            if (bakedGlyph != null) {
                return bakedGlyph;
            }
        }

        FontTexture fontTexture2 = new FontTexture(new Identifier(this.key.getNamespace(), this.key.getPath() + "/" + this.textures.size()));
        this.textures.add(fontTexture2);
        this.textureManager.register(fontTexture2.getKey(), fontTexture2);
        return fontTexture2.add(rawGlyph);
    }

    public GlyphInfo getRandomGlyph(GlyphInfo glyphInfo) {
        List<GlyphInfo> list = this.glyphsByWidth.get(MathHelper.floor(glyphInfo.m_8530833()));
        if (list != null && !list.isEmpty()) {
            int i = (int)(Utils.getTimeMillis() % 100L) + glyphInfo.hashCode();
            return list.get(i % list.size());
        } else {
            return f_7214706;
        }
    }
}

