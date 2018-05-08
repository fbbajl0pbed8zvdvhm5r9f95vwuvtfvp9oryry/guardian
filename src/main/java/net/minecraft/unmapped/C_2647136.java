package net.minecraft.unmapped;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.IntFunction;
import javax.annotation.Nullable;
import net.minecraft.util.Utils;
import net.minecraft.util.datafix.optics.Optic;

public final class C_2647136 implements C_5898693 {
    private final String f_1895369;
    private final C_4932706 f_8595043;
    private final int f_8154207;
    private final Int2ObjectMap<C_9978253.C_5636018<?>> f_0108144 = new Int2ObjectOpenHashMap<>();
    private final int f_0497921;

    public C_2647136(String string, C_4932706 c_4932706) {
        this.f_1895369 = string;
        this.f_8595043 = c_4932706;
        this.f_8154207 = c_4932706.m_8476351();
        this.f_0497921 = Objects.hashCode(c_4932706);
    }

    public static <A, B> C_2344460<A, B> m_8616600(C_9475358<?> c_9475358, C_9475358<?> c_94753582, C_7869828<C_0991312<Object, A, B>> c_7869828) {
        return C_2344460.m_9013576((C_9475358<A>)c_9475358, (C_9475358<B>)c_94753582, c_7869828);
    }

    public <A> C_9978253.C_5636018<A> m_3298733(C_9475358<A> c_9475358, @Nullable C_2647136 c_2647136) {
        if (c_2647136 == null) {
            C_4932706 c_4932706 = c_9475358.m_0749758();
            if (Objects.equals(this.f_8595043, c_4932706)) {
                c_2647136 = this;
            } else {
                c_2647136 = new C_2647136("ruled " + this.f_1895369, c_4932706);
            }
        }

        C_9978253.C_5636018<A> c_5636018 = null;

        for (int i = 0; i < c_2647136.f_8154207; i++) {
            C_9978253.C_5636018<?> c_56360182 = c_2647136.apply(i);
            C_9475358<?> c_94753582 = c_56360182.m_2831821();
            if (c_9475358.m_4705506(c_94753582, true)) {
                c_5636018 = (C_9978253.C_5636018<A>)c_56360182;
                break;
            }
        }

        if (c_5636018 == null) {
            throw new IllegalStateException("Couldn't determine the new type properly");
        } else {
            return c_5636018;
        }
    }

    public String m_1090798() {
        return this.f_1895369;
    }

    public C_4932706 m_1420561() {
        return this.f_8595043;
    }

    public int m_6381535() {
        return this.f_8154207;
    }

    public IntFunction<C_6024409<?, ?>> m_8250864(C_2174296 c_2174296) {
        return i -> {
            C_6024409<?, ?> c_6024409 = c_2174296.m_9321479(i);
            return C_6024409.m_3473324(
                m_8616600(c_6024409.m_3758623().m_5056772(), c_6024409.m_3758623().m_5158306(), C_9972680.m_2623433(this.apply(i), c_6024409, c_2174296, i)),
                c_6024409.m_9722118()
            );
        };
    }

    public C_9978253.C_5636018<?> apply(int i) {
        if (i < 0) {
            throw new IndexOutOfBoundsException();
        } else {
            return this.f_0108144.computeIfAbsent(i, integer -> new C_9978253.C_5636018<>(this, integer, () -> this.f_8595043.m_7227092(this).apply(integer)));
        }
    }

    public <A, B> C_6158535<C_5119210<?, ?, A, B>, C_9475358.C_6975227> m_3150946(
        int i, C_9475358<A> c_9475358, C_9475358<B> c_94753582, C_9475358.C_4257505<A, B> c_4257505, boolean bl
    ) {
        return this.apply(i).m_2831821().m_2851062(c_9475358, c_94753582, c_4257505, false).m_3215832(c_5119210 -> {
            C_4932706 c_4932706 = c_5119210.m_4240683().m_0749758();
            ArrayList<C_4820199<A, B>> arrayList = new ArrayList<>();
            C_2647136 c_2647136 = new C_2647136(this.f_1895369, c_4932706);
            C_9978253.C_5636018<?> c_5636018 = this.apply(i);
            C_9978253.C_5636018<?> c_56360182 = c_2647136.apply(i);
            if (bl) {
                C_4820199<A, B> c_4820199 = ixx -> arrayList.get(0).apply(ixx);
                arrayList.add(this.f_8595043.m_8351830(c_4820199, c_9475358, c_94753582));
                C_5812354<A, B> c_5812354 = arrayList.get(0).apply(i);
                return C_6158535.m_2008699(this.m_5289502((C_9475358<A>)c_5636018, (C_9475358<A>)c_56360182, c_9475358, c_94753582, c_5812354));
            } else {
                return this.m_5785328(c_5636018, c_56360182, c_9475358, c_94753582, c_4257505);
            }
        });
    }

