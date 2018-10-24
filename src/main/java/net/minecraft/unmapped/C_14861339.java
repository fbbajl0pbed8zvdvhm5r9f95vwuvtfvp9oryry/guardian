package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import com.google.common.primitives.UnsignedLong;
import java.util.Comparator;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_14861339<T> {
    private static final Logger f_90548632 = LogManager.getLogger();
    private final C_72648535<T> f_72467244;
    private final Queue<C_14861339.C_55298215<T>> f_06676207 = new PriorityQueue<>(m_84444355());
    private UnsignedLong f_99436636 = UnsignedLong.ZERO;
    private final Map<String, C_14861339.C_55298215<T>> f_49237256 = Maps.newHashMap();

    private static <T> Comparator<C_14861339.C_55298215<T>> m_84444355() {
        return (c_55298215, c_552982152) -> {
            int i = Long.compare(c_55298215.f_26494050, c_552982152.f_26494050);
            return i != 0 ? i : c_55298215.f_64422481.compareTo(c_552982152.f_64422481);
        };
    }

    public C_14861339(C_72648535<T> c_72648535) {
        this.f_72467244 = c_72648535;
    }

    public void m_56009601(T object, long l) {
        while (true) {
            C_14861339.C_55298215<T> c_55298215 = this.f_06676207.peek();
            if (c_55298215 == null || c_55298215.f_26494050 > l) {
                return;
            }

            this.f_06676207.remove();
            this.f_49237256.remove(c_55298215.f_77138902);
            c_55298215.f_20123023.m_66676705(object, this, l);
        }
    }

    private void m_53935312(String string, long l, C_62125707<T> c_62125707) {
        this.f_99436636 = this.f_99436636.plus(UnsignedLong.ONE);
        C_14861339.C_55298215<T> c_55298215 = new C_14861339.C_55298215<>(l, this.f_99436636, string, c_62125707);
        this.f_49237256.put(string, c_55298215);
        this.f_06676207.add(c_55298215);
    }

    public boolean m_06018072(String string, long l, C_62125707<T> c_62125707) {
        if (this.f_49237256.containsKey(string)) {
            return false;
        }

        this.m_53935312(string, l, c_62125707);
        return true;
    }

    public void m_70685146(String string, long l, C_62125707<T> c_62125707) {
        C_14861339.C_55298215<T> c_55298215 = this.f_49237256.remove(string);
        if (c_55298215 != null) {
            this.f_06676207.remove(c_55298215);
        }

        this.m_53935312(string, l, c_62125707);
    }

    private void m_88712978(NbtCompound nbtCompound) {
        NbtCompound nbtCompound2 = nbtCompound.getCompound("Callback");
        C_62125707<T> c_62125707 = this.f_72467244.m_91485090(nbtCompound2);
        if (c_62125707 != null) {
            String string = nbtCompound.getString("Name");
            long l = nbtCompound.getLong("TriggerTime");
            this.m_06018072(string, l, c_62125707);
        }
    }

    public void m_87348902(NbtList nbtList) {
        this.f_06676207.clear();
        this.f_49237256.clear();
        this.f_99436636 = UnsignedLong.ZERO;
        if (!nbtList.isEmpty()) {
            if (nbtList.getElementType() != 10) {
                f_90548632.warn("Invalid format of events: " + nbtList);
            } else {
                for (NbtElement nbtElement : nbtList) {
                    this.m_88712978((NbtCompound)nbtElement);
                }
            }
        }
    }

    private NbtCompound m_56263406(C_14861339.C_55298215<T> c_55298215) {
        NbtCompound nbtCompound = new NbtCompound();
        nbtCompound.putString("Name", c_55298215.f_77138902);
        nbtCompound.putLong("TriggerTime", c_55298215.f_26494050);
        nbtCompound.put("Callback", this.f_72467244.m_06915215(c_55298215.f_20123023));
        return nbtCompound;
    }

    public NbtList m_87115564() {
        NbtList nbtList = new NbtList();
        this.f_06676207.stream().sorted(m_84444355()).map(this::m_56263406).forEach(nbtList::add);
        return nbtList;
    }

    public static class C_55298215<T> {
        public final long f_26494050;
        public final UnsignedLong f_64422481;
        public final String f_77138902;
        public final C_62125707<T> f_20123023;

        private C_55298215(long l, UnsignedLong unsignedLong, String string, C_62125707<T> c_62125707) {
            this.f_26494050 = l;
            this.f_64422481 = unsignedLong;
            this.f_77138902 = string;
            this.f_20123023 = c_62125707;
        }
    }
}

