package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtEnd;
import net.minecraft.util.datafix.References;
import net.minecraft.util.datafix.optics.Inj1;
import net.minecraft.util.datafix.optics.Inj2;
import net.minecraft.util.datafix.optics.InjTagged;
import net.minecraft.util.datafix.optics.ListTraversal;
import net.minecraft.util.datafix.optics.Optics;
import net.minecraft.util.datafix.optics.Proj1;
import net.minecraft.util.datafix.optics.Proj2;
import net.minecraft.util.datafix.optics.profunctors.Cartesian;
import net.minecraft.util.datafix.optics.profunctors.Cocartesian;
import net.minecraft.util.datafix.optics.profunctors.Profunctor;
import net.minecraft.util.datafix.optics.profunctors.TraversalP;
import org.apache.commons.lang3.tuple.Triple;

public interface C_3580359 {
    C_3580359.C_4939535 f_5912040 = References.LEVEL;
    C_3580359.C_4939535 f_4002796 = References.PLAYER;
    C_3580359.C_4939535 f_6861002 = References.CHUNK;
    C_3580359.C_4939535 f_2715054 = References.BLOCK_ENTITY;
    C_3580359.C_4939535 f_5351318 = References.ENTITY;
    C_3580359.C_4939535 f_3739301 = References.f_0969557;
    C_3580359.C_4939535 f_4901355 = References.f_7743046;
    C_3580359.C_4939535 f_8066837 = References.OPTIONS;
    C_3580359.C_4939535 f_6345656 = References.STRUCTURE;
    C_3580359.C_4939535 f_5092771 = References.f_0671132;
    C_3580359.C_4939535 f_8006064 = References.f_9812555;
    C_3580359.C_4939535 f_1489295 = References.f_3309528;
    C_3580359.C_4939535 f_7140573 = References.f_7725569;
    C_3580359.C_4939535 f_4822976 = References.f_8721246;
    C_3580359.C_4939535 f_1648932 = () -> "entity_choice";
    C_3580359.C_4939535 f_6399317 = () -> "item_name";

    static <S, T> C_5119210<S, T, S, T> m_8750275(C_9475358<S> c_9475358, C_9475358<T> c_94753582) {
        return new C_5119210<>(Profunctor.Mu.TYPE_TOKEN, c_9475358, c_94753582, c_9475358, c_94753582, Optics.m_5077650());
    }

    static <F, G, F2> C_5119210<C_3327223<F, G>, C_3327223<F2, G>, F, F2> m_9583043(C_9475358<F> c_9475358, C_9475358<G> c_94753582, C_9475358<F2> c_94753583) {
        return new C_5119210<>(
            Cartesian.Mu.TYPE_TOKEN, m_3054816(c_9475358, c_94753582), m_3054816(c_94753583, c_94753582), c_9475358, c_94753583, new Proj1<>()
        );
    }

    static <F, G, G2> C_5119210<C_3327223<F, G>, C_3327223<F, G2>, G, G2> m_9143146(C_9475358<F> c_9475358, C_9475358<G> c_94753582, C_9475358<G2> c_94753583) {
        return new C_5119210<>(
            Cartesian.Mu.TYPE_TOKEN, m_3054816(c_9475358, c_94753582), m_3054816(c_9475358, c_94753583), c_94753582, c_94753583, new Proj2<>()
        );
    }

    static <F, G, F2> C_5119210<C_6158535<F, G>, C_6158535<F2, G>, F, F2> m_0611679(C_9475358<F> c_9475358, C_9475358<G> c_94753582, C_9475358<F2> c_94753583) {
        return new C_5119210<>(
            Cocartesian.Mu.TYPE_TOKEN, m_4619582(c_9475358, c_94753582), m_4619582(c_94753583, c_94753582), c_9475358, c_94753583, new Inj1<>()
        );
    }

    static <F, G, G2> C_5119210<C_6158535<F, G>, C_6158535<F, G2>, G, G2> m_3703181(C_9475358<F> c_9475358, C_9475358<G> c_94753582, C_9475358<G2> c_94753583) {
        return new C_5119210<>(
            Cocartesian.Mu.TYPE_TOKEN, m_4619582(c_9475358, c_94753582), m_4619582(c_9475358, c_94753583), c_94753582, c_94753583, new Inj2<>()
        );
    }

