package net.minecraft.unmapped;

import java.util.Comparator;
import net.minecraft.util.math.ChunkPos;

public class C_0971125<T> {
    private final String f_9579493;
    private final Comparator<T> f_5453903;
    private final long f_9984218;
    public static final C_0971125<C_8987975> f_6381679 = m_4257002("start", (c_8987975, c_89879752) -> 0);
    public static final C_0971125<C_8987975> f_1755838 = m_4257002("dragon", (c_8987975, c_89879752) -> 0);
    public static final C_0971125<ChunkPos> f_3058799 = m_4257002("player", Comparator.comparingLong(ChunkPos::toLong));
    public static final C_0971125<ChunkPos> f_8735958 = m_4257002("forced", Comparator.comparingLong(ChunkPos::toLong));
    public static final C_0971125<ChunkPos> f_9600413 = m_4257002("light", Comparator.comparingLong(ChunkPos::toLong));
    public static final C_0971125<C_8368998> f_4577691 = m_4257002("portal", Comparator.comparingLong(C_8368998::m_3849084));
    public static final C_0971125<Integer> f_9539933 = m_2934107("post_teleport", Integer::compareTo, 5);
    public static final C_0971125<ChunkPos> f_4243322 = m_2934107("unknown", Comparator.comparingLong(ChunkPos::toLong), 1);

    public static <T> C_0971125<T> m_4257002(String string, Comparator<T> comparator) {
        return new C_0971125<>(string, comparator, 0L);
    }

    public static <T> C_0971125<T> m_2934107(String string, Comparator<T> comparator, int i) {
        return new C_0971125<>(string, comparator, i);
    }

    protected C_0971125(String string, Comparator<T> comparator, long l) {
        this.f_9579493 = string;
        this.f_5453903 = comparator;
        this.f_9984218 = l;
    }

    @Override
    public String toString() {
        return this.f_9579493;
    }

    public Comparator<T> m_3305697() {
        return this.f_5453903;
    }

    public long m_7996512() {
        return this.f_9984218;
    }
}

