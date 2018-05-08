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

public interface C_17592268 {
    C_17592268.C_73437414 f_47653574 = References.LEVEL;
    C_17592268.C_73437414 f_67382933 = References.PLAYER;
    C_17592268.C_73437414 f_90491188 = References.CHUNK;
    C_17592268.C_73437414 f_52617100 = References.BLOCK_ENTITY;
    C_17592268.C_73437414 f_56349174 = References.ENTITY;
    C_17592268.C_73437414 f_31537164 = References.ITEM_STACK;
    C_17592268.C_73437414 f_29083242 = References.HOTBAR;
    C_17592268.C_73437414 f_45007476 = References.OPTIONS;
    C_17592268.C_73437414 f_12525506 = References.STRUCTURE;
    C_17592268.C_73437414 f_38658452 = References.BLOCK_STATE;
    C_17592268.C_73437414 f_92231324 = References.BLOCK_NAME;
    C_17592268.C_73437414 f_35772802 = References.STATS;
    C_17592268.C_73437414 f_73426393 = References.SAVED_DATA;
    C_17592268.C_73437414 f_72103131 = References.UNTAGGED_SPAWNER;
    C_17592268.C_73437414 f_06849254 = () -> "entity_choice";
    C_17592268.C_73437414 f_88183208 = () -> "item_name";

    static <S, T> C_77493202<S, T, S, T> m_27889084(C_50967849<S> c_50967849, C_50967849<T> c_509678492) {
        return new C_77493202<>(Profunctor.Mu.f_93862416, c_50967849, c_509678492, c_50967849, c_509678492, Optics.m_22073860());
    }

    static <F, G, F2> C_77493202<C_16692459<F, G>, C_16692459<F2, G>, F, F2> m_16753616(
        C_50967849<F> c_50967849, C_50967849<G> c_509678492, C_50967849<F2> c_509678493
    ) {
        return new C_77493202<>(
            Cartesian.Mu.f_03517617, m_81643940(c_50967849, c_509678492), m_81643940(c_509678493, c_509678492), c_50967849, c_509678493, new Proj1<>()
        );
    }

    static <F, G, G2> C_77493202<C_16692459<F, G>, C_16692459<F, G2>, G, G2> m_19464374(
        C_50967849<F> c_50967849, C_50967849<G> c_509678492, C_50967849<G2> c_509678493
    ) {
        return new C_77493202<>(
            Cartesian.Mu.f_03517617, m_81643940(c_50967849, c_509678492), m_81643940(c_50967849, c_509678493), c_509678492, c_509678493, new Proj2<>()
        );
    }

    static <F, G, F2> C_77493202<C_24124181<F, G>, C_24124181<F2, G>, F, F2> m_36707119(
        C_50967849<F> c_50967849, C_50967849<G> c_509678492, C_50967849<F2> c_509678493
    ) {
        return new C_77493202<>(
            Cocartesian.Mu.f_31688131, m_06571352(c_50967849, c_509678492), m_06571352(c_509678493, c_509678492), c_50967849, c_509678493, new Inj1<>()
        );
    }

    static <F, G, G2> C_77493202<C_24124181<F, G>, C_24124181<F, G2>, G, G2> m_46701560(
        C_50967849<F> c_50967849, C_50967849<G> c_509678492, C_50967849<G2> c_509678493
    ) {
        return new C_77493202<>(
            Cocartesian.Mu.f_31688131, m_06571352(c_50967849, c_509678492), m_06571352(c_50967849, c_509678493), c_509678492, c_509678493, new Inj2<>()
        );
    }

    static <A, B> C_77493202<List<C_16692459<String, A>>, List<C_16692459<String, B>>, A, B> m_14221883(C_50967849<A> c_50967849, C_50967849<B> c_509678492) {
        return new C_77493202<>(
            TraversalP.Mu.f_62211163,
            m_48117320(c_50967849),
            m_48117320(c_509678492),
            c_50967849,
            c_509678492,
            new ListTraversal<C_16692459<F, G>, C_16692459<F, G2>>().m_58568926(Optics.m_86062014())
        );
    }

