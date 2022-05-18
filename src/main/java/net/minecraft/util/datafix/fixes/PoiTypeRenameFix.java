package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Stream;

public class PoiTypeRenameFix extends AbstractPoiSectionFix {
    private final Function<String, String> renamer;

    public PoiTypeRenameFix(Schema schema, String string, Function<String, String> function) {
        super(schema, string);
        this.renamer = function;
    }

    protected <T> Stream<Dynamic<T>> processRecords(Stream<Dynamic<T>> stream) {
        return stream.map((dynamic) -> {
            return dynamic.update("type", (dynamicx) -> {
                DataResult var10000 = dynamicx.asString().map(this.renamer);
                Objects.requireNonNull(dynamicx);
                return (Dynamic)DataFixUtils.orElse(var10000.map(dynamicx::createString).result(), dynamicx);
            });
        });
    }
}

