package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;

public class ItemLoreFix extends DataFix {
    public ItemLoreFix(Schema schema, boolean bl) {
        super(schema, bl);
    }

    protected TypeRewriteRule makeRule() {
        Type<?> type = this.getInputSchema().getType(References.ITEM_STACK);
        OpticFinder<?> opticFinder = type.findField("tag");
        return this.fixTypeEverywhereTyped("Item Lore componentize", type, (typed) -> {
            return typed.updateTyped(opticFinder, (typedx) -> {
                return typedx.update(DSL.remainderFinder(), (dynamic) -> {
                    return dynamic.update("display", (dynamicx) -> {
                        return dynamicx.update("Lore", (dynamic) -> {
                            DataResult var10000 = dynamic.asStreamOpt().map(ItemLoreFix::fixLoreList);
                            Objects.requireNonNull(dynamic);
                            return (Dynamic)DataFixUtils.orElse(var10000.map(dynamic::createList).result(), dynamic);
                        });
                    });
                });
            });
        });
    }

    private static <T> Stream<Dynamic<T>> fixLoreList(Stream<Dynamic<T>> stream) {
        return stream.map((dynamic) -> {
            DataResult var10000 = dynamic.asString().map(ItemLoreFix::fixLoreEntry);
            Objects.requireNonNull(dynamic);
            return (Dynamic)DataFixUtils.orElse(var10000.map(dynamic::createString).result(), dynamic);
        });
    }

    private static String fixLoreEntry(String string) {
        return Component.Serializer.toJson(new TextComponent(string));
    }
}

