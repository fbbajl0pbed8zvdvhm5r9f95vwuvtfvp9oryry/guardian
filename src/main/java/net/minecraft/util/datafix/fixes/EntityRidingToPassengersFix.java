package net.minecraft.util.datafix.fixes;

import com.google.common.collect.ImmutableList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtEnd;
import net.minecraft.unmapped.C_16692459;
import net.minecraft.unmapped.C_16776919;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_24124181;
import net.minecraft.unmapped.C_43273078;
import net.minecraft.unmapped.C_50967849;
import net.minecraft.unmapped.C_78351241;

public class EntityRidingToPassengersFix extends C_78351241 {
    public EntityRidingToPassengersFix(int i, boolean bl) {
        super(i, bl);
    }

    @Override
    public C_43273078 m_01806794() {
        C_16776919 c_16776919 = this.m_72622138();
        C_16776919 c_167769192 = this.m_25473915();
        C_50967849<?> c_50967849 = c_16776919.m_87356508(C_17592268.f_56349174);
        C_50967849<?> c_509678492 = c_167769192.m_87356508(C_17592268.f_56349174);
        C_50967849<?> c_509678493 = c_16776919.m_87356508(C_17592268.f_06849254);
        return this.m_40700734(c_16776919, c_167769192, c_50967849, c_509678492, c_509678493);
    }

    private <OE, NE, EC> C_43273078 m_40700734(
        C_16776919 c_16776919, C_16776919 c_167769192, C_50967849<OE> c_50967849, C_50967849<NE> c_509678492, C_50967849<EC> c_509678493
    ) {
        C_50967849<C_16692459<String, C_16692459<C_24124181<OE, NbtEnd>, EC>>> c_509678494 = C_17592268.m_65684056(
            "entity", C_17592268.m_81643940(C_17592268.m_06571352(C_17592268.m_09416411("Riding", c_50967849), C_17592268.m_08603580()), c_509678493)
        );
        C_50967849<C_16692459<String, C_16692459<C_24124181<List<NE>, NbtEnd>, EC>>> c_509678495 = C_17592268.m_65684056(
            "entity",
            C_17592268.m_81643940(
                C_17592268.m_06571352(C_17592268.m_09416411("Passengers", C_17592268.m_88160853(c_509678492)), C_17592268.m_08603580()), c_509678493
            )
        );
        C_50967849<?> c_509678496 = c_16776919.m_12844247(C_17592268.f_56349174);
        C_50967849<?> c_509678497 = c_167769192.m_12844247(C_17592268.f_56349174);
        if (!Objects.equals(c_509678496, c_509678494)) {
            throw new IllegalStateException("Old entity type is not what was expected.");
        }

        C_50967849<?> c_509678498 = c_16776919.m_12844247(C_17592268.f_67382933);
        C_50967849<?> c_509678499 = c_167769192.m_12844247(C_17592268.f_67382933);
        return C_43273078.m_66561194(
            this.m_18511858(
                "EntityRidingToPassengerFix",
                c_509678494,
                c_509678495,
                c_16692459 -> {
                    C_16692459<String, C_16692459<C_24124181<OE, NbtEnd>, EC>> c_166924592 = c_16692459;

                    while (true) {
                        List<C_16692459<String, C_16692459<C_24124181<List<NE>, NbtEnd>, EC>>> list = ImmutableList.of(
                            C_16692459.m_80240729("entity", C_16692459.m_80240729(C_24124181.m_35805582(new NbtEnd()), c_166924592.m_43755248().m_43755248()))
                        );
                        Optional<?> optional = c_166924592.m_43755248().m_91473050().m_41650156();
                        if (!optional.isPresent()) {
                            return list.get(0);
                        }

                        c_166924592 = (C_16692459<String, C_16692459<C_24124181<OE, NbtEnd>, EC>>)optional.get();
                    }
                }
            ),
            this.m_17688254("player RootVehicle injecter", c_509678498, c_509678499, c_32811432 -> {
                NbtElement nbtElement = c_32811432.m_48961936(new NbtEnd());
                return c_509678499.m_85950793(nbtElement).m_43755248().orElseThrow(() -> new IllegalStateException("Could not parse new player type"));
            })
        );
    }
}

