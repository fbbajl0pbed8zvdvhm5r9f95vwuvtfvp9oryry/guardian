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
public class C_00334684 implements GlyphProvider {
    private static final Logger f_40138145 = LogManager.getLogger();
    private final NativeImage f_05234342;
    private final Char2ObjectMap<C_00334684.C_10637460> f_52292124;

    public C_00334684(NativeImage nativeImage, Char2ObjectMap<C_00334684.C_10637460> char2ObjectMap) {
        this.f_05234342 = nativeImage;
        this.f_52292124 = char2ObjectMap;
    }

    @Override
    public void close() {
        this.f_05234342.close();
    }

    @Nullable
    @Override
    public RawGlyph getGlyph(char c) {
        return this.f_52292124.get(c);
    }

    @Environment(EnvType.CLIENT)
    public static class C_08493715 implements C_57062284 {
        private final Identifier f_49790993;
        private final List<String> f_27704373;
        private final int f_27920769;
        private final int f_86329040;

        public C_08493715(Identifier identifier, int i, int j, List<String> list) {
            this.f_49790993 = new Identifier(identifier.getNamespace(), "textures/" + identifier.getPath());
            this.f_27704373 = list;
            this.f_27920769 = i;
            this.f_86329040 = j;
        }

        public static C_00334684.C_08493715 m_00934090(JsonObject jsonObject) {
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
                return new C_00334684.C_08493715(new Identifier(JsonUtils.getString(jsonObject, "file")), i, j, list);
            } else {
                throw new JsonParseException("Expected to find data in chars, found none.");
            }
        }

        @Nullable
        @Override
        public GlyphProvider m_11575379(ResourceManager resourceManager) {
            try (Resource resource = resourceManager.getResource(this.f_49790993)) {
                NativeImage nativeImage = NativeImage.read(NativeImage.Format.RGBA, resource.asStream());
                int i = nativeImage.getWidth();
                int j = nativeImage.getHeight();
                int k = i / this.f_27704373.get(0).length();
                int l = j / this.f_27704373.size();
                float f = (float)this.f_27920769 / l;
                Char2ObjectMap<C_00334684.C_10637460> char2ObjectMap = new Char2ObjectOpenHashMap<>();

                for (int m = 0; m < this.f_27704373.size(); m++) {
                    String string = this.f_27704373.get(m);

                    for (int n = 0; n < string.length(); n++) {
                        char c = string.charAt(n);
                        if (c != 0 && c != ' ') {
                            int o = this.m_03383341(nativeImage, k, l, n, m);
                            C_00334684.C_10637460 c_10637460 = char2ObjectMap.put(
                                c, new C_00334684.C_10637460(f, nativeImage, n * k, m * l, k, l, (int)(0.5 + o * f) + 1, this.f_86329040)
                            );
                            if (c_10637460 != null) {
                                C_00334684.f_40138145.warn("Codepoint '{}' declared multiple times in {}", Integer.toHexString(c), this.f_49790993);
                            }
                        }
                    }
                }

                return new C_00334684(nativeImage, char2ObjectMap);
            } catch (IOException iOException) {
                throw new RuntimeException(iOException.getMessage());
            }
        }

        private int m_03383341(NativeImage nativeImage, int i, int j, int k, int l) {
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

    @Environment(EnvType.CLIENT)
    static final class C_10637460 implements RawGlyph {
        private final float f_80066110;
        private final NativeImage f_73351575;
        private final int f_62771387;
        private final int f_29912943;
        private final int f_18309348;
        private final int f_75288014;
        private final int f_01218526;
        private final int f_60323770;

        private C_10637460(float f, NativeImage nativeImage, int i, int j, int k, int l, int m, int n) {
            this.f_80066110 = f;
            this.f_73351575 = nativeImage;
            this.f_62771387 = i;
            this.f_29912943 = j;
            this.f_18309348 = k;
            this.f_75288014 = l;
            this.f_01218526 = m;
            this.f_60323770 = n;
        }

        @Override
        public float getOversample() {
            return 1.0F / this.f_80066110;
        }

        @Override
        public int getPixelWidth() {
            return this.f_18309348;
        }

        @Override
        public int getPixelHeight() {
            return this.f_75288014;
        }

        @Override
        public float getWidth() {
            return this.f_01218526;
        }

        @Override
        public float getBearingY() {
            return RawGlyph.super.getBearingY() + 7.0F - this.f_60323770;
        }

        @Override
        public void upload(int i, int j) {
            this.f_73351575.upload(0, i, j, this.f_62771387, this.f_29912943, this.f_18309348, this.f_75288014, false);
        }

        @Override
        public boolean isColored() {
            return this.f_73351575.getFormat().components() > 1;
        }
    }
}

