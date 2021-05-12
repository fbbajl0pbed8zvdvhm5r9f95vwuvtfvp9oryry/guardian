package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Objects;
import java.util.Optional;

public class GossipUUIDFix extends NamedEntityFix {
    public GossipUUIDFix(Schema schema, String string) {
        super(schema, false, "Gossip for for " + string, References.ENTITY, string);
    }

    protected Typed<?> fix(Typed<?> typed) {
        return typed.update(DSL.remainderFinder(), (dynamic) -> {
            return dynamic.update("Gossips", (dynamicx) -> {
                Optional var10000 = dynamicx.asStreamOpt().result().map((stream) -> {
                    return stream.map((dynamic) -> {
                        return (Dynamic)AbstractUUIDFix.replaceUUIDLeastMost(dynamic, "Target", "Target").orElse(dynamic);
                    });
                });
                Objects.requireNonNull(dynamicx);
                return (Dynamic)DataFixUtils.orElse(var10000.map(dynamicx::createList), dynamicx);
            });
        });
    }
}

