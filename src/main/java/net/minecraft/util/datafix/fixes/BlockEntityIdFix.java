package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.unmapped.C_2182729;
import net.minecraft.unmapped.C_2367458;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_6383824;
import net.minecraft.unmapped.C_9100291;
import net.minecraft.unmapped.C_9475358;
import net.minecraft.util.Utils;

public class BlockEntityIdFix extends C_2182729 {
    private static final Map<String, String> IDS = Utils.make(Maps.newHashMap(), hashMap -> {
        hashMap.put("Airportal", "minecraft:end_portal");
        hashMap.put("Banner", "minecraft:banner");
        hashMap.put("Beacon", "minecraft:beacon");
        hashMap.put("Cauldron", "minecraft:brewing_stand");
        hashMap.put("Chest", "minecraft:chest");
        hashMap.put("Comparator", "minecraft:comparator");
        hashMap.put("Control", "minecraft:command_block");
        hashMap.put("DLDetector", "minecraft:daylight_detector");
        hashMap.put("Dropper", "minecraft:dropper");
        hashMap.put("EnchantTable", "minecraft:enchanting_table");
        hashMap.put("EndGateway", "minecraft:end_gateway");
        hashMap.put("EnderChest", "minecraft:ender_chest");
        hashMap.put("FlowerPot", "minecraft:flower_pot");
        hashMap.put("Furnace", "minecraft:furnace");
        hashMap.put("Hopper", "minecraft:hopper");
        hashMap.put("MobSpawner", "minecraft:mob_spawner");
        hashMap.put("Music", "minecraft:noteblock");
        hashMap.put("Piston", "minecraft:piston");
        hashMap.put("RecordPlayer", "minecraft:jukebox");
        hashMap.put("Sign", "minecraft:sign");
        hashMap.put("Skull", "minecraft:skull");
        hashMap.put("Structure", "minecraft:structure_block");
        hashMap.put("Trap", "minecraft:dispenser");
    });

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
            this.m_8592687("BlockEntityIdFix", c_1267420, c_12674202, c_8785082 -> c_3327223 -> c_3327223.m_6189214(string -> IDS.getOrDefault(string, string)))
        );
    }
}

