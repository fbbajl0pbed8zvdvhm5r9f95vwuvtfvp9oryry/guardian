package net.minecraft.unmapped;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.resource.Identifier;
import net.minecraft.world.gen.loot.LootContextParameterSet;
import net.minecraft.world.gen.loot.LootContextParameters;

public class C_70034155 {
    private static final BiMap<Identifier, LootContextParameterSet> f_09963573 = HashBiMap.create();
    public static final LootContextParameterSet f_70667810 = m_77366529("empty", c_06728486 -> {});
    public static final LootContextParameterSet f_44304498 = m_77366529(
        "chest", c_06728486 -> c_06728486.m_30612647(LootContextParameters.POSITION).m_02835065(LootContextParameters.THIS_ENTITY)
    );
    public static final LootContextParameterSet f_13568358 = m_77366529(
        "fishing", c_06728486 -> c_06728486.m_30612647(LootContextParameters.POSITION).m_30612647(LootContextParameters.TOOL)
    );
    public static final LootContextParameterSet f_42410675 = m_77366529(
        "entity",
        c_06728486 -> c_06728486.m_30612647(LootContextParameters.THIS_ENTITY)
            .m_30612647(LootContextParameters.POSITION)
            .m_30612647(LootContextParameters.DAMAGE_SOURCE)
            .m_02835065(LootContextParameters.KILLER_ENTITY)
            .m_02835065(LootContextParameters.DIRECT_KILLER_ENTITY)
            .m_02835065(LootContextParameters.LAST_DAMAGE_PLAYER)
    );
    public static final LootContextParameterSet f_33940570 = m_77366529(
        "gift", c_06728486 -> c_06728486.m_30612647(LootContextParameters.POSITION).m_30612647(LootContextParameters.THIS_ENTITY)
    );
    public static final LootContextParameterSet f_14411575 = m_77366529(
        "advancement_reward", c_06728486 -> c_06728486.m_30612647(LootContextParameters.THIS_ENTITY).m_30612647(LootContextParameters.POSITION)
    );
    public static final LootContextParameterSet f_72543012 = m_77366529(
        "generic",
        c_06728486 -> c_06728486.m_30612647(LootContextParameters.THIS_ENTITY)
            .m_30612647(LootContextParameters.LAST_DAMAGE_PLAYER)
            .m_30612647(LootContextParameters.DAMAGE_SOURCE)
            .m_30612647(LootContextParameters.KILLER_ENTITY)
            .m_30612647(LootContextParameters.DIRECT_KILLER_ENTITY)
            .m_30612647(LootContextParameters.POSITION)
            .m_30612647(LootContextParameters.BLOCK_STATE)
            .m_30612647(LootContextParameters.BLOCK_ENTITY)
            .m_30612647(LootContextParameters.TOOL)
            .m_30612647(LootContextParameters.EXPLOSION_RADIUS)
    );
    public static final LootContextParameterSet f_02220120 = m_77366529(
        "block",
        c_06728486 -> c_06728486.m_30612647(LootContextParameters.BLOCK_STATE)
            .m_30612647(LootContextParameters.POSITION)
            .m_30612647(LootContextParameters.TOOL)
            .m_02835065(LootContextParameters.THIS_ENTITY)
            .m_02835065(LootContextParameters.BLOCK_ENTITY)
            .m_02835065(LootContextParameters.EXPLOSION_RADIUS)
    );

    private static LootContextParameterSet m_77366529(String string, Consumer<LootContextParameterSet.C_06728486> consumer) {
        LootContextParameterSet.C_06728486 c_06728486 = new LootContextParameterSet.C_06728486();
        consumer.accept(c_06728486);
        LootContextParameterSet lootContextParameterSet = c_06728486.m_21287368();
        Identifier identifier = new Identifier(string);
        LootContextParameterSet lootContextParameterSet2 = f_09963573.put(identifier, lootContextParameterSet);
        if (lootContextParameterSet2 != null) {
            throw new IllegalStateException("Loot table parameter set " + identifier + " is already registered");
        } else {
            return lootContextParameterSet;
        }
    }

    @Nullable
    public static LootContextParameterSet m_90853955(Identifier identifier) {
        return f_09963573.get(identifier);
    }

    @Nullable
    public static Identifier m_20842723(LootContextParameterSet lootContextParameterSet) {
        return f_09963573.inverse().get(lootContextParameterSet);
    }
}

