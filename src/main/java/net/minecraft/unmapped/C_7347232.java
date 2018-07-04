package net.minecraft.unmapped;

import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import java.util.stream.Stream;
import net.minecraft.datafixer.TypeReferences;

public class C_7347232 extends DataFix {
    public C_7347232(Schema schema, boolean bl) {
        super(schema, bl);
    }

    @Override
    public TypeRewriteRule makeRule() {
        return this.writeFixAndRead(
            "SavedDataVillageCropFix",
            this.getInputSchema().getType(TypeReferences.STRUCTURE_FEATURE),
            this.getOutputSchema().getType(TypeReferences.STRUCTURE_FEATURE),
            this::m_2771784
        );
    }

    private <T> Dynamic<T> m_2771784(Dynamic<T> dynamic) {
        return dynamic.update("Children", C_7347232::m_9006166);
    }

    private static <T> Dynamic<T> m_9006166(Dynamic<T> dynamic) {
        return dynamic.getStream().map(C_7347232::m_4445110).map(dynamic::createList).orElse(dynamic);
    }

    private static Stream<? extends Dynamic<?>> m_4445110(Stream<? extends Dynamic<?>> stream) {
        return stream.map(dynamic -> {
            String string = dynamic.getString("id");
            if ("ViF".equals(string)) {
                return m_4421839((Dynamic<?>)dynamic);
            } else {
                return "ViDF".equals(string) ? m_0243740((Dynamic<?>)dynamic) : dynamic;
            }
        });
    }

    private static <T> Dynamic<T> m_4421839(Dynamic<T> dynamic) {
        dynamic = m_8868969(dynamic, "CA");
        return m_8868969(dynamic, "CB");
    }

    private static <T> Dynamic<T> m_0243740(Dynamic<T> dynamic) {
        dynamic = m_8868969(dynamic, "CA");
        dynamic = m_8868969(dynamic, "CB");
        dynamic = m_8868969(dynamic, "CC");
        return m_8868969(dynamic, "CD");
    }

    private static <T> Dynamic<T> m_8868969(Dynamic<T> dynamic, String string) {
        return dynamic.get(string).flatMap(Dynamic::getNumberValue).isPresent()
            ? dynamic.set(string, C_2770879.m_4384087(dynamic.getInt(string) << 4))
            : dynamic;
    }
}

