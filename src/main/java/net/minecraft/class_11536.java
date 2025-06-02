package net.minecraft;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import net.minecraft.datafixer.TypeReferences;
import net.minecraft.datafixer.fix.ChoiceFix;
import net.minecraft.datafixer.fix.TextFixes;

public class class_11536 extends ChoiceFix {
    private static final List<String> field_61050 = List.of("Text1", "Text2", "Text3", "Text4");

    public class_11536(Schema schema) {
        super(schema, false, "SignTextStrictJsonFix", TypeReferences.BLOCK_ENTITY, "Sign");
    }

    @Override
    protected Typed<?> transform(Typed<?> inputTyped) {
        for (String string : field_61050) {
            OpticFinder<?> opticFinder = inputTyped.getType().findField(string);
            OpticFinder<Pair<String, String>> opticFinder2 = DSL.typeFinder(
                (Type<Pair<String, String>>)this.getInputSchema().getType(TypeReferences.TEXT_COMPONENT)
            );
            inputTyped = inputTyped.updateTyped(opticFinder, typed -> typed.update(opticFinder2, pair -> pair.mapSecond(TextFixes::method_56629)));
        }

        return inputTyped;
    }
}

