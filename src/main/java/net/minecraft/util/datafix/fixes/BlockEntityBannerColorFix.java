package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import java.util.Optional;

public class BlockEntityBannerColorFix extends NamedEntityFix {
    public BlockEntityBannerColorFix(Schema schema, boolean bl) {
        super(schema, bl, "BlockEntityBannerColorFix", References.BLOCK_ENTITY, "minecraft:banner");
    }

    public Dynamic<?> fixTag(Dynamic<?> dynamic) {
        dynamic = dynamic.update("Base", (dynamicx) -> {
            return dynamicx.createInt(15 - dynamicx.asInt(0));
        });
        dynamic = dynamic.update("Patterns", (dynamicx) -> {
            Optional var10000 = dynamicx.asStreamOpt().map((stream) -> {
                return stream.map((dynamic) -> {
                    return dynamic.update("Color", (dynamicx) -> {
                        return dynamicx.createInt(15 - dynamicx.asInt(0));
                    });
                });
            });
            dynamicx.getClass();
            return (Dynamic)DataFixUtils.orElse(var10000.map(dynamicx::createList), dynamicx);
        });
        return dynamic;
    }

    protected Typed<?> fix(Typed<?> typed) {
        return typed.update(DSL.remainderFinder(), this::fixTag);
    }
}

