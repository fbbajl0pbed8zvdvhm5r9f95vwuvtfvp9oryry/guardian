package net.minecraft.unmapped;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import net.minecraft.datafixer.TypeReferences;

public class C_12380576 extends C_44893374 {
    public C_12380576(Schema schema, boolean bl) {
        super(schema, bl, "EntityItemFrameDirectionFix", TypeReferences.ENTITY, "minecraft:item_frame");
    }

    public Dynamic<?> m_30138046(Dynamic<?> dynamic) {
        return dynamic.set("Facing", dynamic.createByte(m_20508267(dynamic.get("Facing").asByte((byte)0))));
    }

    @Override
    protected Typed<?> m_25970257(Typed<?> typed) {
        return typed.update(DSL.remainderFinder(), this::m_30138046);
    }

    private static byte m_20508267(byte b) {
        switch (b) {
            case 0:
                return 3;
            case 1:
                return 4;
            case 2:
            default:
                return 2;
            case 3:
                return 5;
        }
    }
}

