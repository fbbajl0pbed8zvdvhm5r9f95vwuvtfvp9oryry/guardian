package net.minecraft.unmapped;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import net.minecraft.datafixer.TypeReferences;

public class C_5420043 extends C_6128795 {
    public C_5420043(Schema schema, boolean bl) {
        super(schema, bl, "EntityWolfColorFix", TypeReferences.ENTITY, "minecraft:wolf");
    }

    public Dynamic<?> m_4092322(Dynamic<?> dynamic) {
        return dynamic.update("CollarColor", dynamicx -> dynamicx.createByte((byte)(15 - dynamicx.getNumberValue(0).intValue())));
    }

    @Override
    protected Typed<?> m_1233574(Typed<?> typed) {
        return typed.update(DSL.remainderFinder(), this::m_4092322);
    }
}

