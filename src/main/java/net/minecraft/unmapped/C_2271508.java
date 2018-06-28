package net.minecraft.unmapped;

import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.DSL.TypeReference;
import com.mojang.datafixers.schemas.Schema;

public class C_2271508 extends DataFix {
    private final String f_5077246;
    private final TypeReference f_6440782;

    public C_2271508(Schema schema, String string, TypeReference typeReference) {
        super(schema, true);
        this.f_5077246 = string;
        this.f_6440782 = typeReference;
    }

    @Override
    protected TypeRewriteRule makeRule() {
        return this.writeAndRead(this.f_5077246, this.getInputSchema().getType(this.f_6440782), this.getOutputSchema().getType(this.f_6440782));
    }
}

