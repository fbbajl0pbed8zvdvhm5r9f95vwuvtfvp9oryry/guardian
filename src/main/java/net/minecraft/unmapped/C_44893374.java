package net.minecraft.unmapped;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.DSL.TypeReference;
import com.mojang.datafixers.schemas.Schema;

public abstract class C_44893374 extends DataFix {
    private final String f_36238813;
    private final String f_74071043;
    private final TypeReference f_07669000;

    public C_44893374(Schema schema, boolean bl, String string, TypeReference typeReference, String string2) {
        super(schema, bl);
        this.f_36238813 = string;
        this.f_07669000 = typeReference;
        this.f_74071043 = string2;
    }

    @Override
    public TypeRewriteRule makeRule() {
        OpticFinder<?> opticFinder = DSL.namedChoice(this.f_74071043, this.getInputSchema().getChoiceType(this.f_07669000, this.f_74071043));
        return this.fixTypeEverywhereTyped(
            this.f_36238813,
            this.getInputSchema().getType(this.f_07669000),
            this.getOutputSchema().getType(this.f_07669000),
            typed -> typed.updateTyped(opticFinder, this.getOutputSchema().getChoiceType(this.f_07669000, this.f_74071043), this::m_25970257)
        );
    }

    protected abstract Typed<?> m_25970257(Typed<?> typed);
}

