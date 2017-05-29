package net.minecraft.client.search;

import com.google.common.collect.AbstractIterator;
import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class ReloadableIdSearchTree<T> implements SearchTree<T> {
    protected SuffixArray<T> tooltipTree = new SuffixArray<>();
    protected SuffixArray<T> idTree = new SuffixArray<>();
    private final Function<T, Iterable<String>> valueToTooltips;
    private final Function<T, Iterable<Identifier>> valueToIds;
    private final List<T> contents = Lists.newArrayList();
    private Object2IntMap<T> ordered = new Object2IntOpenHashMap<>();

    public ReloadableIdSearchTree(Function<T, Iterable<String>> function, Function<T, Iterable<Identifier>> function2) {
        this.valueToTooltips = function;
        this.valueToIds = function2;
    }

    public void reload() {
        this.tooltipTree = new SuffixArray<>();
        this.idTree = new SuffixArray<>();

        for (T object : this.contents) {
            this.index(object);
        }

        this.tooltipTree.generate();
        this.idTree.generate();
    }

    public void add(T object) {
        this.ordered.put(object, this.contents.size());
        this.contents.add(object);
        this.index(object);
    }

    private void index(T object) {
        this.valueToIds.apply(object).forEach(identifier -> this.idTree.add(object, identifier.toString().toLowerCase(Locale.ROOT)));
        this.valueToTooltips.apply(object).forEach(string -> this.tooltipTree.add(object, string.toLowerCase(Locale.ROOT)));
    }

    @Override
    public List<T> search(String string) {
        List<T> list = this.tooltipTree.search(string);
        if (string.indexOf(58) < 0) {
            return list;
        }

        List<T> list2 = this.idTree.search(string);
        return list2.isEmpty() ? list : Lists.newArrayList(new ReloadableIdSearchTree.Iterator<>(list.iterator(), list2.iterator(), this.ordered));
    }

    @Environment(EnvType.CLIENT)
    static class Iterator<T> extends AbstractIterator<T> {
        private final java.util.Iterator<T> first;
        private final java.util.Iterator<T> second;
        private final Object2IntMap<T> ordered;
        private T firstNext;
        private T secondNext;

        public Iterator(java.util.Iterator<T> iterator, java.util.Iterator<T> iterator2, Object2IntMap<T> object2IntMap) {
            this.first = iterator;
            this.second = iterator2;
            this.ordered = object2IntMap;
            this.firstNext = iterator.hasNext() ? iterator.next() : null;
            this.secondNext = iterator2.hasNext() ? iterator2.next() : null;
        }

        @Override
        protected T computeNext() {
            if (this.firstNext == null && this.secondNext == null) {
                return this.endOfData();
            }

            int i;
            if (this.firstNext == this.secondNext) {
                i = 0;
            } else if (this.firstNext == null) {
                i = 1;
            } else if (this.secondNext == null) {
                i = -1;
            } else {
                i = Integer.compare(this.ordered.getInt(this.firstNext), this.ordered.getInt(this.secondNext));
            }

            T object = i <= 0 ? this.firstNext : this.secondNext;
            if (i <= 0) {
                this.firstNext = this.first.hasNext() ? this.first.next() : null;
            }

            if (i >= 0) {
                this.secondNext = this.second.hasNext() ? this.second.next() : null;
            }

            return object;
        }
    }
}