    static <A, B> C_77493202<List<A>, List<B>, A, B> m_23152388(C_50967849<A> c_50967849, C_50967849<B> c_509678492) {
        return new C_77493202<>(TraversalP.Mu.f_62211163, m_88160853(c_50967849), m_88160853(c_509678492), c_50967849, c_509678492, new ListTraversal<>());
    }

    static <K, A, B> C_77493202<C_16692459<K, ?>, C_16692459<K, ?>, A, B> m_87372006(
        C_57879492.C_86853855<K> c_86853855, K object, C_50967849<A> c_50967849, C_50967849<B> c_509678492
    ) {
        if (!Objects.equals(c_86853855.m_49908730().get(object), c_50967849)) {
            throw new IllegalArgumentException("Focused type doesn't match.");
        }

        Map<K, C_50967849<?>> map = Maps.newHashMap(c_86853855.m_49908730());
        map.put(object, c_509678492);
        C_50967849<C_16692459<K, ?>> c_509678493 = m_74053374(c_86853855.m_29573634(), c_86853855.m_13373213(), map);
        return new C_77493202<>(Cocartesian.Mu.f_31688131, c_86853855, c_509678493, c_50967849, c_509678492, new InjTagged<>(object));
    }

    static C_50967849<Integer> m_79412863() {
        return C_17592268.C_41936118.f_32587409;
    }

    static C_50967849<String> m_63249335() {
        return C_17592268.C_41936118.f_42428923;
    }

    static C_50967849<String> m_73240577() {
        return C_17592268.C_41936118.f_12356948;
    }

    static C_00455740 m_55520087() {
        return m_55339833(C_17592268.C_41936118.f_00919511);
    }

    static C_50967849<NbtEnd> m_08603580() {
        return C_17592268.C_41936118.f_00919511;
    }

    static C_00455740 m_49224253() {
        return m_55339833(C_17592268.C_41936118.f_73751600);
    }

    static C_50967849<NbtCompound> m_30097819() {
        return C_17592268.C_41936118.f_73751600;
    }

    static C_00455740 m_52813612(String string, int i, C_00455740 c_00455740) {
        return new C_88399897(string, i, c_00455740);
    }

    static C_00455740 m_46942576(C_00455740 c_00455740) {
        return m_91284186(new C_72705255(c_00455740), m_49224253());
    }

    static <A> C_72705255.C_67469142<A> m_48117320(C_50967849<A> c_50967849) {
        return new C_72705255.C_67469142<>(c_50967849);
    }

    static C_00455740 m_55339833(C_50967849<?> c_50967849) {
        return new C_87730211(c_50967849);
    }

    static C_00455740 m_85802030(C_00455740 c_00455740, Function<NbtElement, NbtElement> function, Function<NbtElement, NbtElement> function2) {
        return new C_55799772(c_00455740, function, function2);
    }

    static <A> C_50967849<A> m_43123515(C_50967849<A> c_50967849, Function<NbtElement, NbtElement> function, Function<NbtElement, NbtElement> function2) {
        return new C_55799772.C_83849700<>(c_50967849, function, function2);
    }

    static C_00455740 m_99867739(C_00455740 c_00455740) {
        return new C_49663353(c_00455740);
    }

    static <A> C_49663353.C_24725443<A> m_88160853(C_50967849<A> c_50967849) {
        return new C_49663353.C_24725443<>(c_50967849);
    }

    static C_00455740 m_12792909(String string, C_00455740 c_00455740) {
        return new C_31548853(string, c_00455740);
    }

    static <A> C_50967849<C_16692459<String, A>> m_65684056(String string, C_50967849<A> c_50967849) {
        return new C_31548853.C_44078385<>(string, c_50967849);
    }

    static C_00455740 m_91284186(C_00455740 c_00455740, C_00455740 c_004557402) {
        return new C_30672916(c_00455740, c_004557402);
    }

    static <F, G> C_50967849<C_16692459<F, G>> m_81643940(C_50967849<F> c_50967849, C_50967849<G> c_509678492) {
        return new C_30672916.C_48031948<>(c_50967849, c_509678492);
    }

    static C_00455740 m_87122380(int i) {
        return new C_38778525(i);
    }

