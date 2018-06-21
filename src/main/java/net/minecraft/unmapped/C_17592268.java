package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.minecraft.util.datafix.References;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.tuple.Triple;

public interface C_17592268 {
    C_17592268.C_73437414 f_47653574 = References.LEVEL;
    C_17592268.C_73437414 f_67382933 = References.PLAYER;
    C_17592268.C_73437414 f_90491188 = References.CHUNK;
    C_17592268.C_73437414 f_29083242 = References.HOTBAR;
    C_17592268.C_73437414 f_45007476 = References.OPTIONS;
    C_17592268.C_73437414 f_12525506 = References.STRUCTURE;
    C_17592268.C_73437414 f_35772802 = References.STATS;
    C_17592268.C_73437414 f_73426393 = References.SAVED_DATA;
    C_17592268.C_73437414 f_50974670 = References.ADVANCEMENTS;
    C_17592268.C_73437414 f_52617100 = () -> "block_entity";
    C_17592268.C_73437414 f_31537164 = () -> "item_stack";
    C_17592268.C_73437414 f_38658452 = () -> "block_state";
    C_17592268.C_73437414 f_56349174 = () -> "entity_tree";
    C_17592268.C_73437414 f_06849254 = () -> "entity";
    C_17592268.C_73437414 f_92231324 = () -> "block_name";
    C_17592268.C_73437414 f_88183208 = () -> "item_name";
    C_17592268.C_73437414 f_72103131 = () -> "untagged_spawner";
    C_17592268.C_73437414 f_68183984 = () -> "structure_feature";
    C_17592268.C_73437414 f_20257033 = () -> "recipe";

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

    static C_50967849<C_45786599> m_08603580() {
        return C_17592268.C_41936118.f_00919511;
    }

    static C_00455740 m_49224253() {
        return m_55339833(C_17592268.C_41936118.f_73751600);
    }

    static C_50967849<C_22499196<?>> m_30097819() {
        return C_17592268.C_41936118.f_73751600;
    }

    static C_00455740 m_52813612(String string, int i, C_00455740 c_00455740) {
        return new C_88399897(string, i, c_00455740);
    }

    static C_00455740 m_46942576(C_00455740 c_00455740) {
        return m_52305011(m_55339833(m_63249335()), c_00455740);
    }

    static C_00455740 m_52305011(C_00455740 c_00455740, C_00455740 c_004557402) {
        return m_91284186(new C_72705255(c_00455740, c_004557402), m_49224253());
    }

    static <K, V> C_72705255.C_67469142<K, V> m_48117320(C_50967849<K> c_50967849, C_50967849<V> c_509678492) {
        return new C_72705255.C_67469142<>(c_50967849, c_509678492);
    }

    static C_00455740 m_55339833(C_50967849<?> c_50967849) {
        return new C_87730211(c_50967849);
    }

    static C_00455740 m_85802030(C_00455740 c_00455740, C_55799772.C_22111894 c_22111894, C_55799772.C_22111894 c_221118942) {
        return new C_55799772(c_00455740, c_22111894, c_221118942);
    }

