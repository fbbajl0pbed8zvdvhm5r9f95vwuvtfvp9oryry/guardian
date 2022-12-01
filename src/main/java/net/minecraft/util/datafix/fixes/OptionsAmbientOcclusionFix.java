package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;

public class OptionsAmbientOcclusionFix extends DataFix {
    public OptionsAmbientOcclusionFix(Schema schema) {
        super(schema, false);
    }

    public TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped("OptionsAmbientOcclusionFix", this.getInputSchema().getType(References.OPTIONS), (typed) -> {
            return typed.update(DSL.remainderFinder(), (dynamic) -> {
                return (Dynamic)DataFixUtils.orElse(dynamic.get("ao").asString().map((string) -> {
                    return dynamic.set("ao", dynamic.createString(updateValue(string)));
                }).result(), dynamic);
            });
        });
    }

    private static String updateValue(String string) {
        String var10000;
        switch (string) {
            case "0":
                var10000 = "false";
                break;
            case "1":
            case "2":
                var10000 = "true";
                break;
            default:
                var10000 = string;
        }

        return var10000;
    }
}

