package net.minecraft.unmapped;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.resource.Identifier;
import net.minecraft.world.gen.loot.LootContextParameterSet;
import net.minecraft.world.gen.loot.LootContextParameters;

public class C_8477337 {
    private static final BiMap<Identifier, LootContextParameterSet> f_2211198 = HashBiMap.create();
    public static final LootContextParameterSet f_4739272 = m_5625421("empty", c_9449823 -> {});
    public static final LootContextParameterSet f_7167505 = m_5625421(
        "chest", c_9449823 -> c_9449823.m_0320956(LootContextParameters.POSITION).m_5367229(LootContextParameters.THIS_ENTITY)
    );
    public static final LootContextParameterSet f_7143492 = m_5625421(
        "fishing", c_9449823 -> c_9449823.m_0320956(LootContextParameters.POSITION).m_0320956(LootContextParameters.TOOL)
    );
    public static final LootContextParameterSet f_0647671 = m_5625421(
        "entity",
        c_9449823 -> c_9449823.m_0320956(LootContextParameters.THIS_ENTITY)
            .m_0320956(LootContextParameters.POSITION)
            .m_0320956(LootContextParameters.DAMAGE_SOURCE)
            .m_5367229(LootContextParameters.KILLER_ENTITY)
            .m_5367229(LootContextParameters.DIRECT_KILLER_ENTITY)
            .m_5367229(LootContextParameters.LAST_DAMAGE_PLAYER)
    );
    public static final LootContextParameterSet f_5333490 = m_5625421(
        "gift", c_9449823 -> c_9449823.m_0320956(LootContextParameters.POSITION).m_0320956(LootContextParameters.THIS_ENTITY)
    );
    public static final LootContextParameterSet f_0810601 = m_5625421(
        "advancement_reward", c_9449823 -> c_9449823.m_0320956(LootContextParameters.THIS_ENTITY).m_0320956(LootContextParameters.POSITION)
    );
    public static final LootContextParameterSet f_0783576 = m_5625421(
        "generic",
        c_9449823 -> c_9449823.m_0320956(LootContextParameters.THIS_ENTITY)
            .m_0320956(LootContextParameters.LAST_DAMAGE_PLAYER)
            .m_0320956(LootContextParameters.DAMAGE_SOURCE)
            .m_0320956(LootContextParameters.KILLER_ENTITY)
            .m_0320956(LootContextParameters.DIRECT_KILLER_ENTITY)
            .m_0320956(LootContextParameters.POSITION)
            .m_0320956(LootContextParameters.BLOCK_STATE)
            .m_0320956(LootContextParameters.BLOCK_ENTITY)
            .m_0320956(LootContextParameters.TOOL)
            .m_0320956(LootContextParameters.EXPLOSION_RADIUS)
    );
    public static final LootContextParameterSet f_6098315 = m_5625421(
        "block",
        c_9449823 -> c_9449823.m_0320956(LootContextParameters.BLOCK_STATE)
            .m_0320956(LootContextParameters.POSITION)
            .m_0320956(LootContextParameters.TOOL)
            .m_5367229(LootContextParameters.THIS_ENTITY)
            .m_5367229(LootContextParameters.BLOCK_ENTITY)
            .m_5367229(LootContextParameters.EXPLOSION_RADIUS)
    );

    private static LootContextParameterSet m_5625421(String string, Consumer<LootContextParameterSet.C_9449823> consumer) {
        LootContextParameterSet.C_9449823 c_9449823 = new LootContextParameterSet.C_9449823();
        consumer.accept(c_9449823);
        LootContextParameterSet lootContextParameterSet = c_9449823.m_1400296();
        Identifier identifier = new Identifier(string);
        LootContextParameterSet lootContextParameterSet2 = f_2211198.put(identifier, lootContextParameterSet);
        if (lootContextParameterSet2 != null) {
            throw new IllegalStateException("Loot table parameter set " + identifier + " is already registered");
        } else {
            return lootContextParameterSet;
        }
    }

    @Nullable
    public static LootContextParameterSet m_7489265(Identifier identifier) {
        return f_2211198.get(identifier);
    }

    @Nullable
    public static Identifier m_1331772(LootContextParameterSet lootContextParameterSet) {
        return f_2211198.inverse().get(lootContextParameterSet);
    }
}

