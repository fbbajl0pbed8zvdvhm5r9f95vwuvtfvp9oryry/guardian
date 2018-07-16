package net.minecraft.unmapped;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.TaggedChoice.TaggedChoiceType;
import com.mojang.datafixers.util.Pair;
import java.util.Objects;
import net.minecraft.datafixer.TypeReferences;

public abstract class C_03796939 extends DataFix {
    private final String f_92955832;

    public C_03796939(String string, Schema schema, boolean bl) {
        super(schema, bl);
        this.f_92955832 = string;
    }

    @Override
    public TypeRewriteRule makeRule() {
        TaggedChoiceType<String> taggedChoiceType = (TaggedChoiceType<String>)this.getInputSchema().findChoiceType(TypeReferences.ENTITY);
        TaggedChoiceType<String> taggedChoiceType2 = (TaggedChoiceType<String>)this.getOutputSchema().findChoiceType(TypeReferences.ENTITY);
        Type<Pair<String, String>> type = DSL.named(TypeReferences.ENTITY_NAME.typeName(), DSL.namespacedString());
        if (!Objects.equals(this.getOutputSchema().getType(TypeReferences.ENTITY_NAME), type)) {
            throw new IllegalStateException("Entity name type is not what was expected.");
        } else {
            return TypeRewriteRule.seq(
                this.fixTypeEverywhere(this.f_92955832, taggedChoiceType, taggedChoiceType2, dynamicOps -> pair -> pair.mapFirst(string -> {
                    String string2 = this.m_42427979(string);
                    Type<?> typex = taggedChoiceType.types().get(string);
                    Type<?> type2 = taggedChoiceType2.types().get(string2);
                    if (!type2.equals(typex, true, true)) {
                        throw new IllegalStateException(String.format("Dynamic type check failed: %s not equal to %s", type2, typex));
                    } else {
                        return string2;
                    }
                })), this.fixTypeEverywhere(this.f_92955832 + " for entity name", type, dynamicOps -> pair -> pair.mapSecond(this::m_42427979))
            );
        }
    }

    protected abstract String m_42427979(String string);
}

