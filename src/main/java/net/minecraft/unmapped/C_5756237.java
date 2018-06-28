package net.minecraft.unmapped;

import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.DSL.TypeReference;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TaggedChoice.TaggedChoiceType;

public class C_5756237 extends DataFix {
    private final String f_4514294;
    private final TypeReference f_9862018;

    public C_5756237(Schema schema, String string, TypeReference typeReference) {
        super(schema, true);
        this.f_4514294 = string;
        this.f_9862018 = typeReference;
    }

    @Override
    public TypeRewriteRule makeRule() {
        TaggedChoiceType<?> taggedChoiceType = this.getInputSchema().findChoiceType(this.f_9862018);
        TaggedChoiceType<?> taggedChoiceType2 = this.getOutputSchema().findChoiceType(this.f_9862018);
        return this.m_6308890(this.f_4514294, taggedChoiceType, taggedChoiceType2);
    }

    protected final <K> TypeRewriteRule m_6308890(String string, TaggedChoiceType<K> taggedChoiceType, TaggedChoiceType<?> taggedChoiceType2) {
        if (taggedChoiceType.getKeyType() != taggedChoiceType2.getKeyType()) {
            throw new IllegalStateException("Could not inject: key type is not the same");
        }

        TaggedChoiceType<K> taggedChoiceType3 = (TaggedChoiceType<K>)taggedChoiceType2;
        return this.fixTypeEverywhere(string, taggedChoiceType, taggedChoiceType3, dynamicOps -> pair -> {
            if (!taggedChoiceType3.hasType(pair.getFirst())) {
                throw new IllegalArgumentException(String.format("Unknown type %s in %s ", pair.getFirst(), this.f_9862018));
            } else {
                return pair;
            }
        });
    }
}

