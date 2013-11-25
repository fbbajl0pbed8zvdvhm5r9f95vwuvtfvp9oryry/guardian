package net.minecraft.util;

import com.google.common.collect.ForwardingSet;
import com.google.common.collect.Sets;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.Set;
import net.minecraft.stat.StatProgress;

public class AchievementProgress extends ForwardingSet implements StatProgress {
    private final Set progress = Sets.newHashSet();

    @Override
    public void update(JsonElement var1) {
        if (var1.isJsonArray()) {
            for (JsonElement var3 : var1.getAsJsonArray()) {
                this.add(var3.getAsString());
            }
        }
    }

    @Override
    public JsonElement toJson() {
        JsonArray var1 = new JsonArray();

        for (String var3 : this) {
            var1.add(new JsonPrimitive(var3));
        }

        return var1;
    }

    @Override
    protected Set delegate() {
        return this.progress;
    }
}

