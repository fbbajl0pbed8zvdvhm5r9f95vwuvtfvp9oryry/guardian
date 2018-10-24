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
public class C_22463526<T> extends ReloadableIdSearchTree<T> {
    protected SuffixArray<T> f_24651729 = new SuffixArray<>();
    private final Function<T, Stream<String>> f_14679588;

    public C_22463526(Function<T, Stream<String>> function, Function<T, Stream<Identifier>> function2) {
        super(function2);
        this.f_14679588 = function;
    }

    @Override
    public void reload() {
        this.f_24651729 = new SuffixArray<>();
        super.reload();
        this.f_24651729.generate();
    }

    @Override
    protected void index(T object) {
        super.index(object);
        this.f_14679588.apply(object).forEach(string -> this.f_24651729.add(object, string.toLowerCase(Locale.ROOT)));
    }

    @Override
    public List<T> search(String string) {
        int i = string.indexOf(58);
        if (i < 0) {
            return this.f_24651729.search(string);
        }

        List<T> list = this.tooltipTree.search(string.substring(0, i).trim());
        String string2 = string.substring(i + 1).trim();
        List<T> list2 = this.pathTree.search(string2);
        List<T> list3 = this.f_24651729.search(string2);
        return Lists.newArrayList(
            new ReloadableIdSearchTree.IntersectionIterator<>(
                list.iterator(), new C_22463526.C_13640794<>(list2.iterator(), list3.iterator(), this::m_90728057), this::m_90728057
            )
        );
    }

    @Environment(EnvType.CLIENT)
    static class C_13640794<T> extends AbstractIterator<T> {
        private final PeekingIterator<T> f_40875960;
        private final PeekingIterator<T> f_80027749;
        private final Comparator<T> f_65660197;

        public C_13640794(Iterator<T> iterator, Iterator<T> iterator2, Comparator<T> comparator) {
            this.f_40875960 = Iterators.peekingIterator(iterator);
            this.f_80027749 = Iterators.peekingIterator(iterator2);
            this.f_65660197 = comparator;
        }

        @Override
        protected T computeNext() {
            boolean bl = !this.f_40875960.hasNext();
            boolean bl2 = !this.f_80027749.hasNext();
            if (bl && bl2) {
                return this.endOfData();
            }

            if (bl) {
                return this.f_80027749.next();
            }

            if (bl2) {
                return this.f_40875960.next();
            }

            int i = this.f_65660197.compare(this.f_40875960.peek(), this.f_80027749.peek());
            if (i == 0) {
                this.f_80027749.next();
            }

            return i <= 0 ? this.f_40875960.next() : this.f_80027749.next();
        }
    }
}

