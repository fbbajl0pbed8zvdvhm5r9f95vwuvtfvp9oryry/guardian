package net.minecraft.util.datafix;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.ints.IntAVLTreeSet;
import it.unimi.dsi.fastutil.ints.IntSortedSet;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.unmapped.C_2182729;
import net.minecraft.unmapped.C_4191290;
import net.minecraft.unmapped.C_6383824;
import net.minecraft.unmapped.C_9475358;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DataFixerUpper implements C_4191290 {
    private static final Logger LOGGER = LogManager.getLogger();
    private final List<C_2182729> f_8869452 = Lists.newArrayList();
    private final IntSortedSet f_5311168 = new IntAVLTreeSet();
    private final Long2ObjectMap<C_6383824> f_5315687 = new Long2ObjectOpenHashMap<>();
    private final int version;

    public DataFixerUpper(Consumer<Consumer<C_2182729>> consumer, int i) {
        this.version = i;
        consumer.accept(this::m_0142049);
    }

    @Override
    public NbtCompound m_0634300(Schema schema, NbtCompound nbtCompound, int i) {
        try {
            if (i < this.version) {
                C_9475358<?> c_9475358 = schema.m_5800113(i);
                Optional<NbtElement> optional = c_9475358.m_5496294(
                    schema.m_5800113(this.version), this.m_1797381(i, this.version), DataFixes.f_3940588, nbtCompound
                );
                if (optional.isPresent() && optional.get() instanceof NbtCompound) {
                    return (NbtCompound)optional.get();
                }

                throw new IllegalStateException("Could not parse for fixing " + c_9475358);
            }
        } catch (Throwable throwable) {
            LOGGER.error("Something went wrong upgrading!", throwable);
        }

        return nbtCompound;
    }

    private int m_2584486(int i) {
        return i < this.f_5311168.firstInt() ? this.m_0841677().firstInt() - 1 : this.f_5311168.subSet(0, i + 1).lastInt();
    }

    protected C_6383824 m_1797381(int i, int j) {
        if (i >= j) {
            return C_6383824.m_3935686();
        }

        int k = this.m_2584486(DataFixes.m_4176846(i));
        int l = DataFixes.m_4176846(j);
        long m = (long)k << 32 | l;
        if (!this.f_5315687.containsKey(m)) {
            C_6383824 c_6383824 = C_6383824.m_3935686();

            for (C_2182729 c_2182729 : this.f_8869452) {
                int n = c_2182729.m_1801684();
                if (n > k && n <= l) {
                    C_6383824 c_63838242 = c_2182729.m_8929370();
                    if (c_63838242 != C_6383824.m_3935686()) {
                        if (c_6383824 == C_6383824.m_3935686()) {
                            c_6383824 = c_63838242;
                        } else {
                            c_6383824 = C_6383824.m_1918997(c_63838242, c_6383824);
                        }
                    }
                }
            }

            this.f_5315687.put(m, c_6383824);
        }

        return this.f_5315687.get(m);
    }

    private void m_0142049(C_2182729 c_2182729) {
        int i = DataFixes.m_3614928(c_2182729.m_1801684());
        if (i > this.version) {
            LOGGER.warn("Ignored fix registered for version: {} as the DataVersion of the game is: {}", i, this.version);
        } else {
            this.f_8869452.add(0, c_2182729);
            this.f_5311168.add(c_2182729.m_1801684());
        }
    }

    protected IntSortedSet m_0841677() {
        return this.f_5311168;
    }
}

