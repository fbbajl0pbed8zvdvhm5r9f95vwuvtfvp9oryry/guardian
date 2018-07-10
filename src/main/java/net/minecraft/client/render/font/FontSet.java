package net.minecraft.client.render.font;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.chars.Char2ObjectMap;
import it.unimi.dsi.fastutil.chars.Char2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.resource.Identifier;
import net.minecraft.util.Utils;
import net.minecraft.util.math.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class FontSet implements AutoCloseable {
    private static final Logger LOGGER = LogManager.getLogger();
    private final TextureManager textureManager;
    private final Identifier key;
    private BakedGlyph missingGlyph;
    private final List<GlyphProvider> providers = Lists.newArrayList();
    private final Char2ObjectMap<GlyphInfo> glyphInfos = new Char2ObjectOpenHashMap<>();
    private final Int2ObjectMap<List<GlyphInfo>> glyphsByWidth = new Int2ObjectArrayMap<>();
    private final List<FontTexture> textures = Lists.newArrayList();

    public FontSet(TextureManager textureManager, Identifier identifier) {
        this.textureManager = textureManager;
        this.key = identifier;
    }

    public void reload(List<GlyphProvider> list) {
        for (GlyphProvider glyphProvider : this.providers) {
            glyphProvider.close();
        }

        this.providers.clear();
        this.closeTextures();
        this.textures.clear();
        this.glyphInfos.clear();
        this.glyphsByWidth.clear();
        this.missingGlyph = this.stitch(MissingGlyph.INSTANCE);
        this.providers.addAll(list);
    }

    @Override
    public void close() {
        this.closeTextures();
    }

    public void closeTextures() {
        for (FontTexture fontTexture : this.textures) {
            fontTexture.close();
        }
    }

    public GlyphInfo getGlyphInfo(char c) {
        GlyphInfo glyphInfo = this.glyphInfos.get(c);
        if (glyphInfo == null) {
            glyphInfo = this.getRawGlyph(c);
            this.glyphInfos.put(c, glyphInfo);
            List<GlyphInfo> list = this.glyphsByWidth.computeIfAbsent(MathHelper.floor(glyphInfo.m_21097816()), integer -> Lists.newArrayList());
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

        LOGGER.warn("Couldn't find glyph for character {} (\\u{})", c, String.format("%04x", Integer.valueOf(c)));
        return this.missingGlyph;
    }

    @Nullable
    private BakedGlyph stitch(RawGlyph rawGlyph) {
        for (FontTexture fontTexture : this.textures) {
            BakedGlyph bakedGlyph = fontTexture.add(rawGlyph);
            if (bakedGlyph != null) {
                return bakedGlyph;
            }
        }

        FontTexture fontTexture2 = new FontTexture(
            new Identifier(this.key.getNamespace(), this.key.getPath() + "/" + this.textures.size()), rawGlyph.isColored()
        );
        this.textures.add(fontTexture2);
        this.textureManager.register(fontTexture2.getKey(), fontTexture2);
        return fontTexture2.add(rawGlyph);
    }

    public GlyphInfo getRandomGlyph(GlyphInfo glyphInfo) {
        List<GlyphInfo> list = this.glyphsByWidth.get(MathHelper.floor(glyphInfo.m_21097816()));
        if (list != null && !list.isEmpty()) {
            int i = (int)(Utils.getTimeMillis() % 100L) + glyphInfo.hashCode();
            return list.get(i % list.size());
        } else {
            return this.missingGlyph;
        }
    }
}

