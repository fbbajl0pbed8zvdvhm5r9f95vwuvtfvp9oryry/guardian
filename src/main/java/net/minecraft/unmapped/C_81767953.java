package net.minecraft.unmapped;

import java.util.Objects;
import java.util.function.Function;
import net.minecraft.nbt.NbtCompound;

public abstract class C_81767953 extends C_78351241 {
    private final String f_46772851;

    public C_81767953(int i, String string) {
        super(i, false);
        this.f_46772851 = string;
    }

    @Override
    public C_43273078 m_01806794() {
        C_50967849<?> c_50967849 = this.m_72622138().m_12844247(C_17592268.f_92231324);
        C_50967849<C_16692459<String, String>> c_509678492 = C_17592268.m_65684056("block_name", C_17592268.m_73240577());
        if (!Objects.equals(c_50967849, c_509678492)) {
            throw new IllegalStateException("block type is not what was expected.");
        }

        C_43273078 c_43273078 = this.m_97858982(this.f_46772851 + " for block", c_509678492, c_16692459 -> c_16692459.m_12029887(this::m_32223157));
        C_82644596<NbtCompound> c_82644596 = C_17592268.m_30097819().m_83153719();
        C_43273078 c_432730782 = this.m_72574737(this.f_46772851 + " for block_state", this.m_72622138().m_12844247(C_17592268.f_38658452), c_32811432 -> {
            NbtCompound nbtCompound = c_32811432.m_13619890(c_82644596);
            if (nbtCompound.contains("Name", 8)) {
                String string = nbtCompound.getString("Name");
                nbtCompound.putString("Name", this.m_32223157(string));
                return c_32811432.m_57521111(c_82644596, nbtCompound);
            } else {
                return c_32811432;
            }
        });
        return C_43273078.m_66561194(c_43273078, c_432730782);
    }

    protected abstract String m_32223157(String string);

    public static C_78351241 m_33050437(int i, String string, final Function<String, String> function) {
        return new C_81767953(i, string) {
            @Override
            protected String m_32223157(String string) {
                return function.apply(string);
            }
        };
    }
}

