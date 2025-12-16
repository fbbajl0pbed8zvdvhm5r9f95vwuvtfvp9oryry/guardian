package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;

public class DebugProfileLookingAtSplitFix extends DataFix {
    public DebugProfileLookingAtSplitFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    @Override
    public TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped(
            "DebugProfileLookingAtSplitFix",
            this.getInputSchema().getType(References.DEBUG_PROFILE),
            input -> input.update(DSL.remainderFinder(), tag -> tag.update("custom", custom -> custom.updateMapValues(pair -> pair.mapFirst(keyDynamic -> {
                String key = keyDynamic.asString("");
                if (key.equals("minecraft:looking_at_block")) {
                    return keyDynamic.createString("minecraft:looking_at_block_state");
                } else {
                    return key.equals("minecraft:looking_at_fluid") ? keyDynamic.createString("minecraft:looking_at_fluid_state") : keyDynamic;
                }
            }))))
        );
    }
}

