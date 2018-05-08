package net.minecraft.unmapped;

import java.util.Optional;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public class C_64696993 extends C_78351241 {
    public C_64696993(int i, boolean bl) {
        super(i, bl);
    }

    private void m_67619037(NbtCompound nbtCompound) {
        if (nbtCompound.contains("display", 10)) {
            NbtCompound nbtCompound2 = nbtCompound.getCompound("display");
            if (nbtCompound2.contains("Name", 8)) {
                nbtCompound2.putString("Name", Text.Serializer.toJson(new LiteralText(nbtCompound2.getString("Name"))));
            } else if (nbtCompound2.contains("LocName", 8)) {
                nbtCompound2.putString("Name", Text.Serializer.toJson(new TranslatableText(nbtCompound2.getString("LocName"))));
                nbtCompound2.remove("LocName");
            }
        }
    }

    @Override
    public C_43273078 m_01806794() {
        C_50967849<?> c_50967849 = this.m_72622138().m_12844247(C_17592268.f_31537164);
        C_50967849<?> c_509678492 = c_50967849.m_14105428("tag");
        C_82644596<NbtCompound> c_82644596 = C_17592268.m_30097819().m_83153719();
        C_82644596<?> c_826445962 = C_17592268.m_30143339("tag", c_509678492);
        return this.m_72574737("ItemCustomNameToComponentFix", c_50967849, c_32811432 -> {
            Optional<? extends C_32811432<?>> optional = c_32811432.m_17268687(c_826445962);
            if (optional.isPresent()) {
                NbtCompound nbtCompound = optional.get().m_13619890(c_82644596);
                this.m_67619037(nbtCompound);
                C_32811432<?> c_328114322 = optional.get().m_57521111(c_82644596, nbtCompound);
                return c_32811432.m_95699255(c_826445962, c_328114322);
            } else {
                return c_32811432;
            }
        });
    }
}

