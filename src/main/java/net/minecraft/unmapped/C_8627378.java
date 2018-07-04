package net.minecraft.unmapped;

import com.mojang.datafixers.schemas.Schema;
import java.util.Objects;

public class C_8627378 extends C_7825919 {
    public C_8627378(Schema schema, boolean bl) {
        super("EntityTippedArrowFix", schema, bl);
    }

    @Override
    protected String m_4199826(String string) {
        return Objects.equals(string, "TippedArrow") ? "Arrow" : string;
    }
}

