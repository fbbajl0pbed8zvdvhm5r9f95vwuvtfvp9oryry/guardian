package net.minecraft.unmapped;

import java.nio.file.Path;
import java.util.function.UnaryOperator;

public class C_5804195 {
    private final Path f_2169211;
    private C_7217989 f_3845299;

    public C_5804195(Path path) {
        this.f_2169211 = path;
        this.f_3845299 = C_7217989.m_6573464(path);
    }

    public C_7217989 m_3201597() {
        return this.f_3845299;
    }

    public void m_7007903() {
        this.f_3845299.m_7478906(this.f_2169211);
    }

    public C_5804195 m_8326920(UnaryOperator<C_7217989> unaryOperator) {
        (this.f_3845299 = unaryOperator.apply(this.f_3845299)).m_7478906(this.f_2169211);
        return this;
    }
}

