package net.minecraft.unmapped;

import java.util.Comparator;
import net.minecraft.util.math.ChunkPos;

public class C_0971125<T> {
    private final String f_9579493;
    private final Comparator<T> f_5453903;
    public static final C_0971125<C_8987975> f_6381679 = m_4257002("start", (c_8987975, c_89879752) -> 0);
    public static final C_0971125<C_8987975> f_1755838 = m_4257002("dragon", (c_8987975, c_89879752) -> 0);
    public static final C_0971125<ChunkPos> f_3058799 = m_4257002("player", Comparator.comparingLong(ChunkPos::toLong));
    public static final C_0971125<ChunkPos> f_8735958 = m_4257002("forced", Comparator.comparingLong(ChunkPos::toLong));
    public static final C_0971125<ChunkPos> f_9600413 = m_4257002("light", Comparator.comparingLong(ChunkPos::toLong));
    public static final C_0971125<C_8368998> f_4577691 = m_4257002("portal", Comparator.comparingLong(C_8368998::m_3849084));
    public static final C_0971125<ChunkPos> f_4243322 = m_4257002("unknown", Comparator.comparingLong(ChunkPos::toLong));

    public static <T> C_0971125<T> m_4257002(String string, Comparator<T> comparator) {
        return new C_0971125<>(string, comparator);
    }

    protected C_0971125(String string, Comparator<T> comparator) {
        this.f_9579493 = string;
        this.f_5453903 = comparator;
    }

    @Override
    public String toString() {
        return this.f_9579493;
    }

    public Comparator<T> m_3305697() {
        return this.f_5453903;
    }
}

