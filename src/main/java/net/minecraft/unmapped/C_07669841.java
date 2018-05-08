package net.minecraft.unmapped;

import java.util.Objects;
import java.util.Optional;
import net.minecraft.nbt.NbtCompound;

public class C_07669841 extends C_78351241 {
    public C_07669841(int i, boolean bl) {
        super(i, bl);
    }

    @Override
    public C_43273078 m_01806794() {
        C_50967849<?> c_50967849 = this.m_72622138().m_12844247(C_17592268.f_31537164);
        C_50967849<?> c_509678492 = c_50967849.m_14105428("tag");
        C_82644596<NbtCompound> c_82644596 = C_17592268.m_30097819().m_83153719();
        C_82644596<C_16692459<String, String>> c_826445962 = C_17592268.m_30143339("id", C_17592268.m_65684056("item_name", C_17592268.m_73240577()));
        C_82644596<?> c_826445963 = C_17592268.m_30143339("tag", c_509678492);
        return this.m_72574737("ItemInstanceMapIdFix", c_50967849, c_32811432 -> {
            Optional<C_16692459<String, String>> optional = c_32811432.m_76937684(c_826445962);
            if (optional.isPresent() && Objects.equals(optional.get().m_43755248(), "minecraft:filled_map")) {
                NbtCompound nbtCompound = c_32811432.m_13619890(c_82644596);
                C_32811432<?> c_328114322 = c_32811432.m_30808008(c_826445963);
                NbtCompound nbtCompound2 = c_328114322.m_13619890(c_82644596);
                nbtCompound2.putInt("map", nbtCompound.getInt("Damage"));
                return c_32811432.m_95699255(c_826445963, c_328114322.m_57521111(c_82644596, nbtCompound2));
            } else {
                return c_32811432;
            }
        });
    }
}

