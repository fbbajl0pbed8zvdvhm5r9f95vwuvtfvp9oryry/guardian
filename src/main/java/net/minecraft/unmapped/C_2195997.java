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
public class C_2195997 {
    private final Set<C_2195997.C_9411054> f_8795599 = Sets.newIdentityHashSet();
    private final C_3574257 f_9355010;
    private final Executor f_8830275;

    public C_2195997(C_3574257 c_3574257, Executor executor) {
        this.f_9355010 = c_3574257;
        this.f_8830275 = executor;
    }

    public C_2195997.C_9411054 m_5497557(C_3574257.C_5005995 c_5005995) {
        C_2195997.C_9411054 c_9411054 = new C_2195997.C_9411054();
        this.f_8830275.execute(() -> {
            C_8913799 c_8913799 = this.f_9355010.m_5592619(c_5005995);
            if (c_8913799 != null) {
                c_9411054.f_0686839 = c_8913799;
                this.f_8795599.add(c_9411054);
            }
        });
        return c_9411054;
    }

    public void m_5003928(Consumer<Stream<C_8913799>> consumer) {
        this.f_8830275.execute(() -> consumer.accept(this.f_8795599.stream().map(c_9411054 -> c_9411054.f_0686839).filter(Objects::nonNull)));
    }

    public void m_2840645() {
        this.f_8830275.execute(() -> {
            Iterator<C_2195997.C_9411054> iterator = this.f_8795599.iterator();

            while (iterator.hasNext()) {
                C_2195997.C_9411054 c_9411054 = iterator.next();
                c_9411054.f_0686839.m_3988173();
                if (c_9411054.f_0686839.m_1978596()) {
                    c_9411054.m_3979577();
                    iterator.remove();
                }
            }
        });
    }

    public void m_6907796() {
        this.f_8795599.forEach(C_2195997.C_9411054::m_3979577);
        this.f_8795599.clear();
    }

    @Environment(EnvType.CLIENT)
    public class C_9411054 {
        private C_8913799 f_0686839;
        private boolean f_8061388;

        public boolean m_6222322() {
            return this.f_8061388;
        }

        public void m_1331993(Consumer<C_8913799> consumer) {
            C_2195997.this.f_8830275.execute(() -> {
                if (this.f_0686839 != null) {
                    consumer.accept(this.f_0686839);
                }
            });
        }

        public void m_3979577() {
            this.f_8061388 = true;
            C_2195997.this.f_9355010.m_4112156(this.f_0686839);
            this.f_0686839 = null;
        }
    }
}

