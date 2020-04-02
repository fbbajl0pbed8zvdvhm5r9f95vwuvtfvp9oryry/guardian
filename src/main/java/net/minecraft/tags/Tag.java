package net.minecraft.tags;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;

public interface Tag<T> {
    boolean contains(T var1);

    List<T> getValues();

    default T getRandomElement(Random random) {
        List<T> list = this.getValues();
        return list.get(random.nextInt(list.size()));
    }

    static <T> Tag<T> fromSet(final Set<T> set) {
        final ImmutableList<T> immutableList = ImmutableList.copyOf((Collection)set);
        return new Tag<T>() {
            public boolean contains(T object) {
                return set.contains(object);
            }

            public List<T> getValues() {
                return immutableList;
            }
        };
    }

    public interface Named<T> extends Tag<T> {
        ResourceLocation getName();
    }

    public static class TagEntry implements Entry {
        private final ResourceLocation id;

        public TagEntry(ResourceLocation resourceLocation) {
            this.id = resourceLocation;
        }

        public <T> boolean build(Function<ResourceLocation, Tag<T>> function, Function<ResourceLocation, T> function2, Consumer<T> consumer) {
            Tag<T> tag = (Tag)function.apply(this.id);
            if (tag == null) {
                return false;
            } else {
                tag.getValues().forEach(consumer);
                return true;
            }
        }

        public void serializeTo(JsonArray jsonArray) {
            jsonArray.add("#" + this.id);
        }

        public String toString() {
            return "#" + this.id;
        }
    }

    public static class ElementEntry implements Entry {
        private final ResourceLocation id;

        public ElementEntry(ResourceLocation resourceLocation) {
            this.id = resourceLocation;
        }

        public <T> boolean build(Function<ResourceLocation, Tag<T>> function, Function<ResourceLocation, T> function2, Consumer<T> consumer) {
            T object = function2.apply(this.id);
            if (object == null) {
                return false;
            } else {
                consumer.accept(object);
                return true;
            }
        }

        public void serializeTo(JsonArray jsonArray) {
            jsonArray.add(this.id.toString());
        }

        public String toString() {
            return this.id.toString();
        }
    }

    public interface Entry {
        <T> boolean build(Function<ResourceLocation, Tag<T>> var1, Function<ResourceLocation, T> var2, Consumer<T> var3);

        void serializeTo(JsonArray var1);
    }

    public static class TypedBuilder<T> extends Builder {
        private final Function<T, ResourceLocation> elementLookup;

        public TypedBuilder(Function<T, ResourceLocation> function) {
            this.elementLookup = function;
        }

        public TypedBuilder<T> add(T object) {
            this.addElement((ResourceLocation)this.elementLookup.apply(object));
            return this;
        }

        public TypedBuilder<T> add(Collection<T> collection) {
            collection.stream().map(this.elementLookup).forEach(this::addElement);
            return this;
        }

        @SafeVarargs
        public final TypedBuilder<T> add(T... objects) {
            this.add((Collection)Arrays.asList(objects));
            return this;
        }

        public TypedBuilder<T> addTag(Named<T> named) {
            this.addTag(named.getName());
            return this;
        }
    }

    public static class Builder {
        private final Set<Entry> entries = Sets.newLinkedHashSet();

        public static Builder tag() {
            return new Builder();
        }

        public Builder add(Entry entry) {
            this.entries.add(entry);
            return this;
        }

        public Builder addElement(ResourceLocation resourceLocation) {
            return this.add(new ElementEntry(resourceLocation));
        }

        public Builder addTag(ResourceLocation resourceLocation) {
            return this.add(new TagEntry(resourceLocation));
        }

        public <T> Optional<Tag<T>> build(Function<ResourceLocation, Tag<T>> function, Function<ResourceLocation, T> function2) {
            ImmutableSet.Builder<T> builder = ImmutableSet.builder();
            Iterator var4 = this.entries.iterator();

            Entry entry;
            do {
                if (!var4.hasNext()) {
                    return Optional.of(Tag.fromSet(builder.build()));
                }

                entry = (Entry)var4.next();
                builder.getClass();
            } while(entry.build(function, function2, builder::add));

            return Optional.empty();
        }

        public Stream<Entry> getEntries() {
            return this.entries.stream();
        }

        public <T> Stream<Entry> getUnresolvedEntries(Function<ResourceLocation, Tag<T>> function, Function<ResourceLocation, T> function2) {
            return this.getEntries().filter((entry) -> {
                return !entry.build(function, function2, (object) -> {
                });
            });
        }

        public Builder addFromJson(JsonObject jsonObject) {
            JsonArray jsonArray = GsonHelper.getAsJsonArray(jsonObject, "values");
            List<Entry> list = Lists.newArrayList();
            Iterator var4 = jsonArray.iterator();

            while(var4.hasNext()) {
                JsonElement jsonElement = (JsonElement)var4.next();
                String string = GsonHelper.convertToString(jsonElement, "value");
                if (string.startsWith("#")) {
                    list.add(new TagEntry(new ResourceLocation(string.substring(1))));
                } else {
                    list.add(new ElementEntry(new ResourceLocation(string)));
                }
            }

            if (GsonHelper.getAsBoolean(jsonObject, "replace", false)) {
                this.entries.clear();
            }

            this.entries.addAll(list);
            return this;
        }

        public JsonObject serializeToJson() {
            JsonObject jsonObject = new JsonObject();
            JsonArray jsonArray = new JsonArray();
            Iterator var3 = this.entries.iterator();

            while(var3.hasNext()) {
                Entry entry = (Entry)var3.next();
                entry.serializeTo(jsonArray);
            }

            jsonObject.addProperty("replace", false);
            jsonObject.add("values", jsonArray);
            return jsonObject;
        }
    }
}

