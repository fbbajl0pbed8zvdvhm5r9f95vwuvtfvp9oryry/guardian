package net.minecraft.unmapped;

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
import net.minecraft.client.search.ReloadableIdSearchTree;
import net.minecraft.client.search.SuffixArray;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class C_4933903<T> extends ReloadableIdSearchTree<T> {
    protected SuffixArray<T> f_1734172 = new SuffixArray<>();
    private final Function<T, Stream<String>> f_5332935;

    public C_4933903(Function<T, Stream<String>> function, Function<T, Stream<Identifier>> function2) {
        super(function2);
        this.f_5332935 = function;
    }

    @Override
    public void reload() {
        this.f_1734172 = new SuffixArray<>();
        super.reload();
        this.f_1734172.generate();
    }

    @Override
    protected void index(T object) {
        super.index(object);
        this.f_5332935.apply(object).forEach(string -> this.f_1734172.add(object, string.toLowerCase(Locale.ROOT)));
    }

    @Override
    public List<T> search(String string) {
        int i = string.indexOf(58);
        if (i < 0) {
            return this.f_1734172.search(string);
        }

        List<T> list = this.tooltipTree.search(string.substring(0, i).trim());
        String string2 = string.substring(i + 1).trim();
        List<T> list2 = this.pathTree.search(string2);
        List<T> list3 = this.f_1734172.search(string2);
        return Lists.newArrayList(
            new ReloadableIdSearchTree.IntersectionIterator<>(
                list.iterator(), new C_4933903.C_1407395<>(list2.iterator(), list3.iterator(), this::m_5858326), this::m_5858326
            )
        );
    }

    @Environment(EnvType.CLIENT)
    static class C_1407395<T> extends AbstractIterator<T> {
        private final PeekingIterator<T> f_0357554;
        private final PeekingIterator<T> f_7925394;
        private final Comparator<T> f_6294475;

        public C_1407395(Iterator<T> iterator, Iterator<T> iterator2, Comparator<T> comparator) {
            this.f_0357554 = Iterators.peekingIterator(iterator);
            this.f_7925394 = Iterators.peekingIterator(iterator2);
            this.f_6294475 = comparator;
        }

        @Override
        protected T computeNext() {
            boolean bl = !this.f_0357554.hasNext();
            boolean bl2 = !this.f_7925394.hasNext();
            if (bl && bl2) {
                return this.endOfData();
            }

            if (bl) {
                return this.f_7925394.next();
            }

            if (bl2) {
                return this.f_0357554.next();
            }

            int i = this.f_6294475.compare(this.f_0357554.peek(), this.f_7925394.peek());
            if (i == 0) {
                this.f_7925394.next();
            }

            return i <= 0 ? this.f_0357554.next() : this.f_7925394.next();
        }
    }
}

