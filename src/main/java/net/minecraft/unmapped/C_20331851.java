package net.minecraft.unmapped;

import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import java.util.stream.Stream;
import net.minecraft.datafixer.TypeReferences;

public class C_20331851 extends DataFix {
    public C_20331851(Schema schema, boolean bl) {
        super(schema, bl);
    }

    @Override
    public TypeRewriteRule makeRule() {
        return this.writeFixAndRead(
            "SavedDataVillageCropFix",
            this.getInputSchema().getType(TypeReferences.STRUCTURE_FEATURE),
            this.getOutputSchema().getType(TypeReferences.STRUCTURE_FEATURE),
            this::m_85457714
        );
    }

    private <T> Dynamic<T> m_85457714(Dynamic<T> dynamic) {
        return dynamic.update("Children", C_20331851::m_73860940);
    }

    private static <T> Dynamic<T> m_73860940(Dynamic<T> dynamic) {
        return dynamic.getStream().map(C_20331851::m_23093520).map(dynamic::createList).orElse(dynamic);
    }

    private static Stream<? extends Dynamic<?>> m_23093520(Stream<? extends Dynamic<?>> stream) {
        return stream.map(dynamic -> {
            String string = dynamic.getString("id");
            if ("ViF".equals(string)) {
                return m_55737003((Dynamic<?>)dynamic);
            } else {
                return "ViDF".equals(string) ? m_08302319((Dynamic<?>)dynamic) : dynamic;
            }
        });
    }

    private static <T> Dynamic<T> m_55737003(Dynamic<T> dynamic) {
        dynamic = m_92713254(dynamic, "CA");
        return m_92713254(dynamic, "CB");
    }

    private static <T> Dynamic<T> m_08302319(Dynamic<T> dynamic) {
        dynamic = m_92713254(dynamic, "CA");
        dynamic = m_92713254(dynamic, "CB");
        dynamic = m_92713254(dynamic, "CC");
        return m_92713254(dynamic, "CD");
    }

    private static <T> Dynamic<T> m_92713254(Dynamic<T> dynamic, String string) {
        return dynamic.get(string).flatMap(Dynamic::getNumberValue).isPresent()
            ? dynamic.set(string, C_80754635.m_46884624(dynamic.getInt(string) << 4))
            : dynamic;
    }
}

