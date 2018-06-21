package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.google.common.reflect.TypeToken;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.util.Utils;
import net.minecraft.util.datafix.optics.Forget;
import net.minecraft.util.datafix.optics.ForgetOpt;
import net.minecraft.util.datafix.optics.Optics;
import net.minecraft.util.datafix.optics.ReForgetC;
import net.minecraft.util.datafix.optics.Traversal;
import net.minecraft.util.datafix.optics.profunctors.TraversalP;

public final class C_2062529<A> {
    protected final C_9475358<A> f_8939958;
    protected final C_8785082<?> f_0814765;
    protected final A f_2584072;

    public C_2062529(C_9475358<A> c_9475358, C_8785082<?> c_8785082, A object) {
        this.f_8939958 = c_9475358;
        this.f_0814765 = c_8785082;
        this.f_2584072 = object;
    }

    @Override
    public String toString() {
        return "Typed[" + this.f_2584072 + "]";
    }

    public <FT> FT m_9099615(C_4742812<FT> c_4742812) {
        return Forget.unbox(
                c_4742812.m_2921832(this.f_8939958, false)
                    .m_6870341()
                    .m_2245045(new TypeToken<Forget.Instance.Mu<FT>>() {}, new Forget.Instance(), Optics.m_0831297(Function.identity()))
            )
            .run(this.f_2584072);
    }

    public <FT> C_2062529<FT> m_9870675(C_4742812<FT> c_4742812) {
        C_5119210<A, ?, FT, FT> c_5119210 = c_4742812.m_2921832(this.f_8939958, false).m_6870341();
        return new C_2062529<>(
            c_5119210.m_2183758(),
            this.f_0814765,
            Forget.unbox(c_5119210.m_2245045(new TypeToken<Forget.Instance.Mu<FT>>() {}, new Forget.Instance(), Optics.m_0831297(Function.identity())))
                .run(this.f_2584072)
        );
    }

    public <FT> Optional<FT> m_3064709(C_4742812<FT> c_4742812) {
        C_5119210<A, ?, FT, FT> c_5119210 = c_4742812.m_2921832(this.f_8939958, false).m_6870341();
        return ForgetOpt.unbox(c_5119210.m_2245045(new TypeToken<ForgetOpt.Instance.Mu<FT>>() {}, new ForgetOpt.Instance(), Optics.m_9935521(Optional::of)))
            .run(this.f_2584072);
    }

    public <FT> FT m_9891260(C_4742812<FT> c_4742812) {
        return Utils.<FT>m_6928282(this.m_3064709(c_4742812), () -> c_4742812.m_3528141().m_3233261(this.f_0814765))
            .orElseThrow(() -> new IllegalStateException("Could not create default value for type: " + c_4742812.m_3528141()));
    }

    public <FT> Optional<C_2062529<FT>> m_9067389(C_4742812<FT> c_4742812) {
        C_5119210<A, ?, FT, FT> c_5119210 = c_4742812.m_2921832(this.f_8939958, false).m_6870341();
        return ForgetOpt.unbox(c_5119210.m_2245045(new TypeToken<ForgetOpt.Instance.Mu<FT>>() {}, new ForgetOpt.Instance(), Optics.m_9935521(Optional::of)))
            .run(this.f_2584072)
            .map(object -> new C_2062529<>(c_5119210.m_2183758(), this.f_0814765, (FT)object));
    }

    public <FT> C_2062529<FT> m_2355268(C_4742812<FT> c_4742812) {
        return Utils.<C_2062529<FT>>m_6928282(this.m_9067389(c_4742812), () -> c_4742812.m_3528141().m_2938451(this.f_0814765))
            .orElseThrow(() -> new IllegalStateException("Could not create default value for type: " + c_4742812.m_3528141()));
    }

    public <FT> C_2062529<?> m_1112527(C_4742812<FT> c_4742812, FT object) {
        return this.m_2792316(c_4742812, new C_2062529<>(c_4742812.m_3528141(), this.f_0814765, object));
    }

    public <FT, FR> C_2062529<?> m_2178435(C_4742812<FT> c_4742812, C_9475358<FR> c_9475358, FR object) {
        return this.m_2792316(c_4742812, new C_2062529<>(c_9475358, this.f_0814765, object));
    }

    public <FT, FR> C_2062529<?> m_2792316(C_4742812<FT> c_4742812, C_2062529<FR> c_2062529) {
        C_5119210<A, ?, FT, FR> c_5119210 = c_4742812.m_3696590(this.f_8939958, c_2062529.f_8939958, false).m_6870341();
        return this.m_2519588(c_5119210, c_2062529);
    }