    static <A, B> C_5119210<List<C_3327223<String, A>>, List<C_3327223<String, B>>, A, B> m_4655913(C_9475358<A> c_9475358, C_9475358<B> c_94753582) {
        return new C_5119210<>(
            TraversalP.Mu.TYPE_TOKEN,
            m_3404371(c_9475358),
            m_3404371(c_94753582),
            c_9475358,
            c_94753582,
            new ListTraversal<C_3327223<F, G>, C_3327223<F, G2>>().compose(Optics.proj2())
        );
    }

    static <A, B> C_5119210<List<A>, List<B>, A, B> m_7217460(C_9475358<A> c_9475358, C_9475358<B> c_94753582) {
        return new C_5119210<>(TraversalP.Mu.TYPE_TOKEN, m_5294473(c_9475358), m_5294473(c_94753582), c_9475358, c_94753582, new ListTraversal<>());
    }

    static <K, A, B> C_5119210<C_3327223<K, ?>, C_3327223<K, ?>, A, B> m_5635966(
        C_9100291.C_1267420<K> c_1267420, K object, C_9475358<A> c_9475358, C_9475358<B> c_94753582
    ) {
        if (!Objects.equals(c_1267420.m_9153264().get(object), c_9475358)) {
            throw new IllegalArgumentException("Focused type doesn't match.");
        }

        Map<K, C_9475358<?>> map = Maps.newHashMap(c_1267420.m_9153264());
        map.put(object, c_94753582);
        C_9475358<C_3327223<K, ?>> c_94753583 = m_7184550(c_1267420.m_0999947(), c_1267420.m_8659026(), map);
        return new C_5119210<>(Cocartesian.Mu.TYPE_TOKEN, c_1267420, c_94753583, c_9475358, c_94753582, new InjTagged<>(object));
    }

    static C_9475358<Integer> m_2631574() {
        return C_3580359.C_4377776.f_8200087;
    }

    static C_9475358<String> m_5109893() {
        return C_3580359.C_4377776.f_3231131;
    }

    static C_9475358<String> m_0433448() {
        return C_3580359.C_4377776.f_8449086;
    }

    static C_4932706 m_4655606() {
        return m_7181426(C_3580359.C_4377776.f_8783297);
    }

    static C_9475358<NbtEnd> m_3762144() {
        return C_3580359.C_4377776.f_8783297;
    }

    static C_4932706 m_7046980() {
        return m_7181426(C_3580359.C_4377776.f_7973195);
    }

    static C_9475358<NbtCompound> m_3300846() {
        return C_3580359.C_4377776.f_7973195;
    }

    static C_4932706 m_4721363(String string, int i, C_4932706 c_4932706) {
        return new C_4765516(string, i, c_4932706);
    }

    static C_4932706 m_5990017(C_4932706 c_4932706) {
        return m_1344501(new C_4323779(c_4932706), m_7046980());
    }

    static <A> C_4323779.C_0384850<A> m_3404371(C_9475358<A> c_9475358) {
        return new C_4323779.C_0384850<>(c_9475358);
    }

    static C_4932706 m_7181426(C_9475358<?> c_9475358) {
        return new C_1104079(c_9475358);
    }

    static C_4932706 m_3073695(C_4932706 c_4932706, Function<NbtElement, NbtElement> function, Function<NbtElement, NbtElement> function2) {
        return new C_4294117(c_4932706, function, function2);
    }

    static <A> C_9475358<A> m_4264755(C_9475358<A> c_9475358, Function<NbtElement, NbtElement> function, Function<NbtElement, NbtElement> function2) {
        return new C_4294117.C_9454067<>(c_9475358, function, function2);
    }

    static C_4932706 m_7051433(C_4932706 c_4932706) {
        return new C_7470289(c_4932706);
    }

    static <A> C_7470289.C_1583387<A> m_5294473(C_9475358<A> c_9475358) {
        return new C_7470289.C_1583387<>(c_9475358);
    }

    static C_4932706 m_1659188(String string, C_4932706 c_4932706) {
        return new C_0708072(string, c_4932706);
    }

    static <A> C_9475358<C_3327223<String, A>> m_5125751(String string, C_9475358<A> c_9475358) {
        return new C_0708072.C_3258014<>(string, c_9475358);
    }

