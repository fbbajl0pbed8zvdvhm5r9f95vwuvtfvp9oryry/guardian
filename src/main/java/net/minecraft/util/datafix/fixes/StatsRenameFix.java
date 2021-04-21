package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

public class StatsRenameFix extends DataFix {
    private final String name;
    private final Map<String, String> renames;

    public StatsRenameFix(Schema schema, String string, Map<String, String> map) {
        super(schema, false);
        this.name = string;
        this.renames = map;
    }

    protected TypeRewriteRule makeRule() {
        Type<?> type = this.getOutputSchema().getType(References.STATS);
        Type<?> type2 = this.getInputSchema().getType(References.STATS);
        OpticFinder<?> opticFinder = type2.findField("stats");
        OpticFinder<?> opticFinder2 = opticFinder.type().findField("minecraft:custom");
        OpticFinder<String> opticFinder3 = NamespacedSchema.namespacedString().finder();
        return this.fixTypeEverywhereTyped(this.name, type2, type, (typed) -> {
            return typed.updateTyped(opticFinder, (typedx) -> {
                return typedx.updateTyped(opticFinder2, (typed) -> {
                    return typed.update(opticFinder3, (string) -> {
                        Iterator var2 = this.renames.entrySet().iterator();

                        Map.Entry entry;
                        do {
                            if (!var2.hasNext()) {
                                return string;
                            }

                            entry = (Map.Entry)var2.next();
                        } while(!string.equals(entry.getKey()));

                        return (String)entry.getValue();
                    });
                });
            });
        });
    }
}

