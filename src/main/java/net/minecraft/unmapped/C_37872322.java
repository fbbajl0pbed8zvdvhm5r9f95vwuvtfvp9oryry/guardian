package net.minecraft.unmapped;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import net.minecraft.datafixer.TypeReferences;

public class C_37872322 extends C_44893374 {
    public C_37872322(Schema schema, boolean bl) {
        super(schema, bl, "EntityWolfColorFix", TypeReferences.ENTITY, "minecraft:wolf");
    }

    public Dynamic<?> m_27539649(Dynamic<?> dynamic) {
        return dynamic.update("CollarColor", dynamicx -> dynamicx.createByte((byte)(15 - dynamicx.getNumberValue(0).intValue())));
    }

    @Override
    protected Typed<?> m_25970257(Typed<?> typed) {
        return typed.update(DSL.remainderFinder(), this::m_27539649);
    }
}

