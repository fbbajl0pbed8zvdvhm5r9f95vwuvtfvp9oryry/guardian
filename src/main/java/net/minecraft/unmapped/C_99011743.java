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
public class C_99011743 {
    @Nullable
    private final List<Identifier> f_42027455;

    private C_99011743(@Nullable List<Identifier> list) {
        this.f_42027455 = list;
    }

    @Nullable
    public List<Identifier> m_22334483() {
        return this.f_42027455;
    }

    public static C_99011743 m_55645686(JsonObject jsonObject) {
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

        return new C_99011743(list);
    }
}

