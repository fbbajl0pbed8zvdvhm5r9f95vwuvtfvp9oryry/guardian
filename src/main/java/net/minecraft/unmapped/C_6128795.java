package net.minecraft.unmapped;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.DSL.TypeReference;
import com.mojang.datafixers.schemas.Schema;

public abstract class C_6128795 extends DataFix {
    private final String f_1576206;
    private final String f_4776114;
    private final TypeReference f_4014150;

    public C_6128795(Schema schema, boolean bl, String string, TypeReference typeReference, String string2) {
        super(schema, bl);
        this.f_1576206 = string;
        this.f_4014150 = typeReference;
        this.f_4776114 = string2;
    }

    @Override
    public TypeRewriteRule makeRule() {
        OpticFinder<?> opticFinder = DSL.namedChoice(this.f_4776114, this.getInputSchema().getChoiceType(this.f_4014150, this.f_4776114));
        return this.fixTypeEverywhereTyped(
            this.f_1576206,
            this.getInputSchema().getType(this.f_4014150),
            this.getOutputSchema().getType(this.f_4014150),
            typed -> typed.updateTyped(opticFinder, this.getOutputSchema().getChoiceType(this.f_4014150, this.f_4776114), this::m_1233574)
        );
    }

    protected abstract Typed<?> m_1233574(Typed<?> typed);
}