    static C_00455740 m_88431945(C_00455740 c_00455740, C_00455740 c_004557402) {
        return new C_55057748(c_00455740, c_004557402);
    }

    static <F, G> C_50967849<C_24124181<F, G>> m_06571352(C_50967849<F> c_50967849, C_50967849<G> c_509678492) {
        return new C_55057748.C_14755458<>(c_50967849, c_509678492);
    }

    static C_00455740 m_75956667(String string, C_00455740 c_00455740) {
        return new C_26575934(string, c_00455740);
    }

    static <A> C_26575934.C_42523119<A> m_09416411(String string, C_50967849<A> c_50967849) {
        return new C_26575934.C_42523119<>(string, c_50967849);
    }

    static <K> C_57879492<K> m_81513368(String string, C_50967849<K> c_50967849, Map<K, C_00455740> map) {
        return new C_57879492<>(string, c_50967849, map);
    }

    static <K> C_57879492<K> m_07507935(String string, C_50967849<K> c_50967849, Map<K, Supplier<C_00455740>> map) {
        return m_81513368(
            string,
            c_50967849,
            map.entrySet()
                .stream()
                .map(entry -> C_16692459.m_80240729(entry.getKey(), entry.getValue().get()))
                .collect(Collectors.toMap(C_16692459::m_91473050, C_16692459::m_43755248))
        );
    }

    static <K> C_50967849<C_16692459<K, ?>> m_74053374(String string, C_50967849<K> c_50967849, Map<K, C_50967849<?>> map) {
        return (C_50967849<C_16692459<K, ?>>)C_17592268.C_41936118.f_28180828
            .computeIfAbsent(
                Triple.of(string, c_50967849, map),
                triple -> (C_50967849<? extends C_16692459<?, ?>>)(new C_57879492.C_86853855<>(triple.getLeft(), triple.getMiddle(), triple.getRight()))
            );
    }

    static <A, B> C_50967849<C_33132821<Object, A, B>> m_37738905(C_50967849<A> c_50967849, C_50967849<B> c_509678492) {
        return new C_43223198<>(c_50967849, c_509678492);
    }

    static C_00455740 m_95104174(String string, C_00455740 c_00455740) {
        return m_76658171(string, c_00455740, m_49224253());
    }

    static C_00455740 m_76658171(String string, C_00455740 c_00455740, C_00455740 c_004557402) {
        return m_91284186(m_75956667(string, c_00455740), c_004557402);
    }

    static C_00455740 m_52596825(String string, C_00455740 c_00455740) {
        return m_63771250(string, c_00455740, m_49224253());
    }

    static C_00455740 m_60011126(String string, C_00455740 c_00455740, String string2, C_00455740 c_004557402) {
        return m_93164983(string, c_00455740, string2, c_004557402, m_49224253());
    }

    static C_00455740 m_43979844(String string, C_00455740 c_00455740, String string2, C_00455740 c_004557402, String string3, C_00455740 c_004557403) {
        return m_37543283(string, c_00455740, string2, c_004557402, string3, c_004557403, m_49224253());
    }

    static C_00455740 m_01880754(
        String string,
        C_00455740 c_00455740,
        String string2,
        C_00455740 c_004557402,
        String string3,
        C_00455740 c_004557403,
        String string4,
        C_00455740 c_004557404
    ) {
        return m_82913723(string, c_00455740, string2, c_004557402, string3, c_004557403, string4, c_004557404, m_49224253());
    }

    static C_00455740 m_28286194(
        String string,
        C_00455740 c_00455740,
        String string2,
        C_00455740 c_004557402,
        String string3,
        C_00455740 c_004557403,
        String string4,
        C_00455740 c_004557404,
        String string5,
        C_00455740 c_004557405
    ) {
        return m_01773704(string, c_00455740, string2, c_004557402, string3, c_004557403, string4, c_004557404, string5, c_004557405, m_49224253());
    }

    static C_00455740 m_63771250(String string, C_00455740 c_00455740, C_00455740 c_004557402) {
        return m_91284186(m_88431945(m_75956667(string, c_00455740), m_55520087()), c_004557402);
    }

