package net.minecraft.unmapped;

import com.mojang.datafixers.schemas.Schema;
import java.util.Objects;

public class C_98469557 extends C_03796939 {
    public C_98469557(Schema schema, boolean bl) {
        super("EntityTippedArrowFix", schema, bl);
    }

    @Override
    protected String m_42427979(String string) {
        return Objects.equals(string, "TippedArrow") ? "Arrow" : string;
    }
}

