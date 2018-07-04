package net.minecraft.advancement.criterion;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import javax.annotation.Nullable;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.math.MathHelper;

public class DistancePredicate {
    public static final DistancePredicate ANY = new DistancePredicate(
        NumberPredicate.Floats.ANY, NumberPredicate.Floats.ANY, NumberPredicate.Floats.ANY, NumberPredicate.Floats.ANY, NumberPredicate.Floats.ANY
    );
    private final NumberPredicate.Floats x;
    private final NumberPredicate.Floats y;
    private final NumberPredicate.Floats z;
    private final NumberPredicate.Floats horizontal;
    private final NumberPredicate.Floats absolute;

    public DistancePredicate(
        NumberPredicate.Floats floats,
        NumberPredicate.Floats floats2,
        NumberPredicate.Floats floats3,
        NumberPredicate.Floats floats4,
        NumberPredicate.Floats floats5
    ) {
        this.x = floats;
        this.y = floats2;
        this.z = floats3;
        this.horizontal = floats4;
        this.absolute = floats5;
    }

    public static DistancePredicate horizontal(NumberPredicate.Floats floats) {
        return new DistancePredicate(NumberPredicate.Floats.ANY, NumberPredicate.Floats.ANY, NumberPredicate.Floats.ANY, floats, NumberPredicate.Floats.ANY);
    }

    public static DistancePredicate vertical(NumberPredicate.Floats floats) {
        return new DistancePredicate(NumberPredicate.Floats.ANY, floats, NumberPredicate.Floats.ANY, NumberPredicate.Floats.ANY, NumberPredicate.Floats.ANY);
    }

    public boolean matches(double d, double e, double f, double g, double h, double i) {
        float j = (float)(d - g);
        float k = (float)(e - h);
        float l = (float)(f - i);
        if (!this.x.test(MathHelper.abs(j)) || !this.y.test(MathHelper.abs(k)) || !this.z.test(MathHelper.abs(l))) {
            return false;
        } else {
            return !this.horizontal.test((double)(j * j + l * l)) ? false : this.absolute.test((double)(j * j + k * k + l * l));
        }
    }

    public static DistancePredicate fromJson(@Nullable JsonElement jsonElement) {
        if (jsonElement != null && !jsonElement.isJsonNull()) {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "distance");
            NumberPredicate.Floats floats = NumberPredicate.Floats.fromJson(jsonObject.get("x"));
            NumberPredicate.Floats floats2 = NumberPredicate.Floats.fromJson(jsonObject.get("y"));
            NumberPredicate.Floats floats3 = NumberPredicate.Floats.fromJson(jsonObject.get("z"));
            NumberPredicate.Floats floats4 = NumberPredicate.Floats.fromJson(jsonObject.get("horizontal"));
            NumberPredicate.Floats floats5 = NumberPredicate.Floats.fromJson(jsonObject.get("absolute"));
            return new DistancePredicate(floats, floats2, floats3, floats4, floats5);
        } else {
            return ANY;
        }
    }

    public JsonElement toJson() {
        if (this == ANY) {
            return JsonNull.INSTANCE;
        }

        JsonObject jsonObject = new JsonObject();
        jsonObject.add("x", this.x.toJson());
        jsonObject.add("y", this.y.toJson());
        jsonObject.add("z", this.z.toJson());
        jsonObject.add("horizontal", this.horizontal.toJson());
        jsonObject.add("absolute", this.absolute.toJson());
        return jsonObject;
    }
}

