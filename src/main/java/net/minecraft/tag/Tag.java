package net.minecraft.tag;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.registry.IdRegistry;

public class Tag<T> {
    private final Identifier id;
    private final Set<T> values;

    public Tag(Identifier identifier, Collection<T> collection) {
        this.id = identifier;
        this.values = new HashSet<>(collection);
    }

    public boolean contains(T object) {
        return this.values.contains(object);
    }

    public Collection<T> values() {
        return this.values;
    }

    public Identifier getId() {
        return this.id;
    }

    public static <T> Tag<T> m_56493639(IdRegistry<Identifier, T> idRegistry, Identifier identifier, JsonObject jsonObject) {
        Set<T> set = new HashSet<>();

        for (JsonElement jsonElement : JsonUtils.getJsonArray(jsonObject, "values")) {
            Identifier identifier2 = new Identifier(JsonUtils.asString(jsonElement, "value"));
            T object = idRegistry.get(identifier2);
            if (object == null) {
                throw new JsonParseException("Unknown value '" + identifier2 + "'");
            }

            set.add(object);
        }

        return new Tag<>(identifier, set);
    }
}

