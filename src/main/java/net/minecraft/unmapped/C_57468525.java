package net.minecraft.unmapped;

public abstract class C_57468525 extends C_41040413 {
    public C_57468525(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    protected C_16692459<String, C_32811432<?>> m_77350499(String string, C_32811432<?> c_32811432) {
        C_22499196<?> c_22499196 = c_32811432.m_44889027(C_17592268.m_72489512());
        C_16692459<String, C_22499196<?>> c_16692459 = this.m_24876418(string, c_22499196);
        return C_16692459.m_80240729(c_16692459.m_91473050(), c_32811432.m_57521111(C_17592268.m_72489512(), c_16692459.m_43755248()));
    }

    protected abstract C_16692459<String, C_22499196<?>> m_24876418(String string, C_22499196<?> c_22499196);
}

