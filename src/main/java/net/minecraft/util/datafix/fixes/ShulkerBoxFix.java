package net.minecraft.util.datafix.fixes;

import java.util.Objects;
import java.util.Optional;
import net.minecraft.unmapped.C_16692459;
import net.minecraft.unmapped.C_16776919;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_22499196;
import net.minecraft.unmapped.C_32811432;
import net.minecraft.unmapped.C_43273078;
import net.minecraft.unmapped.C_50967849;
import net.minecraft.unmapped.C_78351241;
import net.minecraft.unmapped.C_82644596;

public class ShulkerBoxFix extends C_78351241 {
    public static final String[] IDS = new String[]{
        "minecraft:white_shulker_box",
        "minecraft:orange_shulker_box",
        "minecraft:magenta_shulker_box",
        "minecraft:light_blue_shulker_box",
        "minecraft:yellow_shulker_box",
        "minecraft:lime_shulker_box",
        "minecraft:pink_shulker_box",
        "minecraft:gray_shulker_box",
        "minecraft:silver_shulker_box",
        "minecraft:cyan_shulker_box",
        "minecraft:purple_shulker_box",
        "minecraft:blue_shulker_box",
        "minecraft:brown_shulker_box",
        "minecraft:green_shulker_box",
        "minecraft:red_shulker_box",
        "minecraft:black_shulker_box"
    };

    public ShulkerBoxFix(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    public C_43273078 m_01806794() {
        C_50967849<?> c_50967849 = this.m_72622138().m_12844247(C_17592268.f_31537164);
        C_82644596<C_16692459<String, String>> c_82644596 = C_17592268.m_30143339(
            "id", C_17592268.m_65684056(C_17592268.f_88183208.m_39296074(), C_17592268.m_73240577())
        );
        C_82644596<?> c_826445962 = c_50967849.m_75424284("tag");
        C_82644596<?> c_826445963 = c_826445962.m_45374451().m_75424284("BlockEntityTag");
        return this.m_72574737(
            "ItemShulkerBoxColorFix",
            c_50967849,
            c_32811432 -> {
                Optional<C_16692459<String, String>> optional = c_32811432.m_76937684(c_82644596);
                if (optional.isPresent() && Objects.equals(optional.get().m_43755248(), "minecraft:shulker_box")) {
                    Optional<? extends C_32811432<?>> optional2 = c_32811432.m_17268687(c_826445962);
                    if (optional2.isPresent()) {
                        C_32811432<?> c_328114322 = (C_32811432<?>)optional2.get();
                        Optional<? extends C_32811432<?>> optional3 = c_328114322.m_17268687(c_826445963);
                        if (optional3.isPresent()) {
                            C_32811432<?> c_328114323 = (C_32811432<?>)optional3.get();
                            C_22499196<?> c_22499196 = c_328114323.m_13619890(C_17592268.m_72489512());
                            int i = c_22499196.m_62446335("Color");
                            c_22499196.m_02104771("Color");
                            return c_32811432.m_95699255(
                                    c_826445962, c_328114322.m_95699255(c_826445963, c_328114323.m_57521111(C_17592268.m_72489512(), c_22499196))
                                )
                                .m_57521111(c_82644596, C_16692459.m_80240729(C_17592268.f_88183208.m_39296074(), IDS[i % 16]));
                        }
                    }
                }

                return c_32811432;
            }
        );
    }
}

