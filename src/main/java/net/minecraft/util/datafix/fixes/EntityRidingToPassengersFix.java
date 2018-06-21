package net.minecraft.util.datafix.fixes;

import com.google.common.collect.ImmutableList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.unmapped.C_16692459;
import net.minecraft.unmapped.C_16776919;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_22499196;
import net.minecraft.unmapped.C_24124181;
import net.minecraft.unmapped.C_32811432;
import net.minecraft.unmapped.C_43273078;
import net.minecraft.unmapped.C_45786599;
import net.minecraft.unmapped.C_50967849;
import net.minecraft.unmapped.C_78351241;
import net.minecraft.unmapped.C_82644596;
import net.minecraft.util.Utils;

public class EntityRidingToPassengersFix extends C_78351241 {
    public EntityRidingToPassengersFix(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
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

    private <OldEntityTree, NewEntityTree, Entity> C_43273078 m_40700734(
        C_16776919 c_16776919,
        C_16776919 c_167769192,
        C_50967849<OldEntityTree> c_50967849,
        C_50967849<NewEntityTree> c_509678492,
        C_50967849<Entity> c_509678493
    ) {
        C_50967849<C_16692459<String, C_16692459<C_24124181<OldEntityTree, C_45786599>, Entity>>> c_509678494 = C_17592268.m_65684056(
            C_17592268.f_56349174.m_39296074(), C_17592268.m_81643940(C_17592268.m_37123352(C_17592268.m_09416411("Riding", c_50967849)), c_509678493)
        );
        C_50967849<C_16692459<String, C_16692459<C_24124181<List<NewEntityTree>, C_45786599>, Entity>>> c_509678495 = C_17592268.m_65684056(
            C_17592268.f_56349174.m_39296074(),
            C_17592268.m_81643940(C_17592268.m_37123352(C_17592268.m_09416411("Passengers", C_17592268.m_88160853(c_509678492))), c_509678493)
        );
        C_50967849<?> c_509678496 = c_16776919.m_12844247(C_17592268.f_56349174);
        C_50967849<?> c_509678497 = c_167769192.m_12844247(C_17592268.f_56349174);
        if (!Objects.equals(c_509678496, c_509678494)) {
            throw new IllegalStateException("Old entity type is not what was expected.");
        }

        if (!c_509678497.m_26727293(c_509678495, true)) {
            throw new IllegalStateException("New entity type is not what was expected.");
        }

        C_82644596<C_16692459<String, C_16692459<C_24124181<OldEntityTree, C_45786599>, Entity>>> c_82644596 = C_17592268.m_80820022(c_509678494);
        C_82644596<C_16692459<String, C_16692459<C_24124181<List<NewEntityTree>, C_45786599>, Entity>>> c_826445962 = C_17592268.m_80820022(c_509678495);
        C_82644596<NewEntityTree> c_826445963 = C_17592268.m_80820022(c_509678492);
        C_50967849<?> c_509678498 = c_16776919.m_12844247(C_17592268.f_67382933);
        C_50967849<?> c_509678499 = c_167769192.m_12844247(C_17592268.f_67382933);
        return C_43273078.m_66561194(
            this.m_18511858(
                "EntityRidingToPassengerFix",
                c_509678494,
                c_509678495,
                c_30519644 -> c_16692459 -> {
                    Optional<C_16692459<String, C_16692459<C_24124181<List<NewEntityTree>, C_45786599>, Entity>>> optional = Optional.empty();
                    C_16692459<String, C_16692459<C_24124181<OldEntityTree, C_45786599>, Entity>> c_166924592 = c_16692459;

                    while (true) {
                        C_24124181<List<NewEntityTree>, C_45786599> c_24124181 = Utils.m_35906685(
                            optional.map(
                                c_16692459x -> {
                                    C_32811432<NewEntityTree> c_32811432 = c_509678492.m_02018918(c_30519644)
                                        .orElseThrow(() -> new IllegalStateException("Could not create new entity tree"));
                                    NewEntityTree object = c_32811432.m_57521111(c_826445962, c_16692459x)
                                        .m_76937684(c_826445963)
                                        .orElseThrow(() -> new IllegalStateException("Should always have an entity tree here"));
                                    return C_24124181.m_30981803(ImmutableList.of(object));
                                }
                            ),
                            C_24124181.m_35805582(C_17592268.m_39209405())
                        );
                        optional = Optional.of(
                            C_16692459.m_80240729(C_17592268.f_56349174.m_39296074(), C_16692459.m_80240729(c_24124181, c_166924592.m_43755248().m_43755248()))
                        );
                        Optional<OldEntityTree> optional2 = c_166924592.m_43755248().m_91473050().m_41650156();
                        if (!optional2.isPresent()) {
                            return optional.orElseThrow(() -> new IllegalStateException("Should always have an entity tree here"));
                        }

                        c_166924592 = new C_32811432<>(c_50967849, c_30519644, optional2.get())
                            .m_76937684(c_82644596)
                            .orElseThrow(() -> new IllegalStateException("Should always have an entity here"));
                    }
                }
            ),
            this.m_17688254("player RootVehicle injecter", c_509678498, c_509678499, c_32811432 -> {
                C_22499196<?> c_22499196 = c_32811432.m_48961936();
                return c_509678499.m_50411663(c_22499196).m_43755248().orElseThrow(() -> new IllegalStateException("Could not parse new player type"));
            })
        );
    }
}

