package net.minecraft.unmapped;

import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.DynamicOps;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.TaggedChoice.TaggedChoiceType;
import com.mojang.datafixers.util.Pair;
import net.minecraft.datafixer.TypeReferences;

public abstract class C_1743393 extends DataFix {
    protected final String f_5178450;

    public C_1743393(String string, Schema schema, boolean bl) {
        super(schema, bl);
        this.f_5178450 = string;
    }

    @Override
    public TypeRewriteRule makeRule() {
        TaggedChoiceType<String> taggedChoiceType = (TaggedChoiceType<String>)this.getInputSchema().findChoiceType(TypeReferences.ENTITY);
        TaggedChoiceType<String> taggedChoiceType2 = (TaggedChoiceType<String>)this.getOutputSchema().findChoiceType(TypeReferences.ENTITY);
        return this.fixTypeEverywhere(this.f_5178450, taggedChoiceType, taggedChoiceType2, dynamicOps -> pair -> {
            String string = pair.getFirst();
            Type<?> type = taggedChoiceType.types().get(string);
            Pair<String, Typed<?>> pair2 = this.m_7154868(string, this.m_2642680(pair.getSecond(), dynamicOps, type));
            Type<?> type2 = taggedChoiceType2.types().get(pair2.getFirst());
            if (!type2.equals(pair2.getSecond().getType(), true, true)) {
                throw new IllegalStateException(String.format("Dynamic type check failed: %s not equal to %s", type2, pair2.getSecond().getType()));
            } else {
                return Pair.of(pair2.getFirst(), pair2.getSecond().getValue());
            }
        });
    }

    private <A> Typed<A> m_2642680(Object object, DynamicOps<?> dynamicOps, Type<A> type) {
        return new Typed<>(type, dynamicOps, (A)object);
    }

    protected abstract Pair<String, Typed<?>> m_7154868(String string, Typed<?> typed);
}

