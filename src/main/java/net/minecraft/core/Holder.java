package net.minecraft.core;

import com.mojang.datafixers.util.Either;
import java.util.Collection;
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

    boolean canSerializeIn(HolderOwner<T> var1);

    static <T> Holder<T> direct(T object) {
        return new Direct(object);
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

        public boolean canSerializeIn(HolderOwner<T> holderOwner) {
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
        private final HolderOwner<T> owner;
        private Set<TagKey<T>> tags = Set.of();
        private final Type type;
        @Nullable
        private ResourceKey<T> key;
        @Nullable
        private T value;

        private Reference(Type type, HolderOwner<T> holderOwner, @Nullable ResourceKey<T> resourceKey, @Nullable T object) {
            this.owner = holderOwner;
            this.type = type;
            this.key = resourceKey;
            this.value = object;
        }

        public static <T> Reference<T> createStandAlone(HolderOwner<T> holderOwner, ResourceKey<T> resourceKey) {
            return new Reference(Holder.Reference.Type.STAND_ALONE, holderOwner, resourceKey, (Object)null);
        }

        /** @deprecated */
        @Deprecated
        public static <T> Reference<T> createIntrusive(HolderOwner<T> holderOwner, @Nullable T object) {
            return new Reference(Holder.Reference.Type.INTRUSIVE, holderOwner, (ResourceKey)null, object);
        }

        public ResourceKey<T> key() {
            if (this.key == null) {
                throw new IllegalStateException("Trying to access unbound value '" + this.value + "' from registry " + this.owner);
            } else {
                return this.key;
            }
        }

        public T value() {
            if (this.value == null) {
                throw new IllegalStateException("Trying to access unbound value '" + this.key + "' from registry " + this.owner);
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

        public boolean canSerializeIn(HolderOwner<T> holderOwner) {
            return this.owner.canSerializeIn(holderOwner);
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

        void bindKey(ResourceKey<T> resourceKey) {
            if (this.key != null && resourceKey != this.key) {
                throw new IllegalStateException("Can't change holder key: existing=" + this.key + ", new=" + resourceKey);
            } else {
                this.key = resourceKey;
            }
        }

        void bindValue(T object) {
            if (this.type == Holder.Reference.Type.INTRUSIVE && this.value != object) {
                throw new IllegalStateException("Can't change holder " + this.key + " value: existing=" + this.value + ", new=" + object);
            } else {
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

