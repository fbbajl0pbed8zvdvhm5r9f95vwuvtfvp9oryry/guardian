package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import java.util.Objects;
import net.minecraft.unmapped.C_1743393;

public class HorseSplitFix extends C_1743393 {
    public HorseSplitFix(Schema schema, boolean bl) {
        super(schema, bl);
    }

    @Override
    protected String m_3451345() {
        return "EntityHorseSplitFix";
    }

    @Override
    protected Pair<String, Typed<?>> m_7154868(String string, Typed<?> typed) {
        Dynamic<?> dynamic = typed.get(DSL.remainderFinder());
        if (Objects.equals("EntityHorse", string)) {
            int i = dynamic.getInt("Type");
            String string2;
            switch (i) {
                case 0:
                default:
                    string2 = "Horse";
                    break;
                case 1:
                    string2 = "Donkey";
                    break;
                case 2:
                    string2 = "Mule";
                    break;
                case 3:
                    string2 = "ZombieHorse";
                    break;
                case 4:
                    string2 = "SkeletonHorse";
            }

            dynamic.remove("Type");
            Type<?> type = this.getOutputSchema().findChoiceType(DSL.ENTITY).types().get(string2);
            return Pair.of(string2, type.readTyped(typed.write()).getSecond().orElseThrow(() -> new IllegalStateException("Could not parse the new horse")));
        } else {
            return Pair.of(string, typed);
        }
    }
}

