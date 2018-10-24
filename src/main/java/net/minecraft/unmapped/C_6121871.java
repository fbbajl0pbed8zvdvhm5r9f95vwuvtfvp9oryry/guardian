package net.minecraft.unmapped;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import java.util.stream.Stream;
import net.minecraft.datafixer.TypeReferences;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

public class C_6121871 extends DataFix {
    public C_6121871(Schema schema, boolean bl) {
        super(schema, bl);
    }

    @Override
    protected TypeRewriteRule makeRule() {
        Type<?> type = this.getInputSchema().getType(TypeReferences.ITEM_STACK);
        OpticFinder<?> opticFinder = type.findField("tag");
        return this.fixTypeEverywhereTyped(
            "Item Lore componentize",
            type,
            typed -> typed.updateTyped(
                opticFinder,
                typedx -> typedx.update(
                    DSL.remainderFinder(),
                    dynamic -> dynamic.update(
                        "display",
                        dynamicx -> dynamicx.update(
                            "Lore", dynamicxx -> DataFixUtils.orElse(dynamicxx.getStream().map(C_6121871::m_4158745).map(dynamicxx::createList), dynamicxx)
                        )
                    )
                )
            )
        );
    }

    private static <T> Stream<Dynamic<T>> m_4158745(Stream<Dynamic<T>> stream) {
        return stream.map(dynamic -> DataFixUtils.orElse(dynamic.getStringValue().map(C_6121871::m_0812004).map(dynamic::createString), dynamic));
    }

    private static String m_0812004(String string) {
        return Text.Serializer.toJson(new LiteralText(string));
    }
}

