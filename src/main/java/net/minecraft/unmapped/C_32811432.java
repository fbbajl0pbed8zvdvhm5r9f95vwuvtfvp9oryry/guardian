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

public final class C_32811432<A> {
    protected final C_50967849<A> f_57686392;
    protected final C_30519644<?> f_88161313;
    protected final A f_18342237;

    public C_32811432(C_50967849<A> c_50967849, C_30519644<?> c_30519644, A object) {
        this.f_57686392 = c_50967849;
        this.f_88161313 = c_30519644;
        this.f_18342237 = object;
    }

    @Override
    public String toString() {
        return "Typed[" + this.f_18342237 + "]";
    }

    public <FT> FT m_13619890(C_82644596<FT> c_82644596) {
        return Forget.m_75860467(
                c_82644596.m_94884925(this.f_57686392, false)
                    .m_35073090()
                    .m_94272939(new TypeToken<Forget.Instance.Mu<FT>>() {}, new Forget.Instance(), Optics.m_40445910(Function.identity()))
            )
            .m_76089865(this.f_18342237);
    }

    public <FT> C_32811432<FT> m_36473786(C_82644596<FT> c_82644596) {
        C_77493202<A, ?, FT, FT> c_77493202 = c_82644596.m_94884925(this.f_57686392, false).m_35073090();
        return new C_32811432<>(
            c_77493202.m_15019532(),
            this.f_88161313,
            Forget.m_75860467(c_77493202.m_94272939(new TypeToken<Forget.Instance.Mu<FT>>() {}, new Forget.Instance(), Optics.m_40445910(Function.identity())))
                .m_76089865(this.f_18342237)
        );
    }

    public <FT> Optional<FT> m_76937684(C_82644596<FT> c_82644596) {
        C_77493202<A, ?, FT, FT> c_77493202 = c_82644596.m_94884925(this.f_57686392, false).m_35073090();
        return ForgetOpt.m_42208359(
                c_77493202.m_94272939(new TypeToken<ForgetOpt.Instance.Mu<FT>>() {}, new ForgetOpt.Instance(), Optics.m_53968379(Optional::of))
            )
            .m_21066361(this.f_18342237);
    }

    public <FT> FT m_44889027(C_82644596<FT> c_82644596) {
        return Utils.<FT>m_86228526(this.m_76937684(c_82644596), () -> c_82644596.m_45374451().m_96014641(this.f_88161313))
            .orElseThrow(() -> new IllegalStateException("Could not create default value for type: " + c_82644596.m_45374451()));
    }

    public <FT> Optional<C_32811432<FT>> m_17268687(C_82644596<FT> c_82644596) {
        C_77493202<A, ?, FT, FT> c_77493202 = c_82644596.m_94884925(this.f_57686392, false).m_35073090();
        return ForgetOpt.m_42208359(
                c_77493202.m_94272939(new TypeToken<ForgetOpt.Instance.Mu<FT>>() {}, new ForgetOpt.Instance(), Optics.m_53968379(Optional::of))
            )
            .m_21066361(this.f_18342237)
            .map(object -> new C_32811432<>(c_77493202.m_15019532(), this.f_88161313, (FT)object));
    }

    public <FT> C_32811432<FT> m_30808008(C_82644596<FT> c_82644596) {
        return Utils.<C_32811432<FT>>m_86228526(this.m_17268687(c_82644596), () -> c_82644596.m_45374451().m_02018918(this.f_88161313))
            .orElseThrow(() -> new IllegalStateException("Could not create default value for type: " + c_82644596.m_45374451()));
    }

    public <FT> C_32811432<?> m_57521111(C_82644596<FT> c_82644596, FT object) {
        return this.m_95699255(c_82644596, new C_32811432<>(c_82644596.m_45374451(), this.f_88161313, object));
    }

    public <FT, FR> C_32811432<?> m_33421235(C_82644596<FT> c_82644596, C_50967849<FR> c_50967849, FR object) {
        return this.m_95699255(c_82644596, new C_32811432<>(c_50967849, this.f_88161313, object));
    }

    public <FT, FR> C_32811432<?> m_95699255(C_82644596<FT> c_82644596, C_32811432<FR> c_32811432) {
        C_77493202<A, ?, FT, FR> c_77493202 = c_82644596.m_80423992(this.f_57686392, c_32811432.f_57686392, false).m_35073090();
        return this.m_32663103(c_77493202, c_32811432);
    }

