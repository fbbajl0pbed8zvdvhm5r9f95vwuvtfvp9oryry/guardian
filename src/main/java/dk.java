import com.google.common.base.Predicates;
import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import gnu.trove.map.hash.TIntIntHashMap;
import java.util.Iterator;
import java.util.List;

public class dk implements dj {
    private TIntIntHashMap a = new TIntIntHashMap(256, 0.5F, -1, -1);
    private List b = Lists.newArrayList();

    public void a(Object var1, int var2) {
        this.a.put(System.identityHashCode(var1), var2);

        while (this.b.size() <= var2) {
            this.b.add(null);
        }

        this.b.set(var2, var1);
    }

    public int b(Object var1) {
        return this.a.get(System.identityHashCode(var1));
    }

    public Object a(int var1) {
        return var1 >= 0 && var1 < this.b.size() ? this.b.get(var1) : null;
    }

    @Override
    public Iterator iterator() {
        return Iterators.filter(this.b.iterator(), Predicates.notNull());
    }
}

