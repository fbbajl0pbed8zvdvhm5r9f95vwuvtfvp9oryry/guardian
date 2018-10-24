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

public class C_4702610<T> {
    private static final Logger f_7367757 = LogManager.getLogger();
    private final C_3264593<T> f_4982798;
    private final Queue<C_4702610.C_7307706<T>> f_9422346 = new PriorityQueue<>(m_2808073());
    private UnsignedLong f_8764250 = UnsignedLong.ZERO;
    private final Map<String, C_4702610.C_7307706<T>> f_0139569 = Maps.newHashMap();

    private static <T> Comparator<C_4702610.C_7307706<T>> m_2808073() {
        return (c_7307706, c_73077062) -> {
            int i = Long.compare(c_7307706.f_8636611, c_73077062.f_8636611);
            return i != 0 ? i : c_7307706.f_5898380.compareTo(c_73077062.f_5898380);
        };
    }

    public C_4702610(C_3264593<T> c_3264593) {
        this.f_4982798 = c_3264593;
    }

    public void m_4045150(T object, long l) {
        while (true) {
            C_4702610.C_7307706<T> c_7307706 = this.f_9422346.peek();
            if (c_7307706 == null || c_7307706.f_8636611 > l) {
                return;
            }

            this.f_9422346.remove();
            this.f_0139569.remove(c_7307706.f_2020336);
            c_7307706.f_0995371.m_1746870(object, this, l);
        }
    }

    private void m_9861700(String string, long l, C_6218047<T> c_6218047) {
        this.f_8764250 = this.f_8764250.plus(UnsignedLong.ONE);
        C_4702610.C_7307706<T> c_7307706 = new C_4702610.C_7307706<>(l, this.f_8764250, string, c_6218047);
        this.f_0139569.put(string, c_7307706);
        this.f_9422346.add(c_7307706);
    }

    public boolean m_9826013(String string, long l, C_6218047<T> c_6218047) {
        if (this.f_0139569.containsKey(string)) {
            return false;
        }

        this.m_9861700(string, l, c_6218047);
        return true;
    }

    public void m_5060772(String string, long l, C_6218047<T> c_6218047) {
        C_4702610.C_7307706<T> c_7307706 = this.f_0139569.remove(string);
        if (c_7307706 != null) {
            this.f_9422346.remove(c_7307706);
        }

        this.m_9861700(string, l, c_6218047);
    }

    private void m_0322084(NbtCompound nbtCompound) {
        NbtCompound nbtCompound2 = nbtCompound.getCompound("Callback");
        C_6218047<T> c_6218047 = this.f_4982798.m_9268915(nbtCompound2);
        if (c_6218047 != null) {
            String string = nbtCompound.getString("Name");
            long l = nbtCompound.getLong("TriggerTime");
            this.m_9826013(string, l, c_6218047);
        }
    }

    public void m_3653070(NbtList nbtList) {
        this.f_9422346.clear();
        this.f_0139569.clear();
        this.f_8764250 = UnsignedLong.ZERO;
        if (!nbtList.isEmpty()) {
            if (nbtList.getElementType() != 10) {
                f_7367757.warn("Invalid format of events: " + nbtList);
            } else {
                for (NbtElement nbtElement : nbtList) {
                    this.m_0322084((NbtCompound)nbtElement);
                }
            }
        }
    }

    private NbtCompound m_5513768(C_4702610.C_7307706<T> c_7307706) {
        NbtCompound nbtCompound = new NbtCompound();
        nbtCompound.putString("Name", c_7307706.f_2020336);
        nbtCompound.putLong("TriggerTime", c_7307706.f_8636611);
        nbtCompound.put("Callback", this.f_4982798.m_6673171(c_7307706.f_0995371));
        return nbtCompound;
    }

    public NbtList m_8407128() {
        NbtList nbtList = new NbtList();
        this.f_9422346.stream().sorted(m_2808073()).map(this::m_5513768).forEach(nbtList::add);
        return nbtList;
    }

    public static class C_7307706<T> {
        public final long f_8636611;
        public final UnsignedLong f_5898380;
        public final String f_2020336;
        public final C_6218047<T> f_0995371;

        private C_7307706(long l, UnsignedLong unsignedLong, String string, C_6218047<T> c_6218047) {
            this.f_8636611 = l;
            this.f_5898380 = unsignedLong;
            this.f_2020336 = string;
            this.f_0995371 = c_6218047;
        }
    }
}

