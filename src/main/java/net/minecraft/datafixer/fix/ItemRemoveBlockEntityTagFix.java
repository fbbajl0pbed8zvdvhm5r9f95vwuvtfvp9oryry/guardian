package net.minecraft.datafixer.fix;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import java.util.Optional;
import java.util.Set;
import net.minecraft.datafixer.TypeReferences;
import net.minecraft.datafixer.schema.IdentifierNormalizingSchema;
import net.minecraft.util.Util;

public class ItemRemoveBlockEntityTagFix extends DataFix {
    private final Set<String> itemIds;

    public ItemRemoveBlockEntityTagFix(Schema outputSchema, Set<String> itemIds) {
        super(outputSchema, true);
        this.itemIds = itemIds;
    }

    @Override
    public TypeRewriteRule makeRule() {
        Type<?> type = this.getInputSchema().getType(TypeReferences.ITEM_STACK);
        OpticFinder<?> opticFinder = type.findField("tag");
        OpticFinder<?> opticFinder2 = opticFinder.type().findField("BlockEntityTag");
        OpticFinder<String> opticFinder3 = DSL.fieldFinder("id", IdentifierNormalizingSchema.getIdentifierType());
        return TypeRewriteRule.seq(
            this.fixTypeEverywhereTyped("ItemRemoveBlockEntityTagFix", type, typed -> typed.updateTyped(opticFinder, typedx -> {
                Optional<? extends Typed<?>> optional = typedx.getOptionalTyped(opticFinder2);
                if (optional.isEmpty()) {
                    return typedx;
                }

                String string = optional.get().getOptional(opticFinder3).orElse("");
                return !this.itemIds.contains(string) ? typedx : Util.apply(typedx, opticFinder.type(), dynamic -> dynamic.remove("BlockEntityTag"));
            })),
            this.convertUnchecked(
                "ItemRemoveBlockEntityTagFix - update block entity type",
                this.getInputSchema().getType(TypeReferences.BLOCK_ENTITY),
                this.getOutputSchema().getType(TypeReferences.BLOCK_ENTITY)
            )
        );
    }
}

