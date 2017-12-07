package net.minecraft.tag;

import com.google.common.collect.Sets;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;

public class Tag<T> {
    private final Identifier id;
    private final Set<T> values;

    public Tag(Identifier identifier, Collection<T> collection, boolean bl) {
        this.id = identifier;
        this.values = bl ? new LinkedHashSet<>(collection) : new HashSet<>(collection);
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

    public static class Builder<T> {
        private final Set<T> values = Sets.newLinkedHashSet();
        private boolean ordered = false;

        public static <T> Tag.Builder<T> create() {
            return new Tag.Builder<>();
        }

        public Tag.Builder<T> add(T object) {
            this.values.add(object);
            return this;
        }

        public Tag.Builder<T> add(Collection<T> collection) {
            this.values.addAll(collection);
            return this;
        }

        public Tag.Builder<T> setOrdered(boolean bl) {
            this.ordered = bl;
            return this;
        }

        public Tag<T> build(Identifier identifier) {
            return new Tag<>(identifier, this.values, this.ordered);
        }

        public Set<T> m_08713903() {
            return this.values;
        }

        public static <T> Tag.Builder<T> add(Function<Identifier, T> function, JsonObject jsonObject) {
            Tag.Builder<T> builder = create();

            for (JsonElement jsonElement : JsonUtils.getJsonArray(jsonObject, "values")) {
                Identifier identifier = new Identifier(JsonUtils.asString(jsonElement, "value"));
                T object = function.apply(identifier);
                if (object == null) {
                    throw new JsonParseException("Unknown value '" + identifier + "'");
                }

                builder.add(object);
            }

            return builder;
        }
    }
}

