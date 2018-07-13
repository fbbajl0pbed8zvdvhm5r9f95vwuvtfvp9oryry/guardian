package net.minecraft.unmapped;

import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import net.minecraft.datafixer.TypeReferences;

public class C_70963341 extends DataFix {
    public C_70963341(Schema schema, boolean bl) {
        super(schema, bl);
    }

    @Override
    protected TypeRewriteRule makeRule() {
        Type<?> type = this.getInputSchema().getType(TypeReferences.STRUCTURE_FEATURE);
        Type<?> type2 = this.getOutputSchema().getType(TypeReferences.STRUCTURE_FEATURE);
        return this.writeFixAndRead("IglooMetadataRemovalFix", type, type2, C_70963341::m_94598911);
    }

    private static <T> Dynamic<T> m_94598911(Dynamic<T> dynamic) {
        boolean bl = dynamic.get("Children").flatMap(Dynamic::getStream).map(stream -> stream.allMatch(C_70963341::m_48626304)).orElse(false);
        return bl ? dynamic.set("id", dynamic.createString("Igloo")).remove("Children") : dynamic.update("Children", C_70963341::m_33099489);
    }

    private static <T> Dynamic<T> m_33099489(Dynamic<T> dynamic) {
        return dynamic.getStream().map(stream -> stream.filter(dynamicx -> !m_48626304(dynamicx))).map(dynamic::createList).orElse(dynamic);
    }

    private static boolean m_48626304(Dynamic<?> dynamic) {
        return dynamic.getString("id").equals("Iglu");
    }
}

