package net.minecraft.unmapped;

import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.util.Pair;
import java.util.Objects;

public class C_98469557 extends C_57468525 {
    public C_98469557(Schema schema, boolean bl) {
        super(schema, bl);
    }

    @Override
    protected String m_97614322() {
        return "EntityTippedArrowFix";
    }

    @Override
    protected Pair<String, Dynamic<?>> m_24876418(String string, Dynamic<?> dynamic) {
        return Pair.of(Objects.equals(string, "TippedArrow") ? "Arrow" : string, dynamic);
    }
}

