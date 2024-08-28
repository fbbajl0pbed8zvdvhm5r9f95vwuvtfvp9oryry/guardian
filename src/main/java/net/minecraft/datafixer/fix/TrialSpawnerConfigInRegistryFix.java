package net.minecraft.datafixer.fix;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import java.util.Optional;
import net.minecraft.class_10163$class_10164;
import net.minecraft.datafixer.TypeReferences;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtOps;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;

public class TrialSpawnerConfigInRegistryFix extends ChoiceFix {
    private static final Logger LOGGER = LogUtils.getLogger();

    public TrialSpawnerConfigInRegistryFix(Schema outputSchema) {
        super(outputSchema, false, "TrialSpawnerConfigInRegistryFix", TypeReferences.BLOCK_ENTITY, "minecraft:trial_spawner");
    }

    public Dynamic<?> method_62996(Dynamic<NbtElement> dynamic) {
        Optional<Dynamic<NbtElement>> optional = dynamic.get("normal_config").result();
        if (optional.isEmpty()) {
            return dynamic;
        }

        Optional<Dynamic<NbtElement>> optional2 = dynamic.get("ominous_config").result();
        if (optional2.isEmpty()) {
            return dynamic;
        }

        Identifier identifier = class_10163$class_10164.field_53971.get(Pair.of(optional.get(), optional2.get()));
        return identifier == null
            ? dynamic
            : dynamic.set("normal_config", dynamic.createString(identifier.withSuffixedPath("/normal").toString()))
                .set("ominous_config", dynamic.createString(identifier.withSuffixedPath("/ominous").toString()));
    }

    @Override
    protected Typed<?> transform(Typed<?> inputTyped) {
        return inputTyped.update(DSL.remainderFinder(), dynamic -> {
            DynamicOps<?> dynamicOps = dynamic.getOps();
            Dynamic<?> dynamic2 = this.method_62996(dynamic.convert(NbtOps.INSTANCE));
            return dynamic2.convert(dynamicOps);
        });
    }
}

