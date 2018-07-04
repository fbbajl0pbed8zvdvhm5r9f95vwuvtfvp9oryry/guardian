package net.minecraft.unmapped;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import net.minecraft.datafixer.TypeReferences;

public class C_2371978 extends DataFix {
    public C_2371978(Schema schema, boolean bl) {
        super(schema, bl);
    }

    @Override
    public TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped(
            "BlockStateStructureTemplateFix",
            this.getInputSchema().getType(TypeReferences.BLOCK_STATE),
            typed -> typed.update(DSL.remainderFinder(), C_2770879::m_5749289)
        );
    }
}

