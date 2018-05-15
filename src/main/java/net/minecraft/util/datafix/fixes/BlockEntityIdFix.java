package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.unmapped.C_16776919;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_43273078;
import net.minecraft.unmapped.C_50967849;
import net.minecraft.unmapped.C_57879492;
import net.minecraft.unmapped.C_78351241;

public class BlockEntityIdFix extends C_78351241 {
    private static final Map<String, String> IDS = Maps.newHashMap();

    public BlockEntityIdFix(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    public C_43273078 m_01806794() {
        C_50967849<?> c_50967849 = this.m_72622138().m_12844247(C_17592268.f_31537164);
        C_50967849<?> c_509678492 = this.m_25473915().m_12844247(C_17592268.f_31537164);
        C_57879492.C_86853855<String> c_86853855 = (C_57879492.C_86853855<String>)this.m_72622138().m_86566201(C_17592268.f_52617100);
        C_57879492.C_86853855<String> c_868538552 = (C_57879492.C_86853855<String>)this.m_25473915().m_86566201(C_17592268.f_52617100);
        return C_43273078.m_66561194(
            this.m_88144890("item stack block entity name hook converter", c_50967849, c_509678492),
            this.m_18511858("BlockEntityIdFix", c_86853855, c_868538552, c_16692459 -> c_16692459.m_27341386(string -> IDS.getOrDefault(string, string)))
        );
    }

    static {
        IDS.put("Airportal", "minecraft:end_portal");
        IDS.put("Banner", "minecraft:banner");
        IDS.put("Beacon", "minecraft:beacon");
        IDS.put("Cauldron", "minecraft:brewing_stand");
        IDS.put("Chest", "minecraft:chest");
        IDS.put("Comparator", "minecraft:comparator");
        IDS.put("Control", "minecraft:command_block");
        IDS.put("DLDetector", "minecraft:daylight_detector");
        IDS.put("Dropper", "minecraft:dropper");
        IDS.put("EnchantTable", "minecraft:enchanting_table");
        IDS.put("EndGateway", "minecraft:end_gateway");
        IDS.put("EnderChest", "minecraft:ender_chest");
        IDS.put("FlowerPot", "minecraft:flower_pot");
        IDS.put("Furnace", "minecraft:furnace");
        IDS.put("Hopper", "minecraft:hopper");
        IDS.put("MobSpawner", "minecraft:mob_spawner");
        IDS.put("Music", "minecraft:noteblock");
        IDS.put("Piston", "minecraft:piston");
        IDS.put("RecordPlayer", "minecraft:jukebox");
        IDS.put("Sign", "minecraft:sign");
        IDS.put("Skull", "minecraft:skull");
        IDS.put("Structure", "minecraft:structure_block");
        IDS.put("Trap", "minecraft:dispenser");
    }
}

