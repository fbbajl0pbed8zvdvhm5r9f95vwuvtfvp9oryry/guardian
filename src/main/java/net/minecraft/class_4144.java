package net.minecraft;

import com.google.common.collect.Maps;
import com.google.gson.JsonObject;
import java.util.Map;
import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Util;

@Environment(EnvType.CLIENT)
public enum class_4144 {
    BITMAP("bitmap", class_4139.class_4140::method_18484),
    TTF("ttf", class_4148.class_4149::method_18506),
    LEGACY_UNICODE("legacy_unicode", class_4145.class_4146::method_18496);

    private static final Map<String, class_4144> field_20154 = Util.make(Maps.newHashMap(), hashMap -> {
        for (class_4144 enum_ : values()) {
            hashMap.put(enum_.field_20155, enum_);
        }
    });
    private final String field_20155;
    private final Function<JsonObject, class_4143> field_20156;

    class_4144(String string, Function<JsonObject, class_4143> function) {
        this.field_20155 = string;
        this.field_20156 = function;
    }

    public static class_4144 method_18489(String string) {
        class_4144 enum_ = field_20154.get(string);
        if (enum_ == null) {
            throw new IllegalArgumentException("Invalid type: " + string);
        } else {
            return enum_;
        }
    }

    public class_4143 method_18488(JsonObject jsonObject) {
        return this.field_20156.apply(jsonObject);
    }
}

