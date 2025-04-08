package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import java.util.Optional;
import java.util.Set;
import net.minecraft.Util;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

public class ItemRemoveBlockEntityTagFix extends DataFix {
    private final Set<String> blockEntityIdsToDrop;

    public ItemRemoveBlockEntityTagFix(Schema schema, Set<String> set) {
        super(schema, true);
        this.blockEntityIdsToDrop = set;
    }

    @Override
    public TypeRewriteRule makeRule() {
        Type<?> type = this.getInputSchema().getType(References.ITEM_STACK);
        OpticFinder<?> opticFinder = type.findField("tag");
        OpticFinder<?> opticFinder2 = opticFinder.type().findField("BlockEntityTag");
        OpticFinder<String> opticFinder3 = DSL.fieldFinder("id", NamespacedSchema.namespacedString());
        return TypeRewriteRule.seq(
            this.fixTypeEverywhereTyped(
                "ItemRemoveBlockEntityTagFix",
                type,
                typed -> typed.updateTyped(
                    opticFinder,
                    typedx -> {
                        Optional<? extends Typed<?>> optional = typedx.getOptionalTyped(opticFinder2);
                        if (optional.isEmpty()) {
                            return typedx;
                        }

                        String string = optional.get().getOptional(opticFinder3).orElse("");
                        return !this.blockEntityIdsToDrop.contains(string)
                            ? typedx
                            : Util.writeAndReadTypedOrThrow(typedx, opticFinder.type(), dynamic -> dynamic.remove("BlockEntityTag"));
                    }
                )
            ),
            this.convertUnchecked(
                "ItemRemoveBlockEntityTagFix - update block entity type",
                this.getInputSchema().getType(References.BLOCK_ENTITY),
                this.getOutputSchema().getType(References.BLOCK_ENTITY)
            )
        );
    }
}

