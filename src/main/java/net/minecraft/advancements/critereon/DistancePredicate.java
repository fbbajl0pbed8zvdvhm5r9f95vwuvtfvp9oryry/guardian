package net.minecraft.advancements.critereon;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import javax.annotation.Nullable;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;

public class DistancePredicate {
    public static final DistancePredicate ANY = new DistancePredicate(
        MinMaxBounds.Floats.ANY, MinMaxBounds.Floats.ANY, MinMaxBounds.Floats.ANY, MinMaxBounds.Floats.ANY, MinMaxBounds.Floats.ANY
    );
    private final MinMaxBounds.Floats x;
    private final MinMaxBounds.Floats y;
    private final MinMaxBounds.Floats z;
    private final MinMaxBounds.Floats horizontal;
    private final MinMaxBounds.Floats absolute;

    public DistancePredicate(MinMaxBounds.Floats x, MinMaxBounds.Floats y, MinMaxBounds.Floats z, MinMaxBounds.Floats horizontal, MinMaxBounds.Floats absolute) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.horizontal = horizontal;
        this.absolute = absolute;
    }

    public static DistancePredicate horizontal(MinMaxBounds.Floats horizontal) {
        return new DistancePredicate(MinMaxBounds.Floats.ANY, MinMaxBounds.Floats.ANY, MinMaxBounds.Floats.ANY, horizontal, MinMaxBounds.Floats.ANY);
    }

    public static DistancePredicate vertical(MinMaxBounds.Floats vertical) {
        return new DistancePredicate(MinMaxBounds.Floats.ANY, vertical, MinMaxBounds.Floats.ANY, MinMaxBounds.Floats.ANY, MinMaxBounds.Floats.ANY);
    }

    public boolean matches(double x1, double y1, double z1, double x2, double y2, double z2) {
        float f = (float)(x1 - x2);
        float g = (float)(y1 - y2);
        float h = (float)(z1 - z2);
        if (!this.x.matches(Mth.abs(f)) || !this.y.matches(Mth.abs(g)) || !this.z.matches(Mth.abs(h))) {
            return false;
        } else {
            return !this.horizontal.matchesSqr(f * f + h * h) ? false : this.absolute.matchesSqr(f * f + g * g + h * h);
        }
    }

    public static DistancePredicate fromJson(@Nullable JsonElement element) {
        if (element != null && !element.isJsonNull()) {
            JsonObject jsonObject = GsonHelper.convertToJsonObject(element, "distance");
            MinMaxBounds.Floats floats = MinMaxBounds.Floats.fromJson(jsonObject.get("x"));
            MinMaxBounds.Floats floats2 = MinMaxBounds.Floats.fromJson(jsonObject.get("y"));
            MinMaxBounds.Floats floats3 = MinMaxBounds.Floats.fromJson(jsonObject.get("z"));
            MinMaxBounds.Floats floats4 = MinMaxBounds.Floats.fromJson(jsonObject.get("horizontal"));
            MinMaxBounds.Floats floats5 = MinMaxBounds.Floats.fromJson(jsonObject.get("absolute"));
            return new DistancePredicate(floats, floats2, floats3, floats4, floats5);
        } else {
            return ANY;
        }
    }

    public JsonElement serializeToJson() {
        if (this == ANY) {
            return JsonNull.INSTANCE;
        }

        JsonObject jsonObject = new JsonObject();
        jsonObject.add("x", this.x.serializeToJson());
        jsonObject.add("y", this.y.serializeToJson());
        jsonObject.add("z", this.z.serializeToJson());
        jsonObject.add("horizontal", this.horizontal.serializeToJson());
        jsonObject.add("absolute", this.absolute.serializeToJson());
        return jsonObject;
    }
}

