package net.minecraft.tags;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;

public class Tag<T> {
    private final ResourceLocation id;
    private final Set<T> values;
    private final Collection<Entry<T>> source;

    public Tag(ResourceLocation resourceLocation) {
        this.id = resourceLocation;
        this.values = Collections.emptySet();
        this.source = Collections.emptyList();
    }

    public Tag(ResourceLocation resourceLocation, Collection<Entry<T>> collection, boolean bl) {
        this.id = resourceLocation;
        this.values = (Set)(bl ? Sets.newLinkedHashSet() : Sets.newHashSet());
        this.source = collection;
        Iterator var4 = collection.iterator();

        while(var4.hasNext()) {
            Entry<T> entry = (Entry)var4.next();
            entry.build(this.values);
        }

    }

    public JsonObject serializeToJson(Function<T, ResourceLocation> function) {
        JsonObject jsonObject = new JsonObject();
        JsonArray jsonArray = new JsonArray();
        Iterator var4 = this.source.iterator();

        while(var4.hasNext()) {
            Entry<T> entry = (Entry)var4.next();
            entry.serializeTo(jsonArray, function);
        }

        jsonObject.addProperty("replace", false);
        jsonObject.add("values", jsonArray);
        return jsonObject;
    }

    public boolean contains(T object) {
        return this.values.contains(object);
    }

    public Collection<T> getValues() {
        return this.values;
    }

    public Collection<Entry<T>> getSource() {
        return this.source;
    }

    public T getRandomElement(Random random) {
        List<T> list = Lists.newArrayList((Iterable)this.getValues());
        return list.get(random.nextInt(list.size()));
    }

    public ResourceLocation getId() {
        return this.id;
    }

    public static class TagEntry<T> implements Entry<T> {
        @Nullable
        private final ResourceLocation id;
        @Nullable
        private Tag<T> tag;

        public TagEntry(ResourceLocation resourceLocation) {
            this.id = resourceLocation;
        }

        public TagEntry(Tag<T> tag) {
            this.id = tag.getId();
            this.tag = tag;
        }

        public boolean canBuild(Function<ResourceLocation, Tag<T>> function) {
            if (this.tag == null) {
                this.tag = (Tag)function.apply(this.id);
            }

            return this.tag != null;
        }

        public void build(Collection<T> collection) {
            if (this.tag == null) {
                throw (IllegalStateException)Util.pauseInIde(new IllegalStateException("Cannot build unresolved tag entry"));
            } else {
                collection.addAll(this.tag.getValues());
            }
        }

        public ResourceLocation getId() {
            if (this.tag != null) {
                return this.tag.getId();
            } else if (this.id != null) {
                return this.id;
            } else {
                throw new IllegalStateException("Cannot serialize an anonymous tag to json!");
            }
        }

        public void serializeTo(JsonArray jsonArray, Function<T, ResourceLocation> function) {
            jsonArray.add("#" + this.getId());
        }
    }

    public static class ValuesEntry<T> implements Entry<T> {
        private final Collection<T> values;

        public ValuesEntry(Collection<T> collection) {
            this.values = collection;
        }

        public void build(Collection<T> collection) {
            collection.addAll(this.values);
        }

        public void serializeTo(JsonArray jsonArray, Function<T, ResourceLocation> function) {
            Iterator var3 = this.values.iterator();

            while(var3.hasNext()) {
                T object = var3.next();
                ResourceLocation resourceLocation = (ResourceLocation)function.apply(object);
                if (resourceLocation == null) {
                    throw new IllegalStateException("Unable to serialize an anonymous value to json!");
                }

                jsonArray.add(resourceLocation.toString());
            }

        }

        public Collection<T> getValues() {
            return this.values;
        }
    }

    public interface Entry<T> {
        default boolean canBuild(Function<ResourceLocation, Tag<T>> function) {
            return true;
        }

        void build(Collection<T> var1);

        void serializeTo(JsonArray var1, Function<T, ResourceLocation> var2);
    }

    public static class Builder<T> {
        private final Set<Entry<T>> values = Sets.newLinkedHashSet();
        private boolean ordered;

        public static <T> Builder<T> tag() {
            return new Builder();
        }

        public Builder<T> add(Entry<T> entry) {
            this.values.add(entry);
            return this;
        }

        public Builder<T> add(T object) {
            this.values.add(new ValuesEntry(Collections.singleton(object)));
            return this;
        }

        @SafeVarargs
        public final Builder<T> add(T... objects) {
            this.values.add(new ValuesEntry(Lists.newArrayList(objects)));
            return this;
        }

        public Builder<T> addTag(Tag<T> tag) {
            this.values.add(new TagEntry(tag));
            return this;
        }

        public Builder<T> keepOrder(boolean bl) {
            this.ordered = bl;
            return this;
        }

        public boolean canBuild(Function<ResourceLocation, Tag<T>> function) {
            Iterator var2 = this.values.iterator();

            Entry entry;
            do {
                if (!var2.hasNext()) {
                    return true;
                }

                entry = (Entry)var2.next();
            } while(entry.canBuild(function));

            return false;
        }

        public Tag<T> build(ResourceLocation resourceLocation) {
            return new Tag(resourceLocation, this.values, this.ordered);
        }

        public Builder<T> addFromJson(Function<ResourceLocation, Optional<T>> function, JsonObject jsonObject) {
            JsonArray jsonArray = GsonHelper.getAsJsonArray(jsonObject, "values");
            List<Entry<T>> list = Lists.newArrayList();
            Iterator var5 = jsonArray.iterator();

            while(var5.hasNext()) {
                JsonElement jsonElement = (JsonElement)var5.next();
                String string = GsonHelper.convertToString(jsonElement, "value");
                if (string.startsWith("#")) {
                    list.add(new TagEntry(new ResourceLocation(string.substring(1))));
                } else {
                    ResourceLocation resourceLocation = new ResourceLocation(string);
                    list.add(new ValuesEntry(Collections.singleton(((Optional)function.apply(resourceLocation)).orElseThrow(() -> {
                        return new JsonParseException("Unknown value '" + resourceLocation + "'");
                    }))));
                }
            }

            if (GsonHelper.getAsBoolean(jsonObject, "replace", false)) {
                this.values.clear();
            }

            this.values.addAll(list);
            return this;
        }
    }
}

