package net.minecraft.advancement.criterion;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import javax.annotation.Nullable;
import net.minecraft.util.JsonUtils;

public class NumberPredicate {
    public static final NumberPredicate ANY = new NumberPredicate(null, null);
    private final Float min;
    private final Float max;

    public NumberPredicate(@Nullable Float float_, @Nullable Float float_2) {
        this.min = float_;
        this.max = float_2;
    }

    public boolean matches(float f) {
        return this.min != null && this.min > f ? false : this.max == null || !(this.max < f);
    }

    public boolean matches(double d) {
        return this.min != null && this.min * this.min > d ? false : this.max == null || !(this.max * this.max < d);
    }

    public static NumberPredicate fromJson(@Nullable JsonElement jsonElement) {
        if (jsonElement == null || jsonElement.isJsonNull()) {
            return ANY;
        } else if (JsonUtils.isNumber(jsonElement)) {
            float f = JsonUtils.asFloat(jsonElement, "value");
            return new NumberPredicate(f, f);
        } else {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "value");
            Float float_ = jsonObject.has("min") ? JsonUtils.getFloat(jsonObject, "min") : null;
            Float float_2 = jsonObject.has("max") ? JsonUtils.getFloat(jsonObject, "max") : null;
            return new NumberPredicate(float_, float_2);
        }
    }
}

