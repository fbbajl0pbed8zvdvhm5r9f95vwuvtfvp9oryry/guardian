package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.util.Pair;

public class ItemStackUUIDFix extends AbstractUUIDFix {
    public ItemStackUUIDFix(Schema schema) {
        super(schema, References.ITEM_STACK);
    }

    public TypeRewriteRule makeRule() {
        OpticFinder<Pair<String, String>> opticFinder = DSL.fieldFinder("id", DSL.named(References.ITEM_NAME.typeName(), DSL.namespacedString()));
        return this.fixTypeEverywhereTyped("ItemStackUUIDFix", this.getInputSchema().getType(this.typeReference), (typed) -> {
            if ((Boolean)typed.getOptional(opticFinder).map((pair) -> {
                return "minecraft:player_head".equals(pair.getSecond());
            }).orElse(false)) {
                OpticFinder<?> opticFinder2 = typed.getType().findField("tag");
                return typed.updateTyped(opticFinder2, (typedx) -> {
                    return typedx.update(DSL.remainderFinder(), (dynamic) -> {
                        return dynamic.update("SkullOwner", (dynamicx) -> {
                            return (Dynamic)replaceUUIDString(dynamicx, "Id", "Id").orElse(dynamicx);
                        });
                    });
                });
            } else {
                return typed;
            }
        });
    }
}

