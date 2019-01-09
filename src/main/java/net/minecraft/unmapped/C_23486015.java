package net.minecraft.unmapped;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import net.minecraft.datafixer.TypeReferences;

public class C_23486015 extends C_44893374 {
    public C_23486015(Schema schema, boolean bl) {
        super(schema, bl, "BlockEntityBannerColorFix", TypeReferences.BLOCK_ENTITY, "minecraft:banner");
    }

    public Dynamic<?> m_67329639(Dynamic<?> dynamic) {
        dynamic = dynamic.update("Base", dynamicx -> dynamicx.createInt(15 - dynamicx.asInt(0)));
        return dynamic.update(
            "Patterns",
            dynamicx -> DataFixUtils.orElse(
                dynamicx.asStreamOpt()
                    .map(stream -> stream.map(dynamicxx -> dynamicxx.update("Color", dynamicxxx -> dynamicxxx.createInt(15 - dynamicxxx.asInt(0)))))
                    .map(dynamicx::createList),
                dynamicx
            )
        );
    }

    @Override
    protected Typed<?> m_25970257(Typed<?> typed) {
        return typed.update(DSL.remainderFinder(), this::m_67329639);
    }
}

