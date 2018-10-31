package net.minecraft.unmapped;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.blaze3d.font.GlyphProvider;
import com.mojang.blaze3d.platform.TextureUtil;
import java.io.IOException;
import java.nio.Buffer;
import java.nio.ByteBuffer;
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
public class C_6542265 implements C_5410101 {
    private static final Logger f_0120427 = LogManager.getLogger();
    private final Identifier f_5921096;
    private final float f_0775465;
    private final float f_7437892;
    private final float f_2326864;
    private final float f_3247897;
    private final String f_2927990;

    public C_6542265(Identifier identifier, float f, float g, float h, float i, String string) {
        this.f_5921096 = identifier;
        this.f_0775465 = f;
        this.f_7437892 = g;
        this.f_2326864 = h;
        this.f_3247897 = i;
        this.f_2927990 = string;
    }

    public static C_5410101 m_7869889(JsonObject jsonObject) {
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

        return new C_6542265(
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
    public GlyphProvider m_9673130(ResourceManager resourceManager) {
        try (Resource resource = resourceManager.getResource(new Identifier(this.f_5921096.getNamespace(), "font/" + this.f_5921096.getPath()))) {
            f_0120427.info("Loading font");
            ByteBuffer byteBuffer = TextureUtil.readResource(resource.asStream());
            ((Buffer)byteBuffer).flip();
            f_0120427.info("Reading font");
            return new C_3133390(C_3133390.m_3879790(byteBuffer), this.f_0775465, this.f_7437892, this.f_2326864, this.f_3247897, this.f_2927990);
        } catch (IOException iOException) {
            f_0120427.error("Couldn't load truetype font {}", this.f_5921096, iOException);
            return null;
        }
    }
}

