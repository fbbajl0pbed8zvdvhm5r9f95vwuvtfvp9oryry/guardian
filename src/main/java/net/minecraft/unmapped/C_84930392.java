package net.minecraft.unmapped;

import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.DSL.TypeReference;
import com.mojang.datafixers.schemas.Schema;

public class C_84930392 extends DataFix {
    private final String f_03973286;
    private final TypeReference f_43226004;

    public C_84930392(Schema schema, String string, TypeReference typeReference) {
        super(schema, true);
        this.f_03973286 = string;
        this.f_43226004 = typeReference;
    }

    @Override
    protected TypeRewriteRule makeRule() {
        return this.writeAndRead(this.f_03973286, this.getInputSchema().getType(this.f_43226004), this.getOutputSchema().getType(this.f_43226004));
    }
}

