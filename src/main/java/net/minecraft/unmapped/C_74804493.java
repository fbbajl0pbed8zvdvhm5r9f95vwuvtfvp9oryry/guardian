package net.minecraft.unmapped;

import java.nio.file.Path;
import java.util.function.UnaryOperator;

public class C_74804493 {
    private final Path f_90680395;
    private C_41635789 f_36611509;

    public C_74804493(Path path) {
        this.f_90680395 = path;
        this.f_36611509 = C_41635789.m_94079799(path);
    }

    public C_41635789 m_90750633() {
        return this.f_36611509;
    }

    public void m_76695027() {
        this.f_36611509.m_24153047(this.f_90680395);
    }

    public C_74804493 m_98185227(UnaryOperator<C_41635789> unaryOperator) {
        (this.f_36611509 = unaryOperator.apply(this.f_36611509)).m_24153047(this.f_90680395);
        return this;
    }
}

