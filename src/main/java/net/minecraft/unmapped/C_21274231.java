package net.minecraft.unmapped;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import it.unimi.dsi.fastutil.chars.CharArraySet;
import it.unimi.dsi.fastutil.chars.CharSet;
import java.io.IOException;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.font.GlyphProvider;
import net.minecraft.client.render.font.RawGlyph;
import net.minecraft.client.render.platform.NativeImage;
import net.minecraft.client.render.texture.TextureUtil;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.util.JsonUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.stb.STBTTFontinfo;
import org.lwjgl.stb.STBTruetype;
import org.lwjgl.system.MemoryStack;

@Environment(EnvType.CLIENT)
public class C_21274231 implements GlyphProvider {
    private static final Logger f_41232190 = LogManager.getLogger();
    private final STBTTFontinfo f_74451304;
    private final float f_55580760;
    private final CharSet f_30884689 = new CharArraySet();
    private final float f_79538923;
    private final float f_67253673;
    private final float f_63288419;
    private final float f_50162620;

    protected C_21274231(STBTTFontinfo sTBTTFontinfo, float f, float g, float h, float i, String string) {
        this.f_74451304 = sTBTTFontinfo;
        this.f_55580760 = g;
        string.chars().forEach(ix -> this.f_30884689.add((char)(ix & 65535)));
        this.f_79538923 = h * g;
        this.f_67253673 = i * g;
        this.f_63288419 = STBTruetype.stbtt_ScaleForPixelHeight(sTBTTFontinfo, f * g);

        try (MemoryStack memoryStack = MemoryStack.stackPush()) {
            IntBuffer intBuffer = memoryStack.mallocInt(1);
            IntBuffer intBuffer2 = memoryStack.mallocInt(1);
            IntBuffer intBuffer3 = memoryStack.mallocInt(1);
            STBTruetype.stbtt_GetFontVMetrics(sTBTTFontinfo, intBuffer, intBuffer2, intBuffer3);
            this.f_50162620 = intBuffer.get(0) * this.f_63288419;
        }
    }

