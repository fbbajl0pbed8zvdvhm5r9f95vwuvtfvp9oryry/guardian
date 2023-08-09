package net.minecraft.core;

import com.mojang.datafixers.util.Either;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.Spliterator;
import java.util.function.Function;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import org.jetbrains.annotations.VisibleForTesting;

public interface HolderSet<T> extends Iterable<Holder<T>> {
    Stream<Holder<T>> stream();

    int size();

    Either<TagKey<T>, List<Holder<T>>> unwrap();

    Optional<Holder<T>> getRandomElement(RandomSource var1);

    Holder<T> get(int var1);

    boolean contains(Holder<T> var1);

    boolean canSerializeIn(HolderOwner<T> var1);

    Optional<TagKey<T>> unwrapKey();

    /** @deprecated */
    @Deprecated
    @VisibleForTesting
    static <T> Named<T> emptyNamed(HolderOwner<T> holderOwner, TagKey<T> tagKey) {
        return new Named(holderOwner, tagKey);
    }

    @SafeVarargs
    static <T> Direct<T> direct(Holder<T>... holders) {
        return new Direct(List.of(holders));
    }

    static <T> Direct<T> direct(List<? extends Holder<T>> list) {
        return new Direct(List.copyOf(list));
    }

    @SafeVarargs
    static <E, T> Direct<T> direct(Function<E, Holder<T>> function, E... objects) {
        return direct(Stream.of(objects).map(function).toList());
    }

    static <E, T> Direct<T> direct(Function<E, Holder<T>> function, Collection<E> collection) {
        return direct(collection.stream().map(function).toList());
    }

    public static class Named<T> extends ListBacked<T> {
        private final HolderOwner<T> owner;
        private final TagKey<T> key;
        private List<Holder<T>> contents = List.of();

        Named(HolderOwner<T> holderOwner, TagKey<T> tagKey) {
            this.owner = holderOwner;
            this.key = tagKey;
        }

        void bind(List<Holder<T>> list) {
            this.contents = List.copyOf(list);
        }

        public TagKey<T> key() {
            return this.key;
        }

        protected List<Holder<T>> contents() {
            return this.contents;
        }

        public Either<TagKey<T>, List<Holder<T>>> unwrap() {
            return Either.left(this.key);
        }

        public Optional<TagKey<T>> unwrapKey() {
            return Optional.of(this.key);
        }

        public boolean contains(Holder<T> holder) {
            return holder.is(this.key);
        }

        public String toString() {
            return "NamedSet(" + this.key + ")[" + this.contents + "]";
        }

        public boolean canSerializeIn(HolderOwner<T> holderOwner) {
            return this.owner.canSerializeIn(holderOwner);
        }
    }

    public static class Direct<T> extends ListBacked<T> {
        private final List<Holder<T>> contents;
        @Nullable
        private Set<Holder<T>> contentsSet;

        Direct(List<Holder<T>> list) {
            this.contents = list;
        }

        protected List<Holder<T>> contents() {
            return this.contents;
        }

        public Either<TagKey<T>, List<Holder<T>>> unwrap() {
            return Either.right(this.contents);
        }

        public Optional<TagKey<T>> unwrapKey() {
            return Optional.empty();
        }

        public boolean contains(Holder<T> holder) {
            if (this.contentsSet == null) {
                this.contentsSet = Set.copyOf(this.contents);
            }

            return this.contentsSet.contains(holder);
        }

        public String toString() {
            return "DirectSet[" + this.contents + "]";
        }
    }

    public abstract static class ListBacked<T> implements HolderSet<T> {
        protected abstract List<Holder<T>> contents();

        public int size() {
            return this.contents().size();
        }

        public Spliterator<Holder<T>> spliterator() {
            return this.contents().spliterator();
        }

        public Iterator<Holder<T>> iterator() {
            return this.contents().iterator();
        }

        public Stream<Holder<T>> stream() {
            return this.contents().stream();
        }

        public Optional<Holder<T>> getRandomElement(RandomSource randomSource) {
            return Util.getRandomSafe(this.contents(), randomSource);
        }

        public Holder<T> get(int i) {
            return (Holder)this.contents().get(i);
        }

        public boolean canSerializeIn(HolderOwner<T> holderOwner) {
            return true;
        }
    }
}

