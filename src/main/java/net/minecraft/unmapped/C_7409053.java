package net.minecraft.unmapped;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import java.util.Optional;
import net.minecraft.datafixer.TypeReferences;

public class C_7409053 extends C_6128795 {
    public C_7409053(Schema schema, boolean bl) {
        super(schema, bl, "OminousBannerBlockEntityRenameFix", TypeReferences.BLOCK_ENTITY, "minecraft:banner");
    }

    @Override
    protected Typed<?> m_1233574(Typed<?> typed) {
        return typed.update(DSL.remainderFinder(), this::m_9196251);
    }

    private Dynamic<?> m_9196251(Dynamic<?> dynamic) {
        Optional<String> optional = dynamic.get("CustomName").asString();
        if (optional.isPresent()) {
            String string = optional.get();
            string = string.replace("\"translate\":\"block.minecraft.illager_banner\"", "\"translate\":\"block.minecraft.ominous_banner\"");
            return dynamic.set("CustomName", dynamic.createString(string));
        } else {
            return dynamic;
        }
    }
}

