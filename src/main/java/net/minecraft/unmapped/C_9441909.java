package net.minecraft.unmapped;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import net.minecraft.datafixer.TypeReferences;

public class C_9441909 extends C_6128795 {
    public C_9441909(Schema schema, boolean bl) {
        super(schema, bl, "BlockEntityBannerColorFix", TypeReferences.BLOCK_ENTITY, "minecraft:banner");
    }

    public Dynamic<?> m_9888902(Dynamic<?> dynamic) {
        dynamic = dynamic.update("Base", dynamicx -> dynamicx.createInt(15 - dynamicx.getNumberValue(0).intValue()));
        return dynamic.update(
            "Patterns",
            dynamicx -> DataFixUtils.orElse(
                dynamicx.getStream()
                    .map(
                        stream -> stream.map(
                            dynamicxx -> dynamicxx.update("Color", dynamicxxx -> dynamicxxx.createInt(15 - dynamicxxx.getNumberValue(0).intValue()))
                        )
                    )
                    .map(dynamicx::createList),
                dynamicx
            )
        );
    }

    @Override
    protected Typed<?> m_1233574(Typed<?> typed) {
        return typed.update(DSL.remainderFinder(), this::m_9888902);
    }
}