    private <B, FT, FR> C_2062529<B> m_2519588(C_5119210<A, B, FT, FR> c_5119210, C_2062529<FR> c_2062529) {
        B object = (B)ReForgetC.<FR, A, B>m_4471705(
                c_5119210.m_2245045(
                    new TypeToken<ReForgetC.Instance.C_1350021<FR>>() {},
                    new ReForgetC.Instance(),
                    Optics.m_9691286("set", C_6158535.m_2008699(Function.identity()))
                )
            )
            .m_4371984(this.f_2584072, c_2062529.f_2584072);
        return new C_2062529<>(c_5119210.m_4240683(), this.f_0814765, object);
    }

    public <FT> C_2062529<?> m_4467880(C_4742812<FT> c_4742812, Function<C_2062529<?>, C_2062529<?>> function) {
        return this.m_3081775(c_4742812, c_4742812.m_3528141(), function);
    }

    public <FT, FR> C_2062529<?> m_3081775(C_4742812<FT> c_4742812, C_9475358<FR> c_9475358, Function<C_2062529<?>, C_2062529<?>> function) {
        C_5119210<A, ?, FT, FR> c_5119210 = c_4742812.m_3696590(this.f_8939958, c_9475358, false).m_6870341();
        return this.m_4588652(c_5119210, object -> {
            C_2062529<?> c_2062529 = function.apply(new C_2062529<>(c_4742812.m_3528141(), this.f_0814765, object));
            return c_5119210.m_1702592().m_5168118(c_2062529).orElseThrow(() -> new IllegalArgumentException("Function didn't update to the expected type"));
        });
    }

    public <FT> C_2062529<?> m_9613191(C_4742812<FT> c_4742812, Function<FT, FT> function) {
        return this.m_5404462(c_4742812, c_4742812.m_3528141(), function);
    }

    public <FT, FR> C_2062529<?> m_5404462(C_4742812<FT> c_4742812, C_9475358<FR> c_9475358, Function<FT, FR> function) {
        C_5119210<A, ?, FT, FR> c_5119210 = c_4742812.m_3696590(this.f_8939958, c_9475358, false).m_6870341();
        return this.m_4588652(c_5119210, function);
    }

    private <B, FT, FR> C_2062529<B> m_4588652(C_5119210<A, B, FT, FR> c_5119210, Function<FT, FR> function) {
        Traversal<A, B, FT, FR> traversal = Optics.m_2863695(c_5119210.m_3990808(TraversalP.Mu.f_4082553).orElseThrow(IllegalArgumentException::new));
        B object = C_4343832.m_1011137(
            traversal.<Object>m_8712408(C_4343832.C_9813972.f_1966991, objectx -> C_4343832.m_2901792(function.apply((FT)objectx))).apply(this.f_2584072)
        );
        return new C_2062529<>(c_5119210.m_4240683(), this.f_0814765, object);
    }

    public <FT> List<C_2062529<FT>> m_1932826(C_4742812<FT> c_4742812) {
        C_5119210<A, ?, FT, ?> c_5119210 = c_4742812.m_3696590(this.f_8939958, c_4742812.m_3528141(), false).m_6870341();
        return this.m_3187121(c_5119210)
            .stream()
            .map(object -> new C_2062529<>(c_4742812.m_3528141(), this.f_0814765, (FT)object))
            .collect(Collectors.toList());
    }

    public <FT> List<FT> m_3187121(C_5119210<A, ?, FT, ?> c_5119210) {
        Traversal<A, ?, FT, ?> traversal = Optics.m_2863695(c_5119210.m_3990808(TraversalP.Mu.f_4082553).orElseThrow(IllegalArgumentException::new));
        return C_9476304.m_8211560(
            traversal.<Object<List<FT>>>m_8712408(new C_9476304.C_4315509<>(C_9826601.m_6362744()), object -> C_9476304.m_3706052(ImmutableList.of(object)))
                .apply(this.f_2584072)
        );
    }

    public C_9475358<A> m_0644306() {
        return this.f_8939958;
    }

    public C_8785082<?> m_1031470() {
        return this.f_0814765;
    }

    public A m_1371192() {
        return this.f_2584072;
    }

    public C_8215692<?> m_0909115() {
        return this.f_8939958.m_0215002(this.f_0814765, this.f_2584072);
    }
}

