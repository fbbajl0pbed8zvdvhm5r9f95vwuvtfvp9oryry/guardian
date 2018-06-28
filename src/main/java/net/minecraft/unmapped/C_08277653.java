package net.minecraft.unmapped;

import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.DSL.TypeReference;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TaggedChoice.TaggedChoiceType;

public class C_08277653 extends DataFix {
    private final String f_32715690;
    private final TypeReference f_30441918;

    public C_08277653(Schema schema, String string, TypeReference typeReference) {
        super(schema, true);
        this.f_32715690 = string;
        this.f_30441918 = typeReference;
    }

    @Override
    public TypeRewriteRule makeRule() {
        TaggedChoiceType<?> taggedChoiceType = this.getInputSchema().findChoiceType(this.f_30441918);
        TaggedChoiceType<?> taggedChoiceType2 = this.getOutputSchema().findChoiceType(this.f_30441918);
        return this.m_58719120(this.f_32715690, taggedChoiceType, taggedChoiceType2);
    }

    protected final <K> TypeRewriteRule m_58719120(String string, TaggedChoiceType<K> taggedChoiceType, TaggedChoiceType<?> taggedChoiceType2) {
        if (taggedChoiceType.getKeyType() != taggedChoiceType2.getKeyType()) {
            throw new IllegalStateException("Could not inject: key type is not the same");
        }

        TaggedChoiceType<K> taggedChoiceType3 = (TaggedChoiceType<K>)taggedChoiceType2;
        return this.fixTypeEverywhere(string, taggedChoiceType, taggedChoiceType3, dynamicOps -> pair -> {
            if (!taggedChoiceType3.hasType(pair.getFirst())) {
                throw new IllegalArgumentException(String.format("Unknown type %s in %s ", pair.getFirst(), this.f_30441918));
            } else {
                return pair;
            }
        });
    }
}

