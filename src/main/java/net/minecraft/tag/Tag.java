package net.minecraft.tag;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;

public class Tag<T> {
    private final Identifier id;
    private final Set<T> values;
    private final Collection<Tag.Entry<T>> entries;

    public Tag(Identifier identifier) {
        this.id = identifier;
        this.values = Collections.emptySet();
        this.entries = Collections.emptyList();
    }

    public Tag(Identifier identifier, Collection<Tag.Entry<T>> collection, boolean bl) {
        this.id = identifier;
        this.values = bl ? new LinkedHashSet<>() : new HashSet<>();
        this.entries = collection;

        for (Tag.Entry<T> entry : collection) {
            entry.build(this.values);
        }
    }

    public JsonObject serialize(Function<T, Identifier> function) {
        JsonObject jsonObject = new JsonObject();
        JsonArray jsonArray = new JsonArray();

        for (Tag.Entry<T> entry : this.entries) {
            entry.serialize(jsonArray, function);
        }

        jsonObject.addProperty("replace", false);
        jsonObject.add("values", jsonArray);
        return jsonObject;
    }

    public boolean contains(T object) {
        return this.values.contains(object);
    }

    public Collection<T> values() {
        return this.values;
    }

    public Collection<Tag.Entry<T>> entries() {
        return this.entries;
    }

    public T pick(Random random) {
        List<T> list = new ArrayList<>(this.values());
        return list.get(random.nextInt(list.size()));
    }

    public Identifier getId() {
        return this.id;
    }

    public static class Builder<T> {
        private final Set<Tag.Entry<T>> values = Sets.newLinkedHashSet();
        private boolean ordered;

        public static <T> Tag.Builder<T> create() {
            return new Tag.Builder<>();
        }

        public Tag.Builder<T> add(Tag.Entry<T> entry) {
            this.values.add(entry);
            return this;
        }

        public Tag.Builder<T> add(T object) {
            this.values.add(new Tag.ValuesEntry<>(Collections.singleton(object)));
            return this;
        }

        @SafeVarargs
        public final Tag.Builder<T> add(T... objects) {
            this.values.add(new Tag.ValuesEntry<>(Lists.newArrayList(objects)));
            return this;
        }

        public Tag.Builder<T> add(Collection<T> collection) {
            this.values.add(new Tag.ValuesEntry<>(collection));
            return this;
        }

        public Tag.Builder<T> add(Identifier identifier) {
            this.values.add(new Tag.TagEntry<>(identifier));
            return this;
        }

        public Tag.Builder<T> add(Tag<T> tag) {
            this.values.add(new Tag.TagEntry<>(tag));
            return this;
        }

        public Tag.Builder<T> setOrdered(boolean bl) {
            this.ordered = bl;
            return this;
        }

        public boolean canBuild(Function<Identifier, Tag<T>> function) {
            for (Tag.Entry<T> entry : this.values) {
                if (!entry.canBuild(function)) {
                    return false;
                }
            }

            return true;
        }

        public Tag<T> build(Identifier identifier) {
            return new Tag<>(identifier, this.values, this.ordered);
        }

        public Tag.Builder<T> add(Predicate<Identifier> predicate, Function<Identifier, T> function, JsonObject jsonObject) {
            JsonArray jsonArray = JsonUtils.getJsonArray(jsonObject, "values");
            if (JsonUtils.getBooleanOrDefault(jsonObject, "replace", false)) {
                this.values.clear();
            }

            for (JsonElement jsonElement : jsonArray) {
                String string = JsonUtils.asString(jsonElement, "value");
                if (!string.startsWith("#")) {
                    Identifier identifier = new Identifier(string);
                    T object = function.apply(identifier);
                    if (object == null || !predicate.test(identifier)) {
                        throw new JsonParseException("Unknown value '" + identifier + "'");
                    }

                    this.add(object);
                } else {
                    this.add(new Identifier(string.substring(1)));
                }
            }

            return this;
        }
    }

    public interface Entry<T> {
        default boolean canBuild(Function<Identifier, Tag<T>> function) {
            return true;
        }

        void build(Collection<T> collection);

        void serialize(JsonArray jsonArray, Function<T, Identifier> function);
    }

    public static class TagEntry<T> implements Tag.Entry<T> {
        @Nullable
        private final Identifier id;
        @Nullable
        private Tag<T> tag;

        public TagEntry(Identifier identifier) {
            this.id = identifier;
        }

        public TagEntry(Tag<T> tag) {
            this.id = tag.getId();
            this.tag = tag;
        }

        @Override
        public boolean canBuild(Function<Identifier, Tag<T>> function) {
            if (this.tag == null) {
                this.tag = function.apply(this.id);
            }

            return this.tag != null;
        }

        @Override
        public void build(Collection<T> collection) {
            if (this.tag == null) {
                throw new IllegalStateException("Cannot build unresolved tag entry");
            }

            collection.addAll(this.tag.values());
        }

        public Identifier getId() {
            if (this.tag != null) {
                return this.tag.getId();
            } else if (this.id != null) {
                return this.id;
            } else {
                throw new IllegalStateException("Cannot serialize an anonymous tag to json!");
            }
        }

        @Override
        public void serialize(JsonArray jsonArray, Function<T, Identifier> function) {
            jsonArray.add("#" + this.getId());
        }
    }

    public static class ValuesEntry<T> implements Tag.Entry<T> {
        private final Collection<T> values;

        public ValuesEntry(Collection<T> collection) {
            this.values = collection;
        }

        @Override
        public void build(Collection<T> collection) {
            collection.addAll(this.values);
        }

        @Override
        public void serialize(JsonArray jsonArray, Function<T, Identifier> function) {
            for (T object : this.values) {
                Identifier identifier = function.apply(object);
                if (identifier == null) {
                    throw new IllegalStateException("Unable to serialize an anonymous value to json!");
                }

                jsonArray.add(identifier.toString());
            }
        }

        public Collection<T> values() {
            return this.values;
        }
    }
}