    private <S, T, A, B> C_5119210<S, T, A, B> m_5289502(
        C_9475358<S> c_9475358, C_9475358<T> c_94753582, C_9475358<A> c_94753583, C_9475358<B> c_94753584, C_5812354<A, B> c_5812354
    ) {
        return new C_5119210<>(c_5812354.m_2788362(), c_9475358, c_94753582, c_94753583, c_94753584, (Optic<?, S, T, A, B>)c_5812354.m_8946935());
    }

    private <S, T, A, B> C_6158535<C_5119210<?, ?, A, B>, C_9475358.C_6975227> m_5785328(
        C_9978253.C_5636018<S> c_5636018,
        C_9978253.C_5636018<T> c_56360182,
        C_9475358<A> c_9475358,
        C_9475358<B> c_94753582,
        C_9475358.C_4257505<A, B> c_4257505
    ) {
        return c_5636018.m_2831821()
            .m_2851062(c_9475358, c_94753582, c_4257505, false)
            .m_4062417(
                c_5119210 -> this.m_5289502(
                    c_5636018, c_56360182, c_5119210.m_2183758(), c_5119210.m_1702592(), new C_5812354<>(c_5119210.m_1043375(), c_5119210.m_6143692())
                )
            );
    }

    public Optional<C_6024409<?, ?>> m_4306813(int i, C_6383824 c_6383824, C_1141128 c_1141128) {
        C_9475358<?> c_9475358 = this.apply(i).m_2831821();
        C_6024409<?, ?> c_6024409 = Utils.m_3498235(c_9475358.m_6795985(c_6383824, c_1141128, false), C_6024409.m_9107684(c_9475358));
        C_9978253.C_5636018<?> c_5636018 = this.m_3298733(c_6024409.m_3758623().m_5158306(), null);
        C_2647136 c_2647136 = c_5636018.m_9652614();
        List<C_6024409<?, ?>> list = new ArrayList<>();
        boolean bl = false;

        for (int j = 0; j < this.f_8154207; j++) {
            C_9978253.C_5636018<?> c_56360182 = this.apply(j);
            C_9475358<?> c_94753582 = c_56360182.m_2831821();
            boolean bl2 = true;
            C_6024409<?, ?> c_60244092 = Utils.m_3498235(c_94753582.m_6795985(c_6383824, c_1141128, false), C_6024409.m_9107684(c_94753582));
            if (!Objects.equals(c_60244092.m_3758623().m_7649838(), C_9972680.m_9652410())) {
                bl2 = false;
            }

            C_9978253.C_5636018<?> c_56360183 = this.m_3298733(c_60244092.m_3758623().m_5158306(), c_2647136);
            boolean bl3 = this.m_2008571(list, c_56360182, c_6383824, c_1141128, bl2, c_60244092, c_56360183);
            bl = bl || !bl3;
        }

        if (!bl) {
            return Optional.empty();
        }

        C_2174296 c_2174296 = new C_4479128("everywhere", list);
        C_6024409<?, ?> c_60244093 = this.m_8250864(c_2174296).apply(i);
        return Optional.of(C_6024409.m_3473324(m_8616600(this.apply(i), c_5636018, c_60244093.m_3758623().m_7649838()), c_60244093.m_9722118()));
    }

    private <A, B> boolean m_2008571(
        List<C_6024409<?, ?>> list,
        C_9978253.C_5636018<A> c_5636018,
        C_6383824 c_6383824,
        C_1141128 c_1141128,
        boolean bl,
        C_6024409<?, ?> c_6024409,
        C_9978253.C_5636018<B> c_56360182
    ) {
        C_6024409<A, B> c_60244092 = C_6024409.m_3473324(c_56360182.m_3569448(), new BitSet()).m_2705785((C_6024409<A, B>)c_6024409);
        Optional<C_6024409<B, ?>> optional = c_6383824.m_7927086(c_60244092.m_3758623().m_5158306());
        if (optional.isPresent() && !Objects.equals(optional.get().m_3758623().m_7649838(), C_9972680.m_9652410())) {
            bl = false;
            c_6024409 = optional.get().m_2705785(c_60244092);
        }

        c_6024409 = C_6024409.m_3473324(c_6024409.m_3758623().m_2346234(c_1141128), c_6024409.m_9722118());
        list.add(c_6024409);
        return bl;
    }

    @Override
    public String toString() {
        return "Mu[" + this.f_1895369 + ", " + this.f_8154207 + ", " + this.f_8595043 + "]";
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof C_2647136)) {
            return false;
        }

        C_2647136 c_2647136 = (C_2647136)object;
        return Objects.equals(this.f_8595043, c_2647136.f_8595043);
    }

    @Override
    public int hashCode() {
        return this.f_0497921;
    }
}

