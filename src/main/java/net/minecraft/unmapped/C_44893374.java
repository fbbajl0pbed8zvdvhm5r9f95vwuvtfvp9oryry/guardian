package net.minecraft.unmapped;

public abstract class C_44893374 extends C_78351241 {
    private final String f_36238813;
    private final String f_74071043;
    private final C_17592268.C_73437414 f_07669000;

    public C_44893374(C_16776919 c_16776919, boolean bl, String string, C_17592268.C_73437414 c_73437414, String string2) {
        super(c_16776919, bl);
        this.f_36238813 = string;
        this.f_07669000 = c_73437414;
        this.f_74071043 = string2;
    }

    @Override
    public C_43273078 m_01806794() {
        C_82644596<?> c_82644596 = C_17592268.m_34877152(this.f_74071043, this.m_72622138().m_93744930(this.f_07669000, this.f_74071043));
        return this.m_17688254(
            this.f_36238813,
            this.m_72622138().m_12844247(this.f_07669000),
            this.m_25473915().m_12844247(this.f_07669000),
            c_32811432 -> c_32811432.m_80759990(c_82644596, this.m_25473915().m_93744930(this.f_07669000, this.f_74071043), this::m_25970257)
        );
    }

    protected abstract C_32811432<?> m_25970257(C_32811432<?> c_32811432);
}

