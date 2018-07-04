package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import net.minecraft.datafixer.TypeReferences;
import net.minecraft.unmapped.C_44893374;

public class ShulkerColorFix extends C_44893374 {
    public ShulkerColorFix(Schema schema, boolean bl) {
        super(schema, bl, "EntityShulkerColorFix", TypeReferences.ENTITY, "minecraft:shulker");
    }

    public Dynamic<?> m_16121039(Dynamic<?> dynamic) {
        return !dynamic.get("Color").map(Dynamic::getNumberValue).isPresent() ? dynamic.set("Color", dynamic.createByte((byte)10)) : dynamic;
    }

    @Override
    protected Typed<?> m_25970257(Typed<?> typed) {
        return typed.update(DSL.remainderFinder(), this::m_16121039);
    }
}

