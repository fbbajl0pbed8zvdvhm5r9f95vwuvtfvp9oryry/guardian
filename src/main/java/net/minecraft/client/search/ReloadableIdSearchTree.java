package net.minecraft.client.search;

import com.google.common.collect.AbstractIterator;
import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import com.google.common.collect.PeekingIterator;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.stream.Stream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_46916402;

@Environment(EnvType.CLIENT)
public class ReloadableIdSearchTree<T> implements C_46916402<T> {
    protected SuffixArray<T> tooltipTree = new SuffixArray<>();
    protected SuffixArray<T> pathTree = new SuffixArray<>();
    private final Function<T, Stream<Identifier>> valueToTooltips;
    private final List<T> contents = Lists.newArrayList();
    private final Object2IntMap<T> ordered = new Object2IntOpenHashMap<>();

    public ReloadableIdSearchTree(Function<T, Stream<Identifier>> function) {
        this.valueToTooltips = function;
    }

    @Override
    public void reload() {
        this.tooltipTree = new SuffixArray<>();
        this.pathTree = new SuffixArray<>();

        for (T object : this.contents) {
            this.index(object);
        }

        this.tooltipTree.generate();
        this.pathTree.generate();
    }

    @Override
    public void add(T object) {
        this.ordered.put(object, this.contents.size());
        this.contents.add(object);
        this.index(object);
    }

    @Override
    public void clear() {
        this.contents.clear();
        this.ordered.clear();
    }

    protected void index(T object) {
        this.valueToTooltips.apply(object).forEach(identifier -> {
            this.tooltipTree.add(object, identifier.getNamespace().toLowerCase(Locale.ROOT));
            this.pathTree.add(object, identifier.getPath().toLowerCase(Locale.ROOT));
        });
    }

    protected int m_90728057(T object, T object2) {
        return Integer.compare(this.ordered.getInt(object), this.ordered.getInt(object2));
    }

    @Override
    public List<T> search(String string) {
        int i = string.indexOf(58);
        if (i == -1) {
            return this.pathTree.search(string);
        }

        List<T> list = this.tooltipTree.search(string.substring(0, i).trim());
        String string2 = string.substring(i + 1).trim();
        List<T> list2 = this.pathTree.search(string2);
        return Lists.newArrayList(new ReloadableIdSearchTree.IntersectionIterator<>(list.iterator(), list2.iterator(), this::m_90728057));
    }

    @Environment(EnvType.CLIENT)
    public static class IntersectionIterator<T> extends AbstractIterator<T> {
        private final PeekingIterator<T> first;
        private final PeekingIterator<T> second;
        private final Comparator<T> f_13347028;

        public IntersectionIterator(Iterator<T> iterator, Iterator<T> iterator2, Comparator<T> comparator) {
            this.first = Iterators.peekingIterator(iterator);
            this.second = Iterators.peekingIterator(iterator2);
            this.f_13347028 = comparator;
        }

        @Override
        protected T computeNext() {
            while (this.first.hasNext() && this.second.hasNext()) {
                int i = this.f_13347028.compare(this.first.peek(), this.second.peek());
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
}