    static <A> C_50967849<A> m_43123515(C_50967849<A> c_50967849, C_55799772.C_22111894 c_22111894, C_55799772.C_22111894 c_221118942) {
        return new C_55799772.C_83849700<>(c_50967849, c_22111894, c_221118942);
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

    static C_00455740 m_56633386(C_00455740 c_00455740, C_00455740... c_00455740s) {
        if (c_00455740s.length == 0) {
            return c_00455740;
        }

        C_00455740 c_004557402 = c_00455740s[c_00455740s.length - 1];

        for (int i = c_00455740s.length - 2; i >= 0; i--) {
            c_004557402 = m_91284186(c_00455740s[i], c_004557402);
        }

        return m_91284186(c_00455740, c_004557402);
    }

    static C_00455740 m_37247832(C_00455740 c_00455740, C_00455740... c_00455740s) {
        return m_56633386(c_00455740, ArrayUtils.add(c_00455740s, m_49224253()));
    }

    static <F, G> C_50967849<C_16692459<F, G>> m_81643940(C_50967849<F> c_50967849, C_50967849<G> c_509678492) {
        return new C_30672916.C_48031948<>(c_50967849, c_509678492);
    }

    static <F, G, H> C_50967849<C_16692459<F, C_16692459<G, H>>> m_78598503(C_50967849<F> c_50967849, C_50967849<G> c_509678492, C_50967849<H> c_509678493) {
        return m_81643940(c_50967849, m_81643940(c_509678492, c_509678493));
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

    static <A> C_50967849<C_24124181<A, C_45786599>> m_37123352(C_50967849<A> c_50967849) {
        return m_06571352(c_50967849, m_08603580());
    }

    static C_00455740 m_85463520(C_00455740 c_00455740) {
        return m_88431945(c_00455740, m_55520087());
    }

    static C_00455740 m_95104174(String string, C_00455740 c_00455740) {
        return m_37247832(m_75956667(string, c_00455740));
    }

    static C_00455740 m_52596825(String string, C_00455740 c_00455740) {
        return m_37247832(m_85463520(m_75956667(string, c_00455740)));
    }

    static C_00455740 m_60011126(String string, C_00455740 c_00455740, String string2, C_00455740 c_004557402) {
        return m_37247832(m_85463520(m_75956667(string, c_00455740)), m_85463520(m_75956667(string2, c_004557402)));
    }

    static C_00455740 m_43979844(String string, C_00455740 c_00455740, String string2, C_00455740 c_004557402, String string3, C_00455740 c_004557403) {
        return m_37247832(
            m_85463520(m_75956667(string, c_00455740)), m_85463520(m_75956667(string2, c_004557402)), m_85463520(m_75956667(string3, c_004557403))
        );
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
        return m_37247832(
            m_85463520(m_75956667(string, c_00455740)),
            m_85463520(m_75956667(string2, c_004557402)),
            m_85463520(m_75956667(string3, c_004557403)),
            m_85463520(m_75956667(string4, c_004557404))
        );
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
        return m_37247832(
            m_85463520(m_75956667(string, c_00455740)),
            m_85463520(m_75956667(string2, c_004557402)),
            m_85463520(m_75956667(string3, c_004557403)),
            m_85463520(m_75956667(string4, c_004557404)),
            m_85463520(m_75956667(string5, c_004557405))
        );
    }

    static C_00455740 m_63771250(String string, C_00455740 c_00455740, C_00455740 c_004557402) {
        return m_91284186(m_85463520(m_75956667(string, c_00455740)), c_004557402);
    }

    static C_00455740 m_93164983(String string, C_00455740 c_00455740, String string2, C_00455740 c_004557402, C_00455740 c_004557403) {
        return m_56633386(m_85463520(m_75956667(string, c_00455740)), m_85463520(m_75956667(string2, c_004557402)), c_004557403);
    }

    static C_00455740 m_37543283(
        String string, C_00455740 c_00455740, String string2, C_00455740 c_004557402, String string3, C_00455740 c_004557403, C_00455740 c_004557404
    ) {
        return m_56633386(
            m_85463520(m_75956667(string, c_00455740)), m_85463520(m_75956667(string2, c_004557402)), m_85463520(m_75956667(string3, c_004557403)), c_004557404
        );
    }

    static C_00455740 m_26034755(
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
        return m_56633386(
            m_85463520(m_75956667(string, c_00455740)),
            m_85463520(m_75956667(string2, c_004557402)),
            m_85463520(m_75956667(string3, c_004557403)),
            m_85463520(m_75956667(string4, c_004557404)),
            m_85463520(m_75956667(string5, c_004557405)),
            c_004557406
        );
    }

    static C_82644596<C_22499196<?>> m_72489512() {
        return C_17592268.C_41936118.f_48619076;
    }

    static <FT> C_82644596<FT> m_80820022(C_50967849<FT> c_50967849) {
        return new C_54323813<>(null, c_50967849);
    }

    static <FT> C_82644596<FT> m_30143339(String string, C_50967849<FT> c_50967849) {
        return new C_54323813<>(string, c_50967849);
    }

    static <FT> C_82644596<FT> m_34877152(String string, C_50967849<FT> c_50967849) {
        return new C_31014624<>(string, c_50967849);
    }

    static C_45786599 m_39209405() {
        return null;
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
        private static final C_50967849<C_45786599> f_00919511 = new C_81330223();
        private static final C_50967849<C_22499196<?>> f_73751600 = new C_21553505();
        private static final C_82644596<C_22499196<?>> f_48619076 = C_17592268.m_30097819().m_83153719();
        private static final Map<Triple<String, C_50967849<?>, Map<?, C_50967849<?>>>, C_50967849<? extends C_16692459<?, ?>>> f_28180828 = Maps.newHashMap();
    }

    interface C_73437414 {
        String m_39296074();

        default C_00455740 m_97104800(C_16776919 c_16776919) {
            return c_16776919.m_44095975(this.m_39296074());
        }
    }
}

