package net.minecraft.tags;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;

public interface Tag<T> {
    static <T> Codec<Tag<T>> codec(Supplier<TagCollection<T>> supplier) {
        return ResourceLocation.CODEC.flatXmap((resourceLocation) -> {
            return (DataResult)Optional.ofNullable(((TagCollection)supplier.get()).getTag(resourceLocation)).map(DataResult::success).orElseGet(() -> {
                return DataResult.error("Unknown tag: " + resourceLocation);
            });
        }, (tag) -> {
            return (DataResult)Optional.ofNullable(((TagCollection)supplier.get()).getId(tag)).map(DataResult::success).orElseGet(() -> {
                return DataResult.error("Unknown tag: " + tag);
            });
        });
    }

    boolean contains(T var1);

    List<T> getValues();

    default Optional<T> getRandomElement(Random random) {
        List<T> list = this.getValues();
        int i = list.size();
        return i > 0 ? Optional.of(list.get(random.nextInt(i))) : Optional.empty();
    }

    static <T> Tag<T> fromSet(Set<T> set) {
        return SetTag.create(set);
    }

    public interface Named<T> extends Tag<T> {
        ResourceLocation getName();
    }

    public static class OptionalTagEntry implements Entry {
        private final ResourceLocation id;

        public OptionalTagEntry(ResourceLocation resourceLocation) {
            this.id = resourceLocation;
        }

        public <T> boolean build(Function<ResourceLocation, Tag<T>> function, Function<ResourceLocation, T> function2, Consumer<T> consumer) {
            Tag<T> tag = (Tag)function.apply(this.id);
            if (tag != null) {
                tag.getValues().forEach(consumer);
            }

            return true;
        }

        public void serializeTo(JsonArray jsonArray) {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("id", "#" + this.id);
            jsonObject.addProperty("required", false);
            jsonArray.add((JsonElement)jsonObject);
        }

        public String toString() {
            return "#" + this.id + "?";
        }

        public void visitOptionalDependencies(Consumer<ResourceLocation> consumer) {
            consumer.accept(this.id);
        }

        public boolean verifyIfPresent(Predicate<ResourceLocation> predicate, Predicate<ResourceLocation> predicate2) {
            return true;
        }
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

        public boolean verifyIfPresent(Predicate<ResourceLocation> predicate, Predicate<ResourceLocation> predicate2) {
            return predicate2.test(this.id);
        }

        public void visitRequiredDependencies(Consumer<ResourceLocation> consumer) {
            consumer.accept(this.id);
        }
    }

    public static class OptionalElementEntry implements Entry {
        private final ResourceLocation id;

        public OptionalElementEntry(ResourceLocation resourceLocation) {
            this.id = resourceLocation;
        }

        public <T> boolean build(Function<ResourceLocation, Tag<T>> function, Function<ResourceLocation, T> function2, Consumer<T> consumer) {
            T object = function2.apply(this.id);
            if (object != null) {
                consumer.accept(object);
            }

            return true;
        }

        public void serializeTo(JsonArray jsonArray) {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("id", this.id.toString());
            jsonObject.addProperty("required", false);
            jsonArray.add((JsonElement)jsonObject);
        }

        public boolean verifyIfPresent(Predicate<ResourceLocation> predicate, Predicate<ResourceLocation> predicate2) {
            return true;
        }

        public String toString() {
            return this.id + "?";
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

        public boolean verifyIfPresent(Predicate<ResourceLocation> predicate, Predicate<ResourceLocation> predicate2) {
            return predicate.test(this.id);
        }

        public String toString() {
            return this.id.toString();
        }
    }

    public interface Entry {
        <T> boolean build(Function<ResourceLocation, Tag<T>> var1, Function<ResourceLocation, T> var2, Consumer<T> var3);

        void serializeTo(JsonArray var1);

        default void visitRequiredDependencies(Consumer<ResourceLocation> consumer) {
        }

        default void visitOptionalDependencies(Consumer<ResourceLocation> consumer) {
        }

        boolean verifyIfPresent(Predicate<ResourceLocation> var1, Predicate<ResourceLocation> var2);
    }

    public static class Builder {
        private final List<BuilderEntry> entries = Lists.newArrayList();

        public static Builder tag() {
            return new Builder();
        }

        public Builder add(BuilderEntry builderEntry) {
            this.entries.add(builderEntry);
            return this;
        }

        public Builder add(Entry entry, String string) {
            return this.add(new BuilderEntry(entry, string));
        }

