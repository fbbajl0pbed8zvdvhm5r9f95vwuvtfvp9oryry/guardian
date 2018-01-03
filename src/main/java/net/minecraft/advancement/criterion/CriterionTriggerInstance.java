package net.minecraft.advancement.criterion;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import net.minecraft.resource.Identifier;

public interface CriterionTriggerInstance {
    Identifier getId();

    default JsonElement toJson() {
        return JsonNull.INSTANCE;
    }
}

