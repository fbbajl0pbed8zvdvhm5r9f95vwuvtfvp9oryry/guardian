package net.minecraft.core;

import com.mojang.datafixers.util.Either;
import java.util.Collection;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;

public interface Holder<T> {
    T value();

    boolean isBound();

    boolean is(ResourceLocation var1);

    boolean is(ResourceKey<T> var1);

    boolean is(Predicate<ResourceKey<T>> var1);

    boolean is(TagKey<T> var1);

    Stream<TagKey<T>> tags();

    Either<ResourceKey<T>, T> unwrap();

    Optional<ResourceKey<T>> unwrapKey();

    Kind kind();

    boolean isValidInRegistry(Registry<T> var1);

    static <T> Holder<T> direct(T object) {
        return new Direct(object);
    }

    static <T> Holder<T> hackyErase(Holder<? extends T> holder) {
        return holder;
    }

    public static record Direct<T>(T value) implements Holder<T> {
        public Direct(T object) {
            this.value = object;
        }

        public boolean isBound() {
            return true;
        }

        public boolean is(ResourceLocation resourceLocation) {
            return false;
        }

        public boolean is(ResourceKey<T> resourceKey) {
            return false;
        }

        public boolean is(TagKey<T> tagKey) {
            return false;
        }

        public boolean is(Predicate<ResourceKey<T>> predicate) {
            return false;
        }

        public Either<ResourceKey<T>, T> unwrap() {
            return Either.right(this.value);
        }

        public Optional<ResourceKey<T>> unwrapKey() {
            return Optional.empty();
        }

        public Kind kind() {
            return Holder.Kind.DIRECT;
        }

        public String toString() {
            return "Direct{" + this.value + "}";
        }

        public boolean isValidInRegistry(Registry<T> registry) {
            return true;
        }

        public Stream<TagKey<T>> tags() {
            return Stream.of();
        }

        public T value() {
            return this.value;
        }
    }

    public static class Reference<T> implements Holder<T> {
        private final Registry<T> registry;
        private Set<TagKey<T>> tags = Set.of();
        private final Type type;
        @Nullable
        private ResourceKey<T> key;
        @Nullable
        private T value;

        private Reference(Type type, Registry<T> registry, @Nullable ResourceKey<T> resourceKey, @Nullable T object) {
            this.registry = registry;
            this.type = type;
            this.key = resourceKey;
            this.value = object;
        }

        public static <T> Reference<T> createStandAlone(Registry<T> registry, ResourceKey<T> resourceKey) {
            return new Reference(Holder.Reference.Type.STAND_ALONE, registry, resourceKey, (Object)null);
        }

        /** @deprecated */
        @Deprecated
        public static <T> Reference<T> createIntrusive(Registry<T> registry, @Nullable T object) {
            return new Reference(Holder.Reference.Type.INTRUSIVE, registry, (ResourceKey)null, object);
        }

        public ResourceKey<T> key() {
            if (this.key == null) {
                throw new IllegalStateException("Trying to access unbound value '" + this.value + "' from registry " + this.registry);
            } else {
                return this.key;
            }
        }

        public T value() {
            if (this.value == null) {
                throw new IllegalStateException("Trying to access unbound value '" + this.key + "' from registry " + this.registry);
            } else {
                return this.value;
            }
        }

        public boolean is(ResourceLocation resourceLocation) {
            return this.key().location().equals(resourceLocation);
        }

        public boolean is(ResourceKey<T> resourceKey) {
            return this.key() == resourceKey;
        }

        public boolean is(TagKey<T> tagKey) {
            return this.tags.contains(tagKey);
        }

        public boolean is(Predicate<ResourceKey<T>> predicate) {
            return predicate.test(this.key());
        }

        public boolean isValidInRegistry(Registry<T> registry) {
            return this.registry == registry;
        }

        public Either<ResourceKey<T>, T> unwrap() {
            return Either.left(this.key());
        }

        public Optional<ResourceKey<T>> unwrapKey() {
            return Optional.of(this.key());
        }

        public Kind kind() {
            return Holder.Kind.REFERENCE;
        }

        public boolean isBound() {
            return this.key != null && this.value != null;
        }

        void bind(ResourceKey<T> resourceKey, T object) {
            if (this.key != null && resourceKey != this.key) {
                throw new IllegalStateException("Can't change holder key: existing=" + this.key + ", new=" + resourceKey);
            } else if (this.type == Holder.Reference.Type.INTRUSIVE && this.value != object) {
                throw new IllegalStateException("Can't change holder " + resourceKey + " value: existing=" + this.value + ", new=" + object);
            } else {
                this.key = resourceKey;
                this.value = object;
            }
        }

        void bindTags(Collection<TagKey<T>> collection) {
            this.tags = Set.copyOf(collection);
        }

        public Stream<TagKey<T>> tags() {
            return this.tags.stream();
        }

        public String toString() {
            return "Reference{" + this.key + "=" + this.value + "}";
        }

        public boolean equals(Object object) {
            if (this == object) {
                return true;
            } else if (!(object instanceof Reference)) {
                return false;
            } else {
                Reference reference = (Reference)object;
                if (this.key != null && reference.key != null && this.value != null && reference.value != null) {
                    return this.registry.key().equals(reference.registry.key()) && this.type == reference.type && this.key.equals(reference.key) && this.value.equals(reference.value);
                } else {
                    return false;
                }
            }
        }

        public int hashCode() {
            return Objects.hash(new Object[]{this.registry.key(), this.type, this.key, this.value});
        }

        private static enum Type {
            STAND_ALONE,
            INTRUSIVE;
        }
    }

    public static enum Kind {
        REFERENCE,
        DIRECT;
    }
}

