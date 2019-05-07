package net.minecraft.unmapped;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.List.ListType;
import java.util.Optional;
import net.minecraft.datafixer.TypeReferences;
import net.minecraft.util.math.MathHelper;

public class C_3030817 extends DataFix {
    private static final int[] f_9252688 = new int[]{0, 10, 50, 100, 150};

    public static int m_1803485(int i) {
        return f_9252688[MathHelper.clamp(i - 1, 0, f_9252688.length - 1)];
    }

    public C_3030817(Schema schema, boolean bl) {
        super(schema, bl);
    }

    @Override
    public TypeRewriteRule makeRule() {
        Type<?> type = this.getInputSchema().getChoiceType(TypeReferences.ENTITY, "minecraft:villager");
        OpticFinder<?> opticFinder = DSL.namedChoice("minecraft:villager", type);
        OpticFinder<?> opticFinder2 = type.findField("Offers");
        Type<?> type2 = opticFinder2.type();
        OpticFinder<?> opticFinder3 = type2.findField("Recipes");
        ListType<?> listType = (ListType<?>)opticFinder3.type();
        OpticFinder<?> opticFinder4 = listType.getElement().finder();
        return this.fixTypeEverywhereTyped(
            "Villager level and xp rebuild",
            this.getInputSchema().getType(TypeReferences.ENTITY),
            typed -> typed.updateTyped(
                opticFinder,
                type,
                typedx -> {
                    Dynamic<?> dynamic = typedx.get(DSL.remainderFinder());
                    int i = dynamic.get("VillagerData").get("level").asNumber().orElse(0).intValue();
                    Typed<?> typed2 = typedx;
                    if (i == 0 || i == 1) {
                        int j = typedx.getOptionalTyped(opticFinder2)
                            .flatMap(typedxx -> typedxx.getOptionalTyped(opticFinder3))
                            .map(typedxx -> typedxx.getAllTyped(opticFinder4).size())
                            .orElse(0);
                        i = MathHelper.clamp(j / 2, 1, 5);
                        if (i > 1) {
                            typed2 = m_5299745(typed2, i);
                        }
                    }

                    Optional<Number> optional = dynamic.get("Xp").asNumber();
                    if (!optional.isPresent()) {
                        typed2 = m_0034080(typed2, i);
                    }

                    return typed2;
                }
            )
        );
    }

    private static Typed<?> m_5299745(Typed<?> typed, int i) {
        return typed.update(DSL.remainderFinder(), dynamic -> dynamic.update("VillagerData", dynamicx -> dynamicx.set("level", dynamicx.createInt(i))));
    }

    private static Typed<?> m_0034080(Typed<?> typed, int i) {
        int j = m_1803485(i);
        return typed.update(DSL.remainderFinder(), dynamic -> dynamic.set("Xp", dynamic.createInt(j)));
    }
}

