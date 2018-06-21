package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Objects;
import net.minecraft.unmapped.C_2062529;
import net.minecraft.unmapped.C_2182729;
import net.minecraft.unmapped.C_2367458;
import net.minecraft.unmapped.C_3327223;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_6383824;
import net.minecraft.unmapped.C_8215692;
import net.minecraft.unmapped.C_9100291;

public class MinecartIdFix extends C_2182729 {
    private static final List<String> IDS = Lists.newArrayList("MinecartRideable", "MinecartChest", "MinecartFurnace");

    public MinecartIdFix(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        C_9100291.C_1267420<String> c_1267420 = (C_9100291.C_1267420<String>)this.m_6724949().m_9798566(C_3580359.f_1648932);
        C_9100291.C_1267420<String> c_12674202 = (C_9100291.C_1267420<String>)this.m_5723448().m_9798566(C_3580359.f_1648932);
        return this.m_8592687(
            "EntityMinecartIdentifiersFix",
            c_1267420,
            c_12674202,
            c_8785082 -> c_3327223 -> {
                if (!Objects.equals(c_3327223.m_1278000(), "Minecart")) {
                    return c_3327223;
                }

                C_2062529<? extends C_3327223<String, ?>> c_2062529 = c_1267420.m_3913581(c_8785082, "Minecart", c_3327223.m_2074969())
                    .orElseThrow(IllegalStateException::new);
                C_8215692<?> c_8215692 = c_2062529.m_9891260(C_3580359.m_4619061());
                int i = c_8215692.m_5130177("Type");
                String string;
                if (i > 0 && i < IDS.size()) {
                    string = IDS.get(i);
                } else {
                    string = "MinecartRideable";
                }

                return C_3327223.m_4516495(
                    string,
                    c_12674202.m_9153264()
                        .get(string)
                        .m_5711097(c_2062529.m_0909115())
                        .m_2074969()
                        .orElseThrow(() -> new IllegalStateException("Could not read the new minecart."))
                );
            }
        );
    }
}

