package net.minecraft.unmapped;

import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import net.minecraft.datafixer.TypeReferences;

public class C_7377706 extends DataFix {
    public C_7377706(Schema schema, boolean bl) {
        super(schema, bl);
    }

    @Override
    protected TypeRewriteRule makeRule() {
        Type<?> type = this.getInputSchema().getType(TypeReferences.STRUCTURE_FEATURE);
        Type<?> type2 = this.getOutputSchema().getType(TypeReferences.STRUCTURE_FEATURE);
        return this.writeFixAndRead("IglooMetadataRemovalFix", type, type2, C_7377706::m_2925769);
    }

    private static <T> Dynamic<T> m_2925769(Dynamic<T> dynamic) {
        boolean bl = dynamic.get("Children").flatMap(Dynamic::getStream).map(stream -> stream.allMatch(C_7377706::m_1996650)).orElse(false);
        return bl ? dynamic.set("id", dynamic.createString("Igloo")).remove("Children") : dynamic.update("Children", C_7377706::m_3899685);
    }

    private static <T> Dynamic<T> m_3899685(Dynamic<T> dynamic) {
        return dynamic.getStream().map(stream -> stream.filter(dynamicx -> !m_1996650(dynamicx))).map(dynamic::createList).orElse(dynamic);
    }

    private static boolean m_1996650(Dynamic<?> dynamic) {
        return dynamic.getString("id").equals("Iglu");
    }
}

