package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import java.util.Objects;

public class BlockEntityBannerColorFix extends NamedEntityFix {
    public BlockEntityBannerColorFix(Schema schema, boolean bl) {
        super(schema, bl, "BlockEntityBannerColorFix", References.BLOCK_ENTITY, "minecraft:banner");
    }

    public Dynamic<?> fixTag(Dynamic<?> dynamic) {
        dynamic = dynamic.update("Base", (dynamicx) -> {
            return dynamicx.createInt(15 - dynamicx.asInt(0));
        });
        dynamic = dynamic.update("Patterns", (dynamicx) -> {
            DataResult var10000 = dynamicx.asStreamOpt().map((stream) -> {
                return stream.map((dynamic) -> {
                    return dynamic.update("Color", (dynamicx) -> {
                        return dynamicx.createInt(15 - dynamicx.asInt(0));
                    });
                });
            });
            Objects.requireNonNull(dynamicx);
            return (Dynamic)DataFixUtils.orElse(var10000.map(dynamicx::createList).result(), dynamicx);
        });
        return dynamic;
    }

    protected Typed<?> fix(Typed<?> typed) {
        return typed.update(DSL.remainderFinder(), this::fixTag);
    }
}