        public Builder addElement(ResourceLocation resourceLocation, String string) {
            return this.add(new ElementEntry(resourceLocation), string);
        }

        public Builder addOptionalElement(ResourceLocation resourceLocation, String string) {
            return this.add(new OptionalElementEntry(resourceLocation), string);
        }

        public Builder addTag(ResourceLocation resourceLocation, String string) {
            return this.add(new TagEntry(resourceLocation), string);
        }

        public Builder addOptionalTag(ResourceLocation resourceLocation, String string) {
            return this.add(new OptionalTagEntry(resourceLocation), string);
        }

        public <T> Either<Collection<BuilderEntry>, Tag<T>> build(Function<ResourceLocation, Tag<T>> function, Function<ResourceLocation, T> function2) {
            ImmutableSet.Builder<T> builder = ImmutableSet.builder();
            List<BuilderEntry> list = Lists.newArrayList();
            Iterator var5 = this.entries.iterator();

            while(var5.hasNext()) {
                BuilderEntry builderEntry = (BuilderEntry)var5.next();
                Entry var10000 = builderEntry.getEntry();
                Objects.requireNonNull(builder);
                if (!var10000.build(function, function2, builder::add)) {
                    list.add(builderEntry);
                }
            }

            return list.isEmpty() ? Either.right(Tag.fromSet(builder.build())) : Either.left(list);
        }

        public Stream<BuilderEntry> getEntries() {
            return this.entries.stream();
        }

        public void visitRequiredDependencies(Consumer<ResourceLocation> consumer) {
            this.entries.forEach((builderEntry) -> {
                builderEntry.entry.visitRequiredDependencies(consumer);
            });
        }

        public void visitOptionalDependencies(Consumer<ResourceLocation> consumer) {
            this.entries.forEach((builderEntry) -> {
                builderEntry.entry.visitOptionalDependencies(consumer);
            });
        }

        public Builder addFromJson(JsonObject jsonObject, String string) {
            JsonArray jsonArray = GsonHelper.getAsJsonArray(jsonObject, "values");
            List<Entry> list = Lists.newArrayList();
            Iterator var5 = jsonArray.iterator();

            while(var5.hasNext()) {
                JsonElement jsonElement = (JsonElement)var5.next();
                list.add(parseEntry(jsonElement));
            }

            if (GsonHelper.getAsBoolean(jsonObject, "replace", false)) {
                this.entries.clear();
            }

            list.forEach((entry) -> {
                this.entries.add(new BuilderEntry(entry, string));
            });
            return this;
        }

        private static Entry parseEntry(JsonElement jsonElement) {
            String string2;
            boolean bl2;
            if (jsonElement.isJsonObject()) {
                JsonObject jsonObject = jsonElement.getAsJsonObject();
                string2 = GsonHelper.getAsString(jsonObject, "id");
                bl2 = GsonHelper.getAsBoolean(jsonObject, "required", true);
            } else {
                string2 = GsonHelper.convertToString(jsonElement, "id");
                bl2 = true;
            }

            ResourceLocation resourceLocation2;
            if (string2.startsWith("#")) {
                resourceLocation2 = new ResourceLocation(string2.substring(1));
                return (Entry)(bl2 ? new TagEntry(resourceLocation2) : new OptionalTagEntry(resourceLocation2));
            } else {
                resourceLocation2 = new ResourceLocation(string2);
                return (Entry)(bl2 ? new ElementEntry(resourceLocation2) : new OptionalElementEntry(resourceLocation2));
            }
        }

        public JsonObject serializeToJson() {
            JsonObject jsonObject = new JsonObject();
            JsonArray jsonArray = new JsonArray();
            Iterator var3 = this.entries.iterator();

            while(var3.hasNext()) {
                BuilderEntry builderEntry = (BuilderEntry)var3.next();
                builderEntry.getEntry().serializeTo(jsonArray);
            }

            jsonObject.addProperty("replace", false);
            jsonObject.add("values", jsonArray);
            return jsonObject;
        }
    }

    public static class BuilderEntry {
        final Entry entry;
        private final String source;

        BuilderEntry(Entry entry, String string) {
            this.entry = entry;
            this.source = string;
        }

        public Entry getEntry() {
            return this.entry;
        }

        public String getSource() {
            return this.source;
        }

        public String toString() {
            return this.entry + " (from " + this.source + ")";
        }
    }
}

