package net.minecraft.client.searchtree;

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
import net.minecraft.resources.ResourceLocation;

@Environment(EnvType.CLIENT)
public class ReloadableIdSearchTree<T> implements MutableSearchTree<T> {
    protected SuffixArray<T> namespaceTree = new SuffixArray<>();
    protected SuffixArray<T> pathTree = new SuffixArray<>();
    private final Function<T, Stream<ResourceLocation>> idGetter;
    private final List<T> contents = Lists.newArrayList();
    private final Object2IntMap<T> orderT = new Object2IntOpenHashMap<>();

    public ReloadableIdSearchTree(Function<T, Stream<ResourceLocation>> idGetter) {
        this.idGetter = idGetter;
    }

    /**
     * Recalculates the contents of this search tree, reapplying {@link #nameFunc} and {@link #idFunc}. Should be called whenever resources are reloaded (e.g. language changes).
     */
    @Override
    public void refresh() {
        this.namespaceTree = new SuffixArray<>();
        this.pathTree = new SuffixArray<>();

        for (T object : this.contents) {
            this.index(object);
        }

        this.namespaceTree.generate();
        this.pathTree.generate();
    }

    @Override
    public void add(T object) {
        this.orderT.put(object, this.contents.size());
        this.contents.add(object);
        this.index(object);
    }

    @Override
    public void clear() {
        this.contents.clear();
        this.orderT.clear();
    }

    /**
     * Directly puts the given item into {@link #byId} and {@link #byName}, applying {@link #nameFunc} and {@link idFunc}.
     */
    protected void index(T element) {
        this.idGetter.apply(element).forEach(resourceLocation -> {
            this.namespaceTree.add(element, resourceLocation.getNamespace().toLowerCase(Locale.ROOT));
            this.pathTree.add(element, resourceLocation.getPath().toLowerCase(Locale.ROOT));
        });
    }

    /**
     * Compares two elements. Returns {@code 1} if the first element has more entries, {@code 0} if they have the same number of entries, and {@code -1} if the second element has more enties.
     */
    protected int comparePosition(T object, T other) {
        return Integer.compare(this.orderT.getInt(object), this.orderT.getInt(other));
    }

    /**
     * Searches this search tree for the given text.
     * <p>
     * If the query does not contain a <code>:</code>, then only {@link #byName} is searched" if it does contain a colon, both {@link #byName} and {@link #byId} are searched and the results are merged using a {@link MergingIterator}.
     * @return A list of all matching items in this search tree.
     */
    @Override
    public List<T> search(String searchText) {
        int i = searchText.indexOf(58);
        if (i == -1) {
            return this.pathTree.search(searchText);
        }

        List<T> list = this.namespaceTree.search(searchText.substring(0, i).trim());
        String string = searchText.substring(i + 1).trim();
        List<T> list2 = this.pathTree.search(string);
        return Lists.newArrayList(new ReloadableIdSearchTree.IntersectionIterator<>(list.iterator(), list2.iterator(), this::comparePosition));
    }

    @Environment(EnvType.CLIENT)
    protected static class IntersectionIterator<T> extends AbstractIterator<T> {
        private final PeekingIterator<T> firstIterator;
        private final PeekingIterator<T> secondIterator;
        private final Comparator<T> orderT;

        public IntersectionIterator(Iterator<T> firstIterator, Iterator<T> secondIterator, Comparator<T> orderT) {
            this.firstIterator = Iterators.peekingIterator(firstIterator);
            this.secondIterator = Iterators.peekingIterator(secondIterator);
            this.orderT = orderT;
        }

        @Override
        protected T computeNext() {
            while (this.firstIterator.hasNext() && this.secondIterator.hasNext()) {
                int i = this.orderT.compare(this.firstIterator.peek(), this.secondIterator.peek());
                if (i == 0) {
                    this.secondIterator.next();
                    return this.firstIterator.next();
                }

                if (i < 0) {
                    this.firstIterator.next();
                } else {
                    this.secondIterator.next();
                }
            }

            return this.endOfData();
        }
    }
}