    private <B, FT, FR> C_32811432<B> m_32663103(C_77493202<A, B, FT, FR> c_77493202, C_32811432<FR> c_32811432) {
        B object = (B)ReForgetC.<FR, A, B>m_26395266(
                c_77493202.m_94272939(
                    new TypeToken<ReForgetC.Instance.C_69331570<FR>>() {},
                    new ReForgetC.Instance(),
                    Optics.m_61247991("set", C_24124181.m_30981803(Function.identity()))
                )
            )
            .m_59949156(this.f_18342237, c_32811432.f_18342237);
        return new C_32811432<>(c_77493202.m_21889140(), this.f_88161313, object);
    }

    public <FT> C_32811432<?> m_93288156(C_82644596<FT> c_82644596, Function<C_32811432<?>, C_32811432<?>> function) {
        return this.m_80759990(c_82644596, c_82644596.m_45374451(), function);
    }

    public <FT, FR> C_32811432<?> m_80759990(C_82644596<FT> c_82644596, C_50967849<FR> c_50967849, Function<C_32811432<?>, C_32811432<?>> function) {
        C_77493202<A, ?, FT, FR> c_77493202 = c_82644596.m_80423992(this.f_57686392, c_50967849, false).m_35073090();
        return this.m_02891931(
            c_77493202,
            object -> {
                C_32811432<?> c_32811432 = function.apply(new C_32811432<>(c_82644596.m_45374451(), this.f_88161313, object));
                return c_77493202.m_51780637()
                    .m_98045820(c_32811432)
                    .orElseThrow(() -> new IllegalArgumentException("Function didn't update to the expected type"));
            }
        );
    }

    public <FT> C_32811432<?> m_21880976(C_82644596<FT> c_82644596, Function<FT, FT> function) {
        return this.m_91467847(c_82644596, c_82644596.m_45374451(), function);
    }

    public <FT, FR> C_32811432<?> m_91467847(C_82644596<FT> c_82644596, C_50967849<FR> c_50967849, Function<FT, FR> function) {
        C_77493202<A, ?, FT, FR> c_77493202 = c_82644596.m_80423992(this.f_57686392, c_50967849, false).m_35073090();
        return this.m_02891931(c_77493202, function);
    }

    private <B, FT, FR> C_32811432<B> m_02891931(C_77493202<A, B, FT, FR> c_77493202, Function<FT, FR> function) {
        Traversal<A, B, FT, FR> traversal = Optics.m_50759866(c_77493202.m_16874573(TraversalP.Mu.f_62211163).orElseThrow(IllegalArgumentException::new));
        B object = C_80017835.m_78900723(
            traversal.<Object>m_23089869(C_80017835.C_27519589.INSTANCE, objectx -> C_80017835.m_07062978(function.apply((FT)objectx))).apply(this.f_18342237)
        );
        return new C_32811432<>(c_77493202.m_21889140(), this.f_88161313, object);
    }

    public <FT> List<C_32811432<FT>> m_67383198(C_82644596<FT> c_82644596) {
        C_77493202<A, ?, FT, ?> c_77493202 = c_82644596.m_80423992(this.f_57686392, c_82644596.m_45374451(), false).m_35073090();
        return this.m_27403390(c_77493202)
            .stream()
            .map(object -> new C_32811432<>(c_82644596.m_45374451(), this.f_88161313, (FT)object))
            .collect(Collectors.toList());
    }

    public <FT> List<FT> m_27403390(C_77493202<A, ?, FT, ?> c_77493202) {
        Traversal<A, ?, FT, ?> traversal = Optics.m_50759866(c_77493202.m_16874573(TraversalP.Mu.f_62211163).orElseThrow(IllegalArgumentException::new));
        return C_35037507.m_28994065(
            traversal.<Object<List<FT>>>m_23089869(
                    new C_35037507.C_34156392<>(C_04025569.m_20803159()), object -> C_35037507.m_32187486(ImmutableList.of(object))
                )
                .apply(this.f_18342237)
        );
    }

    public C_50967849<A> m_42817709() {
        return this.f_57686392;
    }

    public C_30519644<?> m_50879930() {
        return this.f_88161313;
    }

    public A m_90848313() {
        return this.f_18342237;
    }

    public C_22499196<?> m_48961936() {
        return this.f_57686392.m_54958678(this.f_88161313, this.f_18342237);
    }
}

