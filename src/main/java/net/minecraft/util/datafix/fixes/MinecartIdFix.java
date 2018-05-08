package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Objects;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.unmapped.C_2062529;
import net.minecraft.unmapped.C_2182729;
import net.minecraft.unmapped.C_3327223;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_4742812;
import net.minecraft.unmapped.C_6383824;
import net.minecraft.unmapped.C_9100291;

public class MinecartIdFix extends C_2182729 {
    private static final List<String> IDS = Lists.newArrayList(
        "MinecartRideable", "MinecartChest", "MinecartFurnace", "MinecartTNT", "MinecartSpawner", "MinecartHopper", "MinecartCommandBlock"
    );

    public MinecartIdFix(int i, boolean bl) {
        super(i, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        C_4742812<NbtCompound> c_4742812 = C_3580359.m_3300846().m_5629522();
        C_9100291.C_1267420<String> c_1267420 = (C_9100291.C_1267420<String>)this.m_6724949().m_9798566(C_3580359.f_1648932);
        C_9100291.C_1267420<String> c_12674202 = (C_9100291.C_1267420<String>)this.m_5723448().m_9798566(C_3580359.f_1648932);
        return this.m_8592687(
            "EntityMinecartIdentifiersFix",
            c_1267420,
            c_12674202,
            c_3327223 -> {
                if (!Objects.equals(c_3327223.m_1278000(), "Minecart")) {
                    return c_3327223;
                }

                C_2062529<? extends C_3327223<String, ?>> c_2062529 = c_1267420.m_3913581("Minecart", c_3327223.m_2074969())
                    .orElseThrow(IllegalStateException::new);
                NbtCompound nbtCompound = c_2062529.m_9891260(c_4742812);
                int i = nbtCompound.getInt("Type");
                String string;
                if (i > 0 && i < IDS.size()) {
                    string = IDS.get(i);
                } else {
                    string = "MinecartRideable";
                }

                return C_3327223.m_4516495(string, c_3327223.m_2074969());
            }
        );
    }
}