    static C_4932706 m_1344501(C_4932706 c_4932706, C_4932706 c_49327062) {
        return new C_2475794(c_4932706, c_49327062);
    }

    static <F, G> C_9475358<C_3327223<F, G>> m_3054816(C_9475358<F> c_9475358, C_9475358<G> c_94753582) {
        return new C_2475794.C_1298858<>(c_9475358, c_94753582);
    }

    static C_4932706 m_6597691(int i) {
        return new C_9978253(i);
    }

    static C_4932706 m_8327565(C_4932706 c_4932706, C_4932706 c_49327062) {
        return new C_0958966(c_4932706, c_49327062);
    }

    static <F, G> C_9475358<C_6158535<F, G>> m_4619582(C_9475358<F> c_9475358, C_9475358<G> c_94753582) {
        return new C_0958966.C_5895237<>(c_9475358, c_94753582);
    }

    static C_4932706 m_4864217(String string, C_4932706 c_4932706) {
        return new C_5685649(string, c_4932706);
    }

    static <A> C_5685649.C_2973896<A> m_6752539(String string, C_9475358<A> c_9475358) {
        return new C_5685649.C_2973896<>(string, c_9475358);
    }

    static <K> C_9100291<K> m_2718326(String string, C_9475358<K> c_9475358, Map<K, C_4932706> map) {
        return new C_9100291<>(string, c_9475358, map);
    }

    static <K> C_9100291<K> m_3071852(String string, C_9475358<K> c_9475358, Map<K, Supplier<C_4932706>> map) {
        return m_2718326(
            string,
            c_9475358,
            map.entrySet()
                .stream()
                .map(entry -> C_3327223.m_4516495(entry.getKey(), entry.getValue().get()))
                .collect(Collectors.toMap(C_3327223::m_1278000, C_3327223::m_2074969))
        );
    }

    static <K> C_9475358<C_3327223<K, ?>> m_7184550(String string, C_9475358<K> c_9475358, Map<K, C_9475358<?>> map) {
        return (C_9475358<C_3327223<K, ?>>)C_3580359.C_4377776.f_2029668
            .computeIfAbsent(
                Triple.of(string, c_9475358, map),
                triple -> (C_9475358<? extends C_3327223<?, ?>>)(new C_9100291.C_1267420<>(triple.getLeft(), triple.getMiddle(), triple.getRight()))
            );
    }

    static <A, B> C_9475358<C_0991312<Object, A, B>> m_5968275(C_9475358<A> c_9475358, C_9475358<B> c_94753582) {
        return new C_1052491<>(c_9475358, c_94753582);
    }

    static C_4932706 m_3806015(String string, C_4932706 c_4932706) {
        return m_7891663(string, c_4932706, m_7046980());
    }

    static C_4932706 m_7891663(String string, C_4932706 c_4932706, C_4932706 c_49327062) {
        return m_1344501(m_4864217(string, c_4932706), c_49327062);
    }

    static C_4932706 m_6105835(String string, C_4932706 c_4932706) {
        return m_6069340(string, c_4932706, m_7046980());
    }

    static C_4932706 m_5084778(String string, C_4932706 c_4932706, String string2, C_4932706 c_49327062) {
        return m_7709974(string, c_4932706, string2, c_49327062, m_7046980());
    }

    static C_4932706 m_3030383(String string, C_4932706 c_4932706, String string2, C_4932706 c_49327062, String string3, C_4932706 c_49327063) {
        return m_9948429(string, c_4932706, string2, c_49327062, string3, c_49327063, m_7046980());
    }

    static C_4932706 m_1135012(
        String string, C_4932706 c_4932706, String string2, C_4932706 c_49327062, String string3, C_4932706 c_49327063, String string4, C_4932706 c_49327064
    ) {
        return m_3971784(string, c_4932706, string2, c_49327062, string3, c_49327063, string4, c_49327064, m_7046980());
    }

    static C_4932706 m_7005062(
        String string,
        C_4932706 c_4932706,
        String string2,
        C_4932706 c_49327062,
        String string3,
        C_4932706 c_49327063,
        String string4,
        C_4932706 c_49327064,
        String string5,
        C_4932706 c_49327065
    ) {
        return m_7105767(string, c_4932706, string2, c_49327062, string3, c_49327063, string4, c_49327064, string5, c_49327065, m_7046980());
    }