    static C_00455740 m_93164983(String string, C_00455740 c_00455740, String string2, C_00455740 c_004557402, C_00455740 c_004557403) {
        return m_91284186(
            m_88431945(m_75956667(string, c_00455740), m_55520087()), m_91284186(m_88431945(m_75956667(string2, c_004557402), m_55520087()), c_004557403)
        );
    }

    static C_00455740 m_37543283(
        String string, C_00455740 c_00455740, String string2, C_00455740 c_004557402, String string3, C_00455740 c_004557403, C_00455740 c_004557404
    ) {
        return m_91284186(
            m_88431945(m_75956667(string, c_00455740), m_55520087()),
            m_91284186(
                m_88431945(m_75956667(string2, c_004557402), m_55520087()), m_91284186(m_88431945(m_75956667(string3, c_004557403), m_55520087()), c_004557404)
            )
        );
    }

    static C_00455740 m_82913723(
        String string,
        C_00455740 c_00455740,
        String string2,
        C_00455740 c_004557402,
        String string3,
        C_00455740 c_004557403,
        String string4,
        C_00455740 c_004557404,
        C_00455740 c_004557405
    ) {
        return m_91284186(
            m_88431945(m_75956667(string, c_00455740), m_55520087()),
            m_91284186(
                m_88431945(m_75956667(string2, c_004557402), m_55520087()),
                m_91284186(
                    m_88431945(m_75956667(string3, c_004557403), m_55520087()),
                    m_91284186(m_88431945(m_75956667(string4, c_004557404), m_55520087()), c_004557405)
                )
            )
        );
    }

    static C_00455740 m_01773704(
        String string,
        C_00455740 c_00455740,
        String string2,
        C_00455740 c_004557402,
        String string3,
        C_00455740 c_004557403,
        String string4,
        C_00455740 c_004557404,
        String string5,
        C_00455740 c_004557405,
        C_00455740 c_004557406
    ) {
        return m_91284186(
            m_88431945(m_75956667(string, c_00455740), m_55520087()),
            m_91284186(
                m_88431945(m_75956667(string2, c_004557402), m_55520087()),
                m_91284186(
                    m_88431945(m_75956667(string3, c_004557403), m_55520087()),
                    m_91284186(
                        m_88431945(m_75956667(string4, c_004557404), m_55520087()),
                        m_91284186(m_88431945(m_75956667(string5, c_004557405), m_55520087()), c_004557406)
                    )
                )
            )
        );
    }

    static <FT> C_82644596<FT> m_80820022(C_50967849<FT> c_50967849) {
        return m_30143339(null, c_50967849);
    }

    static <FT> C_82644596<FT> m_30143339(@Nullable String string, C_50967849<FT> c_50967849) {
        return new C_54323813<>(string, c_50967849);
    }

    static <FT> C_82644596<FT> m_34877152(String string, C_50967849<FT> c_50967849) {
        return new C_31014624<>(string, c_50967849);
    }

    final class C_41936118 {
        private static final C_50967849<Boolean> f_57954290 = new C_00972285();
        private static final C_50967849<Integer> f_32587409 = new C_59021931();
        private static final C_50967849<Long> f_46831556 = new C_93879908();
        private static final C_50967849<Byte> f_34110647 = new C_36779243();
        private static final C_50967849<Short> f_48636677 = new C_68070533();
        private static final C_50967849<Float> f_19074416 = new C_24671574();
        private static final C_50967849<Double> f_68218059 = new C_45468796();
        private static final C_50967849<String> f_42428923 = new C_40883618();
        private static final C_50967849<String> f_12356948 = new C_83910743();
        private static final C_50967849<NbtEnd> f_00919511 = new C_81330223();
        private static final C_50967849<NbtCompound> f_73751600 = new C_21553505();
        private static final Map<Triple<String, C_50967849<?>, Map<?, C_50967849<?>>>, C_50967849<? extends C_16692459<?, ?>>> f_28180828 = Maps.newHashMap();
    }

    interface C_73437414 {
        String m_39296074();

        default C_00455740 m_97104800(C_16776919 c_16776919) {
            return c_16776919.m_44095975(this.m_39296074());
        }
    }
}

