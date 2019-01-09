package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import net.minecraft.datafixer.TypeReferences;

public class C_99328020 extends C_44893374 {
    public C_99328020(Schema schema, String string) {
        super(schema, false, "Villager profession data fix (" + string + ")", TypeReferences.ENTITY, string);
    }

    @Override
    protected Typed<?> m_25970257(Typed<?> typed) {
        Dynamic<?> dynamic = typed.get(DSL.remainderFinder());
        return typed.set(
            DSL.remainderFinder(),
            dynamic.remove("Profession")
                .remove("Career")
                .remove("CareerLevel")
                .set(
                    "VillagerData",
                    dynamic.createMap(
                        ImmutableMap.of(
                            dynamic.createString("type"),
                            dynamic.createString("minecraft:plains"),
                            dynamic.createString("profession"),
                            dynamic.createString(m_18515343(dynamic.get("Profession").asInt(0), dynamic.get("Career").asInt(0))),
                            dynamic.createString("level"),
                            DataFixUtils.orElse(dynamic.get("CareerLevel").get(), dynamic.createInt(1))
                        )
                    )
                )
        );
    }

    private static String m_18515343(int i, int j) {
        if (i == 0) {
            if (j == 2) {
                return "minecraft:fisherman";
            } else if (j == 3) {
                return "minecraft:shepherd";
            } else {
                return j == 4 ? "minecraft:fletcher" : "minecraft:farmer";
            }
        } else {
            if (i == 1) {
                return j == 2 ? "minecraft:cartographer" : "minecraft:librarian";
            }

            if (i == 2) {
                return "minecraft:cleric";
            }

            if (i == 3) {
                if (j == 2) {
                    return "minecraft:weaponsmith";
                } else {
                    return j == 3 ? "minecraft:toolsmith" : "minecraft:armorer";
                }
            } else if (i == 4) {
                return j == 2 ? "minecraft:leatherworker" : "minecraft:butcher";
            } else {
                return i == 5 ? "minecraft:nitwit" : "minecraft:none";
            }
        }
    }
}

