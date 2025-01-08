package net.minecraft.datafixer.fix;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.DSL.TypeReference;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;
import net.minecraft.datafixer.FixUtil;
import net.minecraft.util.Util;

public abstract class ChoiceWriteReadFix extends DataFix {
    private final String name;
    private final String choiceName;
    private final TypeReference type;

    public ChoiceWriteReadFix(Schema schema, boolean bl, String string, TypeReference typeReference, String string2) {
        super(schema, bl);
        this.name = string;
        this.type = typeReference;
        this.choiceName = string2;
    }

    @Override
    public TypeRewriteRule makeRule() {
        Type<?> type = this.getInputSchema().getType(this.type);
        Type<?> type2 = this.getInputSchema().getChoiceType(this.type, this.choiceName);
        Type<?> type3 = this.getOutputSchema().getType(this.type);
        Type<?> type4 = this.getOutputSchema().getChoiceType(this.type, this.choiceName);
        OpticFinder<?> opticFinder = DSL.namedChoice(this.choiceName, type2);
        Type<?> type5 = FixUtil.withTypeChanged(type2, type, type3);
        return this.makeRule(type, type3, opticFinder, type4, type5);
    }

    private <S, T, A, B> TypeRewriteRule makeRule(
        Type<S> inputType, Type<T> outputType, OpticFinder<A> opticFinder, Type<B> outputSubtype, Type<?> rewrittenType
    ) {
        return this.fixTypeEverywhere(this.name, inputType, outputType, dynamicOps -> input -> {
            Typed<S> typed = new Typed<>(inputType, dynamicOps, input);
            return (T)typed.update(opticFinder, outputSubtype, object -> {
                Typed<A> typedx = new Typed<>((Type<A>)rewrittenType, dynamicOps, object);
                return Util.apply(typedx, outputSubtype, this::transform).getValue();
            }).getValue();
        });
    }

    protected abstract <T> Dynamic<T> transform(Dynamic<T> data);
}

