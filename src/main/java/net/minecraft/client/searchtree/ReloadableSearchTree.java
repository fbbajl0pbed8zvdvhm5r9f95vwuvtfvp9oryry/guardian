package net.minecraft.client.searchtree;

import com.google.common.collect.AbstractIterator;
import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import com.google.common.collect.PeekingIterator;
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
public class ReloadableSearchTree<T> extends ReloadableIdSearchTree<T> {
    protected SuffixArray<T> tree = new SuffixArray<>();
    private final Function<T, Stream<String>> filler;

    public ReloadableSearchTree(Function<T, Stream<String>> filler, Function<T, Stream<ResourceLocation>> idGetter) {
        super(idGetter);
        this.filler = filler;
    }

    /**
     * Recalculates the contents of this search tree, reapplying {@link #nameFunc} and {@link #idFunc}. Should be called whenever resources are reloaded (e.g. language changes).
     */
    @Override
    public void refresh() {
        this.tree = new SuffixArray<>();
        super.refresh();
        this.tree.generate();
    }

    /**
     * Directly puts the given item into {@link #byId} and {@link #byName}, applying {@link #nameFunc} and {@link idFunc}.
     */
    @Override
    protected void index(T element) {
        super.index(element);
        this.filler.apply(element).forEach(filler -> this.tree.add(element, filler.toLowerCase(Locale.ROOT)));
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
        if (i < 0) {
            return this.tree.search(searchText);
        }

        List<T> list = this.namespaceTree.search(searchText.substring(0, i).trim());
        String string = searchText.substring(i + 1).trim();
        List<T> list2 = this.pathTree.search(string);
        List<T> list3 = this.tree.search(string);
        return Lists.newArrayList(
            new ReloadableIdSearchTree.IntersectionIterator<>(
                list.iterator(),
                new ReloadableSearchTree.MergingUniqueIterator<>(list2.iterator(), list3.iterator(), this::comparePosition),
                this::comparePosition
            )
        );
    }

    @Environment(EnvType.CLIENT)
    static class MergingUniqueIterator<T> extends AbstractIterator<T> {
        private final PeekingIterator<T> firstIterator;
        private final PeekingIterator<T> secondIterator;
        private final Comparator<T> orderT;

        public MergingUniqueIterator(Iterator<T> firstIterator, Iterator<T> secondIterator, Comparator<T> orderT) {
            this.firstIterator = Iterators.peekingIterator(firstIterator);
            this.secondIterator = Iterators.peekingIterator(secondIterator);
            this.orderT = orderT;
        }

        @Override
        protected T computeNext() {
            boolean bl = !this.firstIterator.hasNext();
            boolean bl2 = !this.secondIterator.hasNext();
            if (bl && bl2) {
                return this.endOfData();
            }

            if (bl) {
                return this.secondIterator.next();
            }

            if (bl2) {
                return this.firstIterator.next();
            }

            int i = this.orderT.compare(this.firstIterator.peek(), this.secondIterator.peek());
            if (i == 0) {
                this.secondIterator.next();
            }

            return i <= 0 ? this.firstIterator.next() : this.secondIterator.next();
        }
    }
}

