package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import net.minecraft.network.chat.Component;

public class ItemCustomNameToComponentFix extends DataFix {
    public ItemCustomNameToComponentFix(Schema outputSchema, boolean changesType) {
        super(outputSchema, changesType);
    }

    private Dynamic<?> fixTag(Dynamic<?> tag) {
        Optional<? extends Dynamic<?>> optional = tag.get("display").result();
        if (optional.isPresent()) {
            Dynamic<?> dynamic = (Dynamic<?>)optional.get();
            Optional<String> optional2 = dynamic.get("Name").asString().result();
            if (optional2.isPresent()) {
                dynamic = dynamic.set("Name", dynamic.createString(Component.Serializer.toJson(Component.literal(optional2.get()))));
            } else {
                Optional<String> optional3 = dynamic.get("LocName").asString().result();
                if (optional3.isPresent()) {
                    dynamic = dynamic.set("Name", dynamic.createString(Component.Serializer.toJson(Component.translatable(optional3.get()))));
                    dynamic = dynamic.remove("LocName");
                }
            }

            return tag.set("display", dynamic);
        } else {
            return tag;
        }
    }

    @Override
    public TypeRewriteRule makeRule() {
        Type<?> type = this.getInputSchema().getType(References.ITEM_STACK);
        OpticFinder<?> opticFinder = type.findField("tag");
        return this.fixTypeEverywhereTyped(
            "ItemCustomNameToComponentFix", type, typed -> typed.updateTyped(opticFinder, typedx -> typedx.update(DSL.remainderFinder(), this::fixTag))
        );
    }
}

