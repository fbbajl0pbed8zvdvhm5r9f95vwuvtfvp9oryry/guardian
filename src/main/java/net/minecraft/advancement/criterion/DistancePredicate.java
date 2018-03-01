package net.minecraft.advancement.criterion;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import javax.annotation.Nullable;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.math.MathHelper;

public class DistancePredicate {
    public static final DistancePredicate ANY = new DistancePredicate(
        NumberPredicate.ANY, NumberPredicate.ANY, NumberPredicate.ANY, NumberPredicate.ANY, NumberPredicate.ANY
    );
    private final NumberPredicate x;
    private final NumberPredicate y;
    private final NumberPredicate z;
    private final NumberPredicate horizontal;
    private final NumberPredicate absolute;

    public DistancePredicate(
        NumberPredicate numberPredicate,
        NumberPredicate numberPredicate2,
        NumberPredicate numberPredicate3,
        NumberPredicate numberPredicate4,
        NumberPredicate numberPredicate5
    ) {
        this.x = numberPredicate;
        this.y = numberPredicate2;
        this.z = numberPredicate3;
        this.horizontal = numberPredicate4;
        this.absolute = numberPredicate5;
    }

    public static DistancePredicate horizontal(NumberPredicate numberPredicate) {
        return new DistancePredicate(NumberPredicate.ANY, NumberPredicate.ANY, NumberPredicate.ANY, numberPredicate, NumberPredicate.ANY);
    }

    public static DistancePredicate vertical(NumberPredicate numberPredicate) {
        return new DistancePredicate(NumberPredicate.ANY, numberPredicate, NumberPredicate.ANY, NumberPredicate.ANY, NumberPredicate.ANY);
    }

    public boolean matches(double d, double e, double f, double g, double h, double i) {
        float j = (float)(d - g);
        float k = (float)(e - h);
        float l = (float)(f - i);
        if (!this.x.matches(MathHelper.abs(j)) || !this.y.matches(MathHelper.abs(k)) || !this.z.matches(MathHelper.abs(l))) {
            return false;
        } else {
            return !this.horizontal.matches((double)(j * j + l * l)) ? false : this.absolute.matches((double)(j * j + k * k + l * l));
        }
    }

    public static DistancePredicate fromJson(@Nullable JsonElement jsonElement) {
        if (jsonElement != null && !jsonElement.isJsonNull()) {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "distance");
            NumberPredicate numberPredicate = NumberPredicate.fromJson(jsonObject.get("x"));
            NumberPredicate numberPredicate2 = NumberPredicate.fromJson(jsonObject.get("y"));
            NumberPredicate numberPredicate3 = NumberPredicate.fromJson(jsonObject.get("z"));
            NumberPredicate numberPredicate4 = NumberPredicate.fromJson(jsonObject.get("horizontal"));
            NumberPredicate numberPredicate5 = NumberPredicate.fromJson(jsonObject.get("absolute"));
            return new DistancePredicate(numberPredicate, numberPredicate2, numberPredicate3, numberPredicate4, numberPredicate5);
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

