package net.minecraft.unmapped;

import java.util.Optional;
import javax.annotation.Nullable;
import org.apache.commons.lang3.StringUtils;

public abstract class C_7869828<T> {
    private boolean f_5921082 = false;
    @Nullable
    private T f_4775352;

    public T m_6517925() {
        if (!this.f_5921082) {
            this.f_5921082 = true;
            this.f_4775352 = this.m_7134918();
        }

        return this.f_4775352;
    }

    public abstract T m_7134918();

    Optional<? extends C_7869828<T>> m_5880700(C_1141128 c_1141128, C_9475358<T> c_9475358) {
        return Optional.empty();
    }

    @Override
    public final String toString() {
        return this.m_1420017(0);
    }

    protected static String m_4093427(int i) {
        return StringUtils.repeat("  ", i);
    }

    protected abstract String m_1420017(int i);
}

