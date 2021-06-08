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
import java.util.List;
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
    static <T> Codec<Tag<T>> codec(Supplier<TagCollection<T>> collectionSupplier) {
        return ResourceLocation.CODEC
            .flatXmap(
                resourceLocation -> Optional.ofNullable(collectionSupplier.get().getTag(resourceLocation))
                    .map(DataResult::success)
                    .orElseGet(() -> DataResult.error("Unknown tag: " + resourceLocation)),
                tag -> Optional.ofNullable(collectionSupplier.get().getId((Tag<T>)tag))
                    .map(DataResult::success)
                    .orElseGet(() -> DataResult.error("Unknown tag: " + tag))
            );
    }

    boolean contains(T element);

    List<T> getValues();

    default T getRandomElement(Random random) {
        List<T> list = this.getValues();
        return list.get(random.nextInt(list.size()));
    }

    static <T> Tag<T> fromSet(Set<T> elements) {
        return SetTag.create(elements);
    }

    class Builder {
        private final List<Tag.BuilderEntry> entries = Lists.newArrayList();

        public static Tag.Builder tag() {
            return new Tag.Builder();
        }

        public Tag.Builder add(Tag.BuilderEntry proxyTag) {
            this.entries.add(proxyTag);
            return this;
        }

        public Tag.Builder add(Tag.Entry tagEntry, String identifier) {
            return this.add(new Tag.BuilderEntry(tagEntry, identifier));
        }

        public Tag.Builder addElement(ResourceLocation registryName, String identifier) {
            return this.add(new Tag.ElementEntry(registryName), identifier);
        }

        public Tag.Builder addOptionalElement(ResourceLocation resourceLocation, String string) {
            return this.add(new Tag.OptionalElementEntry(resourceLocation), string);
        }

        public Tag.Builder addTag(ResourceLocation tag, String identifier) {
            return this.add(new Tag.TagEntry(tag), identifier);
        }

        public Tag.Builder addOptionalTag(ResourceLocation resourceLocation, String string) {
            return this.add(new Tag.OptionalTagEntry(resourceLocation), string);
        }

        public <T> Either<Collection<Tag.BuilderEntry>, Tag<T>> build(Function<ResourceLocation, Tag<T>> function, Function<ResourceLocation, T> function2) {
            ImmutableSet.Builder<T> builder = ImmutableSet.builder();
            List<Tag.BuilderEntry> list = Lists.newArrayList();

            for (Tag.BuilderEntry builderEntry : this.entries) {
                if (!builderEntry.getEntry().build(function, function2, builder::add)) {
                    list.add(builderEntry);
                }
            }

            return list.isEmpty() ? Either.right(Tag.fromSet(builder.build())) : Either.left(list);
        }

        public Stream<Tag.BuilderEntry> getEntries() {
            return this.entries.stream();
        }

        public void visitRequiredDependencies(Consumer<ResourceLocation> consumer) {
            this.entries.forEach(builderEntry -> builderEntry.entry.visitRequiredDependencies(consumer));
        }

        public void visitOptionalDependencies(Consumer<ResourceLocation> consumer) {
            this.entries.forEach(builderEntry -> builderEntry.entry.visitOptionalDependencies(consumer));
        }

        public Tag.Builder addFromJson(JsonObject json, String identifier) {
            JsonArray jsonArray = GsonHelper.getAsJsonArray(json, "values");
            List<Tag.Entry> list = Lists.newArrayList();

            for (JsonElement jsonElement : jsonArray) {
                list.add(parseEntry(jsonElement));
            }

            if (GsonHelper.getAsBoolean(json, "replace", false)) {
                this.entries.clear();
            }

            list.forEach(entry -> this.entries.add(new Tag.BuilderEntry(entry, identifier)));
            return this;
        }

        private static Tag.Entry parseEntry(JsonElement json) {
            String string;
            boolean bl;
            if (json.isJsonObject()) {
                JsonObject jsonObject = json.getAsJsonObject();
                string = GsonHelper.getAsString(jsonObject, "id");
                bl = GsonHelper.getAsBoolean(jsonObject, "required", true);
            } else {
                string = GsonHelper.convertToString(json, "id");
                bl = true;
            }

            if (string.startsWith("#")) {
                ResourceLocation resourceLocation = new ResourceLocation(string.substring(1));
                return bl ? new Tag.TagEntry(resourceLocation) : new Tag.OptionalTagEntry(resourceLocation);
            } else {
                ResourceLocation resourceLocation2 = new ResourceLocation(string);
                return bl ? new Tag.ElementEntry(resourceLocation2) : new Tag.OptionalElementEntry(resourceLocation2);
            }
        }

        public JsonObject serializeToJson() {
            JsonObject jsonObject = new JsonObject();
            JsonArray jsonArray = new JsonArray();

            for (Tag.BuilderEntry builderEntry : this.entries) {
                builderEntry.getEntry().serializeTo(jsonArray);
            }

            jsonObject.addProperty("replace", false);
            jsonObject.add("values", jsonArray);
            return jsonObject;
        }
    }

    class BuilderEntry {
        final Tag.Entry entry;
        private final String source;

        BuilderEntry(Tag.Entry entry, String string) {
            this.entry = entry;
            this.source = string;
        }

        public Tag.Entry getEntry() {
            return this.entry;
        }

        public String getSource() {
            return this.source;
        }

        @Override
        public String toString() {
            return this.entry + " (from " + this.source + ")";
        }
    }

    class ElementEntry implements Tag.Entry {
        private final ResourceLocation id;

        public ElementEntry(ResourceLocation resourceLocation) {
            this.id = resourceLocation;
        }

        @Override
        public <T> boolean build(
            Function<ResourceLocation, Tag<T>> resourceTagFunction, Function<ResourceLocation, T> resourceElementFunction, Consumer<T> elementConsumer
        ) {
            T object = resourceElementFunction.apply(this.id);
            if (object == null) {
                return false;
            }

            elementConsumer.accept(object);
            return true;
        }

        @Override
        public void serializeTo(JsonArray jsonArray) {
            jsonArray.add(this.id.toString());
        }

        @Override
        public boolean verifyIfPresent(Predicate<ResourceLocation> predicate, Predicate<ResourceLocation> predicate2) {
            return predicate.test(this.id);
        }

        @Override
        public String toString() {
            return this.id.toString();
        }
    }

    interface Entry {
        <T> boolean build(
            Function<ResourceLocation, Tag<T>> resourceTagFunction, Function<ResourceLocation, T> resourceElementFunction, Consumer<T> elementConsumer
        );

        void serializeTo(JsonArray jsonArray);

        default void visitRequiredDependencies(Consumer<ResourceLocation> consumer) {
        }

        default void visitOptionalDependencies(Consumer<ResourceLocation> consumer) {
        }

        boolean verifyIfPresent(Predicate<ResourceLocation> predicate, Predicate<ResourceLocation> predicate2);
    }

    interface Named<T> extends Tag<T> {
        ResourceLocation getName();
    }

    class OptionalElementEntry implements Tag.Entry {
        private final ResourceLocation id;

        public OptionalElementEntry(ResourceLocation resourceLocation) {
            this.id = resourceLocation;
        }

        @Override
        public <T> boolean build(
            Function<ResourceLocation, Tag<T>> resourceTagFunction, Function<ResourceLocation, T> resourceElementFunction, Consumer<T> elementConsumer
        ) {
            T object = resourceElementFunction.apply(this.id);
            if (object != null) {
                elementConsumer.accept(object);
            }

            return true;
        }

        @Override
        public void serializeTo(JsonArray jsonArray) {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("id", this.id.toString());
            jsonObject.addProperty("required", false);
            jsonArray.add(jsonObject);
        }

        @Override
        public boolean verifyIfPresent(Predicate<ResourceLocation> predicate, Predicate<ResourceLocation> predicate2) {
            return true;
        }

        @Override
        public String toString() {
            return this.id + "?";
        }
    }

    class OptionalTagEntry implements Tag.Entry {
        private final ResourceLocation id;

        public OptionalTagEntry(ResourceLocation resourceLocation) {
            this.id = resourceLocation;
        }

        @Override
        public <T> boolean build(
            Function<ResourceLocation, Tag<T>> resourceTagFunction, Function<ResourceLocation, T> resourceElementFunction, Consumer<T> elementConsumer
        ) {
            Tag<T> tag = resourceTagFunction.apply(this.id);
            if (tag != null) {
                tag.getValues().forEach(elementConsumer);
            }

            return true;
        }

        @Override
        public void serializeTo(JsonArray jsonArray) {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("id", "#" + this.id);
            jsonObject.addProperty("required", false);
            jsonArray.add(jsonObject);
        }

        @Override
        public String toString() {
            return "#" + this.id + "?";
        }

        @Override
        public void visitOptionalDependencies(Consumer<ResourceLocation> consumer) {
            consumer.accept(this.id);
        }

        @Override
        public boolean verifyIfPresent(Predicate<ResourceLocation> predicate, Predicate<ResourceLocation> predicate2) {
            return true;
        }
    }

    class TagEntry implements Tag.Entry {
        private final ResourceLocation id;

        public TagEntry(ResourceLocation resourceLocation) {
            this.id = resourceLocation;
        }

        @Override
        public <T> boolean build(
            Function<ResourceLocation, Tag<T>> resourceTagFunction, Function<ResourceLocation, T> resourceElementFunction, Consumer<T> elementConsumer
        ) {
            Tag<T> tag = resourceTagFunction.apply(this.id);
            if (tag == null) {
                return false;
            }

            tag.getValues().forEach(elementConsumer);
            return true;
        }

        @Override
        public void serializeTo(JsonArray jsonArray) {
            jsonArray.add("#" + this.id);
        }

        @Override
        public String toString() {
            return "#" + this.id;
        }

        @Override
        public boolean verifyIfPresent(Predicate<ResourceLocation> predicate, Predicate<ResourceLocation> predicate2) {
            return predicate2.test(this.id);
        }

        @Override
        public void visitRequiredDependencies(Consumer<ResourceLocation> consumer) {
            consumer.accept(this.id);
        }
    }
}

