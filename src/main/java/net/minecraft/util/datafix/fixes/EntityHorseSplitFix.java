package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import java.util.Objects;

public class EntityHorseSplitFix extends EntityRenameFix {
    public EntityHorseSplitFix(Schema schema, boolean bl) {
        super("EntityHorseSplitFix", schema, bl);
    }

    protected Pair<String, Typed<?>> fix(String string, Typed<?> typed) {
        Dynamic<?> dynamic = (Dynamic)typed.get(DSL.remainderFinder());
        if (Objects.equals("EntityHorse", string)) {
            int i = dynamic.get("Type").asInt(0);
            String string6;
            switch (i) {
                case 0:
                default:
                    string6 = "Horse";
                    break;
                case 1:
                    string6 = "Donkey";
                    break;
                case 2:
                    string6 = "Mule";
                    break;
                case 3:
                    string6 = "ZombieHorse";
                    break;
                case 4:
                    string6 = "SkeletonHorse";
            }

            dynamic.remove("Type");
            Type<?> type = (Type)this.getOutputSchema().findChoiceType(References.ENTITY).types().get(string6);
            DataResult var10001 = typed.write();
            Objects.requireNonNull(type);
            return Pair.of(string6, (Typed)((Pair)var10001.flatMap(type::readTyped).result().orElseThrow(() -> {
                return new IllegalStateException("Could not parse the new horse");
            })).getFirst());
        } else {
            return Pair.of(string, typed);
        }
    }
}

