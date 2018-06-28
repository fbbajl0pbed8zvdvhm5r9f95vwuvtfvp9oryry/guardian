package net.minecraft.unmapped;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.DynamicOps;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.TaggedChoice.TaggedChoiceType;
import com.mojang.datafixers.util.Pair;

public abstract class C_41040413 extends DataFix {
    public C_41040413(Schema schema, boolean bl) {
        super(schema, bl);
    }

    @Override
    public TypeRewriteRule makeRule() {
        TaggedChoiceType<String> taggedChoiceType = (TaggedChoiceType<String>)this.getInputSchema().findChoiceType(DSL.ENTITY);
        TaggedChoiceType<String> taggedChoiceType2 = (TaggedChoiceType<String>)this.getOutputSchema().findChoiceType(DSL.ENTITY);
        return this.fixTypeEverywhere(this.m_97614322(), taggedChoiceType, taggedChoiceType2, dynamicOps -> pair -> {
            String string = pair.getFirst();
            Type<?> type = taggedChoiceType.types().get(string);
            Pair<String, Typed<?>> pair2 = this.m_77350499(string, this.m_37923963(pair.getSecond(), dynamicOps, type));
            Type<?> type2 = taggedChoiceType2.types().get(pair2.getFirst());
            if (!type2.equals(pair2.getSecond().getType(), true)) {
                throw new IllegalStateException(String.format("Dynamic type check failed: %s not equal to %s", type2, pair2.getSecond().getType()));
            } else {
                return Pair.of(pair2.getFirst(), pair2.getSecond().getValue());
            }
        });
    }

    private <A> Typed<A> m_37923963(Object object, DynamicOps<?> dynamicOps, Type<A> type) {
        return new Typed<>(type, dynamicOps, (A)object);
    }

    protected abstract String m_97614322();

    protected abstract Pair<String, Typed<?>> m_77350499(String string, Typed<?> typed);
}

