package net.minecraft.unmapped;

import java.util.Comparator;
import net.minecraft.util.math.ChunkPos;

public class C_61669465<T> {
    private final String f_43007547;
    private final Comparator<T> f_25798201;
    private final long f_38633504;
    public static final C_61669465<C_75765617> START = m_35269600("start", (c_75765617, c_757656172) -> 0);
    public static final C_61669465<C_75765617> DRAGON = m_35269600("dragon", (c_75765617, c_757656172) -> 0);
    public static final C_61669465<ChunkPos> PLAYER = m_35269600("player", Comparator.comparingLong(ChunkPos::toLong));
    public static final C_61669465<ChunkPos> FORCED = m_35269600("forced", Comparator.comparingLong(ChunkPos::toLong));
    public static final C_61669465<ChunkPos> LIGHT = m_35269600("light", Comparator.comparingLong(ChunkPos::toLong));
    public static final C_61669465<C_04366906> PORTAL = m_35269600("portal", Comparator.comparingLong(C_04366906::m_79355245));
    public static final C_61669465<Integer> POST_TELEPORT = m_60446192("post_teleport", Integer::compareTo, 5);
    public static final C_61669465<ChunkPos> UNKNOWN = m_60446192("unknown", Comparator.comparingLong(ChunkPos::toLong), 1);

    public static <T> C_61669465<T> m_35269600(String string, Comparator<T> comparator) {
        return new C_61669465<>(string, comparator, 0L);
    }

    public static <T> C_61669465<T> m_60446192(String string, Comparator<T> comparator, int i) {
        return new C_61669465<>(string, comparator, i);
    }

    protected C_61669465(String string, Comparator<T> comparator, long l) {
        this.f_43007547 = string;
        this.f_25798201 = comparator;
        this.f_38633504 = l;
    }

    @Override
    public String toString() {
        return this.f_43007547;
    }

    public Comparator<T> m_54387001() {
        return this.f_25798201;
    }

    public long m_35910872() {
        return this.f_38633504;
    }
}

