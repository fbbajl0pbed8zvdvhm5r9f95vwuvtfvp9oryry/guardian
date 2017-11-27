package net.minecraft.client.search;

import com.google.common.collect.AbstractIterator;
import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import com.google.common.collect.PeekingIterator;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class ReloadableIdSearchTree<T> implements SearchTree<T> {
    protected SuffixArray<T> tooltipTree = new SuffixArray<>();
    protected SuffixArray<T> namespaceTree = new SuffixArray<>();
    protected SuffixArray<T> pathTree = new SuffixArray<>();
    private final Function<T, Iterable<String>> valueToTooltips;
    private final Function<T, Iterable<Identifier>> valueToIds;
    private final List<T> contents = Lists.newArrayList();
    private final Object2IntMap<T> ordered = new Object2IntOpenHashMap<>();

    public ReloadableIdSearchTree(Function<T, Iterable<String>> function, Function<T, Iterable<Identifier>> function2) {
        this.valueToTooltips = function;
        this.valueToIds = function2;
    }

    public void reload() {
        this.tooltipTree = new SuffixArray<>();
        this.namespaceTree = new SuffixArray<>();
        this.pathTree = new SuffixArray<>();

        for (T object : this.contents) {
            this.index(object);
        }

        this.tooltipTree.generate();
        this.namespaceTree.generate();
        this.pathTree.generate();
    }

    public void add(T object) {
        this.ordered.put(object, this.contents.size());
        this.contents.add(object);
        this.index(object);
    }

    public void clear() {
        this.contents.clear();
        this.ordered.clear();
    }

    private void index(T object) {
        this.valueToIds.apply(object).forEach(identifier -> {
            this.namespaceTree.add(object, identifier.getNamespace().toLowerCase(Locale.ROOT));
            this.pathTree.add(object, identifier.getPath().toLowerCase(Locale.ROOT));
        });
        this.valueToTooltips.apply(object).forEach(string -> this.tooltipTree.add(object, string.toLowerCase(Locale.ROOT)));
    }

    @Override
    public List<T> search(String string) {
        int i = string.indexOf(58);
        if (i < 0) {
            return this.tooltipTree.search(string);
        }

        List<T> list = this.namespaceTree.search(string.substring(0, i).trim());
        String string2 = string.substring(i + 1, string.length()).trim();
        List<T> list2 = this.pathTree.search(string2);
        List<T> list3 = this.tooltipTree.search(string2);
        return Lists.newArrayList(
            new ReloadableIdSearchTree.IntersectionIterator<>(
                list.iterator(), new ReloadableIdSearchTree.PositionIterator<>(list2.iterator(), list3.iterator(), this.ordered), this.ordered
            )
        );
    }

    @Environment(EnvType.CLIENT)
    static class IntersectionIterator<T> extends AbstractIterator<T> {
        private final PeekingIterator<T> first;
        private final PeekingIterator<T> second;
        private final Object2IntMap<T> ordered;

        public IntersectionIterator(Iterator<T> iterator, Iterator<T> iterator2, Object2IntMap<T> object2IntMap) {
            this.first = Iterators.peekingIterator(iterator);
            this.second = Iterators.peekingIterator(iterator2);
            this.ordered = object2IntMap;
        }

        @Override
        protected T computeNext() {
            while (this.first.hasNext() && this.second.hasNext()) {
                int i = Integer.compare(this.ordered.getInt(this.first.peek()), this.ordered.getInt(this.second.peek()));
                if (i == 0) {
                    this.second.next();
                    return this.first.next();
                }

                if (i < 0) {
                    this.first.next();
                } else {
                    this.second.next();
                }
            }

            return this.endOfData();
        }
    }

    @Environment(EnvType.CLIENT)
    static class PositionIterator<T> extends AbstractIterator<T> {
        private final PeekingIterator<T> first;
        private final PeekingIterator<T> second;
        private final Object2IntMap<T> ordered;

        public PositionIterator(Iterator<T> iterator, Iterator<T> iterator2, Object2IntMap<T> object2IntMap) {
            this.first = Iterators.peekingIterator(iterator);
            this.second = Iterators.peekingIterator(iterator2);
            this.ordered = object2IntMap;
        }

        @Override
        protected T computeNext() {
            boolean bl = !this.first.hasNext();
            boolean bl2 = !this.second.hasNext();
            if (bl && bl2) {
                return this.endOfData();
            }

            if (bl) {
                return this.second.next();
            }

            if (bl2) {
                return this.first.next();
            }

            int i = Integer.compare(this.ordered.getInt(this.first.peek()), this.ordered.getInt(this.second.peek()));
            if (i == 0) {
                this.second.next();
            }

            return i <= 0 ? this.first.next() : this.second.next();
        }
    }
}

