package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.util.Pair;
import java.util.Objects;
import net.minecraft.unmapped.C_57468525;

public class ElderGuardianSplitFix extends C_57468525 {
    public ElderGuardianSplitFix(Schema schema, boolean bl) {
        super(schema, bl);
    }

    @Override
    protected String m_97614322() {
        return "EntityElderGuardianSplitFix";
    }

    @Override
    protected Pair<String, Dynamic<?>> m_24876418(String string, Dynamic<?> dynamic) {
        return Pair.of(Objects.equals(string, "Guardian") && dynamic.getBoolean("Elder") ? "ElderGuardian" : string, dynamic);
    }
}

