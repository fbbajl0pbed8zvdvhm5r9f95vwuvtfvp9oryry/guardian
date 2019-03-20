package net.minecraft.unmapped;

import com.google.common.collect.Sets;
import java.util.Iterator;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import java.util.stream.Stream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class C_66061785 {
    private final Set<C_66061785.C_72446098> f_64661825 = Sets.newIdentityHashSet();
    private final C_34362112 f_68663674;
    private final Executor f_45794945;

    public C_66061785(C_34362112 c_34362112, Executor executor) {
        this.f_68663674 = c_34362112;
        this.f_45794945 = executor;
    }

    public C_66061785.C_72446098 m_12414349(C_34362112.C_38821694 c_38821694) {
        C_66061785.C_72446098 c_72446098 = new C_66061785.C_72446098();
        this.f_45794945.execute(() -> {
            C_15920857 c_15920857 = this.f_68663674.m_65352804(c_38821694);
            if (c_15920857 != null) {
                c_72446098.f_40488253 = c_15920857;
                this.f_64661825.add(c_72446098);
            }
        });
        return c_72446098;
    }

    public void m_36345955(Consumer<Stream<C_15920857>> consumer) {
        this.f_45794945.execute(() -> consumer.accept(this.f_64661825.stream().map(c_72446098 -> c_72446098.f_40488253).filter(Objects::nonNull)));
    }

    public void m_80237575() {
        this.f_45794945.execute(() -> {
            Iterator<C_66061785.C_72446098> iterator = this.f_64661825.iterator();

            while (iterator.hasNext()) {
                C_66061785.C_72446098 c_72446098 = iterator.next();
                c_72446098.f_40488253.m_80667427();
                if (c_72446098.f_40488253.m_12456477()) {
                    c_72446098.m_32221778();
                    iterator.remove();
                }
            }
        });
    }

    public void m_07266243() {
        this.f_64661825.forEach(C_66061785.C_72446098::m_32221778);
        this.f_64661825.clear();
    }

    @Environment(EnvType.CLIENT)
    public class C_72446098 {
        private C_15920857 f_40488253;
        private boolean f_14821963;

        public boolean m_07835889() {
            return this.f_14821963;
        }

        public void m_26853575(Consumer<C_15920857> consumer) {
            C_66061785.this.f_45794945.execute(() -> {
                if (this.f_40488253 != null) {
                    consumer.accept(this.f_40488253);
                }
            });
        }

        public void m_32221778() {
            this.f_14821963 = true;
            C_66061785.this.f_68663674.m_99753544(this.f_40488253);
            this.f_40488253 = null;
        }
    }
}

