package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Streams;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;

@Environment(EnvType.CLIENT)
public class C_6493950 {
    @Nullable
    private final List<Identifier> f_5959216;

    private C_6493950(@Nullable List<Identifier> list) {
        this.f_5959216 = list;
    }

    @Nullable
    public List<Identifier> m_0431285() {
        return this.f_5959216;
    }

    public static C_6493950 m_9558484(JsonObject jsonObject) {
        JsonArray jsonArray = JsonUtils.getJsonArrayOrDefault(jsonObject, "textures", null);
        List<Identifier> list;
        if (jsonArray != null) {
            list = Streams.stream(jsonArray)
                .map(jsonElement -> JsonUtils.asString(jsonElement, "texture"))
                .map(Identifier::new)
                .collect(ImmutableList.toImmutableList());
        } else {
            list = null;
        }

        return new C_6493950(list);
    }
}

