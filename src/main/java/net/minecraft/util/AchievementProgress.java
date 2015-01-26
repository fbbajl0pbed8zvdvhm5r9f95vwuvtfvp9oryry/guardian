package net.minecraft.util;

import com.google.common.collect.ForwardingSet;
import com.google.common.collect.Sets;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.Set;
import net.minecraft.stat.StatProgress;

public class AchievementProgress extends ForwardingSet<String> implements StatProgress {
    private final Set<String> progress = Sets.newHashSet();

    @Override
    public void update(JsonElement jsonElement) {
        if (jsonElement.isJsonArray()) {
            for (JsonElement jsonElement2 : jsonElement.getAsJsonArray()) {
                this.add(jsonElement2.getAsString());
            }
        }
    }

    @Override
    public JsonElement toJson() {
        JsonArray jsonArray = new JsonArray();

        for (String string : this) {
            jsonArray.add(new JsonPrimitive(string));
        }

        return jsonArray;
    }

    @Override
    protected Set<String> delegate() {
        return this.progress;
    }
}

