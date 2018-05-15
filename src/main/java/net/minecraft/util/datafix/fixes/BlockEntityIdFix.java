package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.unmapped.C_2182729;
import net.minecraft.unmapped.C_2367458;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_6383824;
import net.minecraft.unmapped.C_9100291;
import net.minecraft.unmapped.C_9475358;

public class BlockEntityIdFix extends C_2182729 {
    private static final Map<String, String> IDS = Maps.newHashMap();

    public BlockEntityIdFix(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        C_9475358<?> c_9475358 = this.m_6724949().m_2073957(C_3580359.f_3739301);
        C_9475358<?> c_94753582 = this.m_5723448().m_2073957(C_3580359.f_3739301);
        C_9100291.C_1267420<String> c_1267420 = (C_9100291.C_1267420<String>)this.m_6724949().m_9798566(C_3580359.f_2715054);
        C_9100291.C_1267420<String> c_12674202 = (C_9100291.C_1267420<String>)this.m_5723448().m_9798566(C_3580359.f_2715054);
        return C_6383824.m_1918997(
            this.m_6175591("item stack block entity name hook converter", c_9475358, c_94753582),
            this.m_8592687("BlockEntityIdFix", c_1267420, c_12674202, c_3327223 -> c_3327223.m_6189214(string -> IDS.getOrDefault(string, string)))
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