    static C_4932706 m_6069340(String string, C_4932706 c_4932706, C_4932706 c_49327062) {
        return m_1344501(m_8327565(m_4864217(string, c_4932706), m_4655606()), c_49327062);
    }

    static C_4932706 m_7709974(String string, C_4932706 c_4932706, String string2, C_4932706 c_49327062, C_4932706 c_49327063) {
        return m_1344501(m_8327565(m_4864217(string, c_4932706), m_4655606()), m_1344501(m_8327565(m_4864217(string2, c_49327062), m_4655606()), c_49327063));
    }

    static C_4932706 m_9948429(
        String string, C_4932706 c_4932706, String string2, C_4932706 c_49327062, String string3, C_4932706 c_49327063, C_4932706 c_49327064
    ) {
        return m_1344501(
            m_8327565(m_4864217(string, c_4932706), m_4655606()),
            m_1344501(m_8327565(m_4864217(string2, c_49327062), m_4655606()), m_1344501(m_8327565(m_4864217(string3, c_49327063), m_4655606()), c_49327064))
        );
    }

    static C_4932706 m_3971784(
        String string,
        C_4932706 c_4932706,
        String string2,
        C_4932706 c_49327062,
        String string3,
        C_4932706 c_49327063,
        String string4,
        C_4932706 c_49327064,
        C_4932706 c_49327065
    ) {
        return m_1344501(
            m_8327565(m_4864217(string, c_4932706), m_4655606()),
            m_1344501(
                m_8327565(m_4864217(string2, c_49327062), m_4655606()),
                m_1344501(m_8327565(m_4864217(string3, c_49327063), m_4655606()), m_1344501(m_8327565(m_4864217(string4, c_49327064), m_4655606()), c_49327065))
            )
        );
    }

    static C_4932706 m_7105767(
        String string,
        C_4932706 c_4932706,
        String string2,
        C_4932706 c_49327062,
        String string3,
        C_4932706 c_49327063,
        String string4,
        C_4932706 c_49327064,
        String string5,
        C_4932706 c_49327065,
        C_4932706 c_49327066
    ) {
        return m_1344501(
            m_8327565(m_4864217(string, c_4932706), m_4655606()),
            m_1344501(
                m_8327565(m_4864217(string2, c_49327062), m_4655606()),
                m_1344501(
                    m_8327565(m_4864217(string3, c_49327063), m_4655606()),
                    m_1344501(
                        m_8327565(m_4864217(string4, c_49327064), m_4655606()), m_1344501(m_8327565(m_4864217(string5, c_49327065), m_4655606()), c_49327066)
                    )
                )
            )
        );
    }

    static <FT> C_4742812<FT> m_5371591(C_9475358<FT> c_9475358) {
        return m_8534045(null, c_9475358);
    }

    static <FT> C_4742812<FT> m_8534045(@Nullable String string, C_9475358<FT> c_9475358) {
        return new C_0752236<>(string, c_9475358);
    }

    static <FT> C_4742812<FT> m_0989858(String string, C_9475358<FT> c_9475358) {
        return new C_4187275<>(string, c_9475358);
    }

    final class C_4377776 {
        private static final C_9475358<Boolean> f_8557401 = new C_4789686();
        private static final C_9475358<Integer> f_8200087 = new C_9225063();
        private static final C_9475358<Long> f_2284698 = new C_8469641();
        private static final C_9475358<Byte> f_2661841 = new C_2863904();
        private static final C_9475358<Short> f_5299125 = new C_4157781();
        private static final C_9475358<Float> f_9122894 = new C_1877680();
        private static final C_9475358<Double> f_0410939 = new C_9581670();
        private static final C_9475358<String> f_3231131 = new C_8488076();
        private static final C_9475358<String> f_8449086 = new C_2112949();
        private static final C_9475358<NbtEnd> f_8783297 = new C_8153027();
        private static final C_9475358<NbtCompound> f_7973195 = new C_6000805();
        private static final Map<Triple<String, C_9475358<?>, Map<?, C_9475358<?>>>, C_9475358<? extends C_3327223<?, ?>>> f_2029668 = Maps.newHashMap();
    }

    interface C_4939535 {
        String typeName();

        default C_4932706 m_5264018(C_2367458 c_2367458) {
            return c_2367458.m_3288887(this.typeName());
        }
    }
}