    @Nullable
    public C_21274231.C_94501902 getGlyph(char c) {
        if (this.f_30884689.contains(c)) {
            return null;
        }

        try (MemoryStack memoryStack = MemoryStack.stackPush()) {
            IntBuffer intBuffer = memoryStack.mallocInt(1);
            IntBuffer intBuffer2 = memoryStack.mallocInt(1);
            IntBuffer intBuffer3 = memoryStack.mallocInt(1);
            IntBuffer intBuffer4 = memoryStack.mallocInt(1);
            int i = STBTruetype.stbtt_FindGlyphIndex(this.f_74451304, c);
            if (i == 0) {
                return null;
            } else {
                STBTruetype.stbtt_GetGlyphBitmapBoxSubpixel(
                    this.f_74451304, i, this.f_63288419, this.f_63288419, this.f_79538923, this.f_67253673, intBuffer, intBuffer2, intBuffer3, intBuffer4
                );
                int j = intBuffer3.get(0) - intBuffer.get(0);
                int k = intBuffer4.get(0) - intBuffer2.get(0);
                if (j != 0 && k != 0) {
                    IntBuffer intBuffer5 = memoryStack.mallocInt(1);
                    IntBuffer intBuffer6 = memoryStack.mallocInt(1);
                    STBTruetype.stbtt_GetGlyphHMetrics(this.f_74451304, i, intBuffer5, intBuffer6);
                    return new C_21274231.C_94501902(
                        intBuffer.get(0),
                        intBuffer3.get(0),
                        -intBuffer2.get(0),
                        -intBuffer4.get(0),
                        intBuffer5.get(0) * this.f_63288419,
                        intBuffer6.get(0) * this.f_63288419,
                        i
                    );
                } else {
                    return null;
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_88146380 implements C_57062284 {
        private final Identifier f_87815917;
        private final float f_72514743;
        private final float f_24348645;
        private final float f_49837688;
        private final float f_90001923;
        private final String f_36079181;

        public C_88146380(Identifier identifier, float f, float g, float h, float i, String string) {
            this.f_87815917 = identifier;
            this.f_72514743 = f;
            this.f_24348645 = g;
            this.f_49837688 = h;
            this.f_90001923 = i;
            this.f_36079181 = string;
        }

        public static C_57062284 m_14352117(JsonObject jsonObject) {
            float f = 0.0F;
            float g = 0.0F;
            if (jsonObject.has("shift")) {
                JsonArray jsonArray = jsonObject.getAsJsonArray("shift");
                if (jsonArray.size() != 2) {
                    throw new JsonParseException("Expected 2 elements in 'shift', found " + jsonArray.size());
                }

                f = JsonUtils.asFloat(jsonArray.get(0), "shift[0]");
                g = JsonUtils.asFloat(jsonArray.get(1), "shift[1]");
            }

            StringBuilder stringBuilder = new StringBuilder();
            if (jsonObject.has("skip")) {
                JsonElement jsonElement = jsonObject.get("skip");
                if (jsonElement.isJsonArray()) {
                    JsonArray jsonArray2 = JsonUtils.asJsonArray(jsonElement, "skip");

                    for (int i = 0; i < jsonArray2.size(); i++) {
                        stringBuilder.append(JsonUtils.asString(jsonArray2.get(i), "skip[" + i + "]"));
                    }
                } else {
                    stringBuilder.append(JsonUtils.asString(jsonElement, "skip"));
                }
            }

            return new C_21274231.C_88146380(
                new Identifier(JsonUtils.getString(jsonObject, "file")),
                JsonUtils.getFloatOrDefault(jsonObject, "size", 11.0F),
                JsonUtils.getFloatOrDefault(jsonObject, "oversample", 1.0F),
                f,
                g,
                stringBuilder.toString()
            );
        }

        @Nullable
        @Override
        public GlyphProvider m_11575379(ResourceManager resourceManager) {
            try (Resource resource = resourceManager.getResource(new Identifier(this.f_87815917.getNamespace(), "font/" + this.f_87815917.getPath()))) {
                C_21274231.f_41232190.info("Loading font");
                ByteBuffer byteBuffer = TextureUtil.readResource(resource.asStream());
                ((Buffer)byteBuffer).flip();
                STBTTFontinfo sTBTTFontinfo = STBTTFontinfo.create();
                C_21274231.f_41232190.info("Reading font");
                if (!STBTruetype.stbtt_InitFont(sTBTTFontinfo, byteBuffer)) {
                    throw new IOException("Invalid ttf");
                } else {
                    return new C_21274231(sTBTTFontinfo, this.f_72514743, this.f_24348645, this.f_49837688, this.f_90001923, this.f_36079181);
                }
            } catch (IOException iOException) {
                C_21274231.f_41232190.error("Couldn't load truetype font {}", this.f_87815917, iOException);
                return null;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class C_94501902 implements RawGlyph {
        private final int f_60390082;
        private final int f_46280197;
        private final float f_77104936;
        private final float f_75664621;
        private final float f_11169781;
        private final float f_29247190;
        private final float f_01539608;
        private final float f_44079827;
        private final int f_31514489;

        private C_94501902(int i, int j, int k, int l, float f, float g, int m) {
            this.f_60390082 = j - i;
            this.f_46280197 = k - l;
            this.f_44079827 = f;
            this.f_77104936 = g;
            this.f_75664621 = i;
            this.f_11169781 = j;
            this.f_29247190 = k;
            this.f_01539608 = l;
            this.f_31514489 = m;
        }

        @Override
        public int getPixelWidth() {
            return this.f_60390082;
        }

        @Override
        public int getPixelHeight() {
            return this.f_46280197;
        }

        @Override
        public float getOversample() {
            return C_21274231.this.f_55580760;
        }

        @Override
        public float m_92263145() {
            return this.f_44079827 / C_21274231.this.f_55580760;
        }

        @Override
        public float m_60181920() {
            return (this.f_77104936 + this.f_75664621 + C_21274231.this.f_79538923) / C_21274231.this.f_55580760;
        }

        @Override
        public float getBearingY() {
            return (C_21274231.this.f_50162620 - this.f_29247190 + C_21274231.this.f_67253673) / C_21274231.this.f_55580760;
        }

        @Override
        public void upload(int i, int j) {
            try (NativeImage nativeImage = new NativeImage(NativeImage.Format.LUMINANCE, this.f_60390082, this.f_46280197, false)) {
                nativeImage.copyFromFont(
                    C_21274231.this.f_74451304,
                    this.f_31514489,
                    this.f_60390082,
                    this.f_46280197,
                    C_21274231.this.f_63288419,
                    C_21274231.this.f_63288419,
                    C_21274231.this.f_79538923,
                    C_21274231.this.f_67253673,
                    0,
                    0
                );
                nativeImage.upload(0, i, j, 0, 0, this.f_60390082, this.f_46280197, false);
            }
        }

        @Override
        public boolean isColored() {
            return false;
        }
    }
}

