package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.function.UnaryOperator;

public class CriteriaRenameFix extends DataFix {
    private final String name;
    private final String advancementId;
    private final UnaryOperator<String> conversions;

    public CriteriaRenameFix(Schema schema, String string, String string2, UnaryOperator<String> unaryOperator) {
        super(schema, false);
        this.name = string;
        this.advancementId = string2;
        this.conversions = unaryOperator;
    }

    protected TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped(this.name, this.getInputSchema().getType(References.ADVANCEMENTS), (typed) -> {
            return typed.update(DSL.remainderFinder(), this::fixAdvancements);
        });
    }

    private Dynamic<?> fixAdvancements(Dynamic<?> dynamic) {
        return dynamic.update(this.advancementId, (dynamicx) -> {
            return dynamicx.update("criteria", (dynamic) -> {
                return dynamic.updateMapValues((pair) -> {
                    return pair.mapFirst((dynamic) -> {
                        return (Dynamic)DataFixUtils.orElse(dynamic.asString().map((string) -> {
                            return dynamic.createString((String)this.conversions.apply(string));
                        }).result(), dynamic);
                    });
                });
            });
        });
    }
}

