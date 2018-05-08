package net.minecraft.util.datafix.fixes;

import java.util.Objects;
import java.util.Optional;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.unmapped.C_16692459;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_32811432;
import net.minecraft.unmapped.C_43273078;
import net.minecraft.unmapped.C_50967849;
import net.minecraft.unmapped.C_78351241;
import net.minecraft.unmapped.C_82644596;

public class BannerColorFix extends C_78351241 {
    public BannerColorFix(int i, boolean bl) {
        super(i, bl);
    }

    @Override
    public C_43273078 m_01806794() {
        C_50967849<?> c_50967849 = this.m_72622138().m_12844247(C_17592268.f_31537164);
        C_50967849<?> c_509678492 = c_50967849.m_14105428("tag");
        C_82644596<NbtCompound> c_82644596 = C_17592268.m_30097819().m_83153719();
        C_82644596<C_16692459<String, String>> c_826445962 = C_17592268.m_30143339("id", C_17592268.m_65684056("item_name", C_17592268.m_73240577()));
        C_82644596<?> c_826445963 = C_17592268.m_30143339("tag", c_509678492);
        C_50967849<?> c_509678493 = this.m_72622138().m_12844247(C_17592268.f_52617100);
        C_82644596<?> c_826445964 = C_17592268.m_30143339("BlockEntityTag", c_509678493);
        return this.m_72574737(
            "ItemBannerColorFix",
            c_50967849,
            c_32811432 -> {
                Optional<C_16692459<String, String>> optional = c_32811432.m_76937684(c_826445962);
                if (optional.isPresent() && Objects.equals(optional.get().m_43755248(), "minecraft:banner")) {
                    NbtCompound nbtCompound = c_32811432.m_13619890(c_82644596);
                    Optional<? extends C_32811432<?>> optional2 = c_32811432.m_17268687(c_826445963);
                    if (optional2.isPresent()) {
                        C_32811432<?> c_328114322 = (C_32811432<?>)optional2.get();
                        Optional<? extends C_32811432<?>> optional3 = c_328114322.m_17268687(c_826445964);
                        if (optional3.isPresent()) {
                            C_32811432<?> c_328114323 = (C_32811432<?>)optional3.get();
                            NbtCompound nbtCompound2 = c_328114322.m_13619890(c_82644596);
                            NbtCompound nbtCompound3 = c_328114323.m_13619890(c_82644596);
                            if (nbtCompound3.contains("Base", 99)) {
                                nbtCompound.putShort("Damage", (short)(nbtCompound3.getShort("Base") & 15));
                                if (nbtCompound2.contains("display", 10)) {
                                    NbtCompound nbtCompound4 = nbtCompound2.getCompound("display");
                                    if (nbtCompound4.contains("Lore", 9)) {
                                        NbtList nbtList = nbtCompound4.getList("Lore", 8);
                                        if (nbtList.size() == 1 && "(+NBT)".equals(nbtList.getString(0))) {
                                            return c_32811432.m_57521111(c_82644596, nbtCompound);
                                        }
                                    }
                                }

                                nbtCompound3.remove("Base");
                                return c_32811432.m_57521111(c_82644596, nbtCompound)
                                    .m_95699255(c_826445963, c_328114322.m_95699255(c_826445964, c_328114323.m_57521111(c_82644596, nbtCompound3)));
                            }
                        }
                    }
                }

                return c_32811432;
            }
        );
    }
}

