package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;

public abstract class C_41040413 extends C_78351241 {
    public C_41040413(int i, boolean bl) {
        super(i, bl);
    }

    @Override
    public C_43273078 m_01806794() {
        C_82644596<NbtCompound> c_82644596 = C_17592268.m_30097819().m_83153719();
        C_57879492.C_86853855<String> c_86853855 = (C_57879492.C_86853855<String>)this.m_72622138()
            .m_12844247(C_17592268.f_06849254)
            .m_16225006("id", -1)
            .orElseThrow(() -> new IllegalArgumentException("Not a choice type"));
        C_57879492.C_86853855<String> c_868538552 = (C_57879492.C_86853855<String>)this.m_25473915()
            .m_12844247(C_17592268.f_06849254)
            .m_16225006("id", -1)
            .orElseThrow(() -> new IllegalArgumentException("Not a choice type"));
        return this.m_18511858(
            this.m_97614322(),
            c_86853855,
            c_868538552,
            c_16692459 -> {
                NbtCompound nbtCompound = new C_32811432<>(c_86853855, c_16692459).m_44889027(c_82644596);
                String string = this.m_24876418(c_16692459.m_91473050(), nbtCompound);
                return (C_16692459<String, ?>)new C_32811432<>(c_868538552, C_16692459.m_80240729(string, c_16692459.m_43755248()))
                    .m_57521111(c_82644596, nbtCompound)
                    .m_90848313();
            }
        );
    }

    protected abstract String m_97614322();

    protected abstract String m_24876418(String string, NbtCompound nbtCompound);
}

