package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Objects;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtEnd;
import net.minecraft.unmapped.C_16692459;
import net.minecraft.unmapped.C_16776919;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_32811432;
import net.minecraft.unmapped.C_43273078;
import net.minecraft.unmapped.C_57879492;
import net.minecraft.unmapped.C_78351241;

public class MinecartIdFix extends C_78351241 {
    private static final List<String> IDS = Lists.newArrayList("MinecartRideable", "MinecartChest", "MinecartFurnace");

    public MinecartIdFix(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    public C_43273078 m_01806794() {
        C_57879492.C_86853855<String> c_86853855 = (C_57879492.C_86853855<String>)this.m_72622138().m_86566201(C_17592268.f_06849254);
        C_57879492.C_86853855<String> c_868538552 = (C_57879492.C_86853855<String>)this.m_25473915().m_86566201(C_17592268.f_06849254);
        return this.m_18511858(
            "EntityMinecartIdentifiersFix",
            c_86853855,
            c_868538552,
            c_16692459 -> {
                if (!Objects.equals(c_16692459.m_91473050(), "Minecart")) {
                    return c_16692459;
                }

                C_32811432<? extends C_16692459<String, ?>> c_32811432 = c_86853855.m_02252145("Minecart", c_16692459.m_43755248())
                    .orElseThrow(IllegalStateException::new);
                NbtCompound nbtCompound = c_32811432.m_44889027(C_17592268.m_72489512());
                int i = nbtCompound.getInt("Type");
                String string;
                if (i > 0 && i < IDS.size()) {
                    string = IDS.get(i);
                } else {
                    string = "MinecartRideable";
                }

                return C_16692459.m_80240729(
                    string,
                    c_868538552.m_49908730()
                        .get(string)
                        .m_84768565(c_32811432.m_48961936(new NbtEnd()))
                        .m_43755248()
                        .orElseThrow(() -> new IllegalStateException("Could not read the new minecart."))
                );
            }
        );
    }
}

