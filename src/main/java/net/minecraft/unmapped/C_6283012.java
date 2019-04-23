package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.blaze3d.font.GlyphProvider;
import com.mojang.blaze3d.font.RawGlyph;
import com.mojang.blaze3d.platform.NativeImage;
import it.unimi.dsi.fastutil.chars.Char2ObjectMap;
import it.unimi.dsi.fastutil.chars.Char2ObjectOpenHashMap;
import java.io.IOException;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.util.JsonUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class C_6283012 implements GlyphProvider {
    private static final Logger f_4376092 = LogManager.getLogger();
    private final NativeImage f_9520011;
    private final Char2ObjectMap<C_6283012.C_1767825> f_9408133;

    public C_6283012(NativeImage nativeImage, Char2ObjectMap<C_6283012.C_1767825> char2ObjectMap) {
        this.f_9520011 = nativeImage;
        this.f_9408133 = char2ObjectMap;
    }

    @Override
    public void close() {
        this.f_9520011.close();
    }

    @Nullable
    @Override
    public RawGlyph getGlyph(char c) {
        return this.f_9408133.get(c);
    }

    @Environment(EnvType.CLIENT)
    static final class C_1767825 implements RawGlyph {
        private final float f_9102427;
        private final NativeImage f_5852276;
        private final int f_6632559;
        private final int f_1363455;
        private final int f_2351374;
        private final int f_2829297;
        private final int f_1851345;
        private final int f_1663103;

        private C_1767825(float f, NativeImage nativeImage, int i, int j, int k, int l, int m, int n) {
            this.f_9102427 = f;
            this.f_5852276 = nativeImage;
            this.f_6632559 = i;
            this.f_1363455 = j;
            this.f_2351374 = k;
            this.f_2829297 = l;
            this.f_1851345 = m;
            this.f_1663103 = n;
        }

        @Override
        public float getOversample() {
            return 1.0F / this.f_9102427;
        }

        @Override
        public int getPixelWidth() {
            return this.f_2351374;
        }

        @Override
        public int getPixelHeight() {
            return this.f_2829297;
        }

        @Override
        public float getAdvance() {
            return this.f_1851345;
        }

        @Override
        public float getBearingY() {
            return RawGlyph.super.getBearingY() + 7.0F - this.f_1663103;
        }

        @Override
        public void upload(int i, int j) {
            this.f_5852276.upload(0, i, j, this.f_6632559, this.f_1363455, this.f_2351374, this.f_2829297, false);
        }

        @Override
        public boolean isColored() {
            return this.f_5852276.getFormat().components() > 1;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_3681099 implements C_5410101 {
        private final Identifier f_2560279;
        private final List<String> f_7894675;
        private final int f_5929187;
        private final int f_3876395;

        public C_3681099(Identifier identifier, int i, int j, List<String> list) {
            this.f_2560279 = new Identifier(identifier.getNamespace(), "textures/" + identifier.getPath());
            this.f_7894675 = list;
            this.f_5929187 = i;
            this.f_3876395 = j;
        }

        public static C_6283012.C_3681099 m_8547453(JsonObject jsonObject) {
            int i = JsonUtils.getIntegerOrDefault(jsonObject, "height", 8);
            int j = JsonUtils.getInteger(jsonObject, "ascent");
            if (j > i) {
                throw new JsonParseException("Ascent " + j + " higher than height " + i);
            }

            List<String> list = Lists.newArrayList();
            JsonArray jsonArray = JsonUtils.getJsonArray(jsonObject, "chars");

            for (int k = 0; k < jsonArray.size(); k++) {
                String string = JsonUtils.asString(jsonArray.get(k), "chars[" + k + "]");
                if (k > 0) {
                    int l = string.length();
                    int m = list.get(0).length();
                    if (l != m) {
                        throw new JsonParseException(
                            "Elements of chars have to be the same length (found: " + l + ", expected: " + m + "), pad with space or \\u0000"
                        );
                    }
                }

                list.add(string);
            }

            if (!list.isEmpty() && !list.get(0).isEmpty()) {
                return new C_6283012.C_3681099(new Identifier(JsonUtils.getString(jsonObject, "file")), i, j, list);
            } else {
                throw new JsonParseException("Expected to find data in chars, found none.");
            }
        }

        @Nullable
        @Override
        public GlyphProvider m_9673130(ResourceManager resourceManager) {
            try (Resource resource = resourceManager.getResource(this.f_2560279)) {
                NativeImage nativeImage = NativeImage.read(NativeImage.Format.RGBA, resource.asStream());
                int i = nativeImage.getWidth();
                int j = nativeImage.getHeight();
                int k = i / this.f_7894675.get(0).length();
                int l = j / this.f_7894675.size();
                float f = (float)this.f_5929187 / l;
                Char2ObjectMap<C_6283012.C_1767825> char2ObjectMap = new Char2ObjectOpenHashMap<>();

                for (int m = 0; m < this.f_7894675.size(); m++) {
                    String string = this.f_7894675.get(m);

                    for (int n = 0; n < string.length(); n++) {
                        char c = string.charAt(n);
                        if (c != 0 && c != ' ') {
                            int o = this.m_4936905(nativeImage, k, l, n, m);
                            C_6283012.C_1767825 c_1767825 = char2ObjectMap.put(
                                c, new C_6283012.C_1767825(f, nativeImage, n * k, m * l, k, l, (int)(0.5 + o * f) + 1, this.f_3876395)
                            );
                            if (c_1767825 != null) {
                                C_6283012.f_4376092.warn("Codepoint '{}' declared multiple times in {}", Integer.toHexString(c), this.f_2560279);
                            }
                        }
                    }
                }

                return new C_6283012(nativeImage, char2ObjectMap);
            } catch (IOException iOException) {
                throw new RuntimeException(iOException.getMessage());
            }
        }

        private int m_4936905(NativeImage nativeImage, int i, int j, int k, int l) {
            int m;
            for (m = i - 1; m >= 0; m--) {
                int n = k * i + m;

                for (int o = 0; o < j; o++) {
                    int p = l * j + o;
                    if (nativeImage.getLuminanceOrAlpha(n, p) != 0) {
                        return m + 1;
                    }
                }
            }

            return m + 1;
        }
    }
}

