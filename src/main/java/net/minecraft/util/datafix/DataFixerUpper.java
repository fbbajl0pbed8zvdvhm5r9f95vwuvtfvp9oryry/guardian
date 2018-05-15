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
import net.minecraft.unmapped.C_15250604;
import net.minecraft.unmapped.C_43273078;
import net.minecraft.unmapped.C_50967849;
import net.minecraft.unmapped.C_78351241;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DataFixerUpper implements C_15250604 {
    private static final Logger LOGGER = LogManager.getLogger();
    private final List<C_78351241> f_96732363 = Lists.newArrayList();
    private final IntSortedSet f_26757648 = new IntAVLTreeSet();
    private final Long2ObjectMap<C_43273078> f_76114974 = new Long2ObjectOpenHashMap<>();
    private final int version;

    public DataFixerUpper(Consumer<Consumer<C_78351241>> consumer, int i) {
        this.version = i;
        consumer.accept(this::m_21450657);
    }

    @Override
    public NbtCompound m_33998567(Schema schema, NbtCompound nbtCompound, int i) {
        try {
            if (i < this.version) {
                C_50967849<?> c_50967849 = schema.m_52853153(i);
                Optional<NbtElement> optional = c_50967849.m_86989404(
                    schema.m_52853153(this.version), this.m_36651090(i, this.version), DataFixes.f_66045656, nbtCompound
                );
                if (optional.isPresent() && optional.get() instanceof NbtCompound) {
                    return (NbtCompound)optional.get();
                }

                throw new IllegalStateException("Could not parse for fixing " + c_50967849);
            }
        } catch (Throwable throwable) {
            LOGGER.error("Something went wrong upgrading!", throwable);
        }

        return nbtCompound;
    }

    private int m_74693412(int i) {
        return i < this.f_26757648.firstInt() ? this.m_18893319().firstInt() - 1 : this.f_26757648.subSet(0, i + 1).lastInt();
    }

    protected C_43273078 m_36651090(int i, int j) {
        if (i >= j) {
            return C_43273078.m_96913416();
        }

        int k = this.m_74693412(DataFixes.m_82267464(i));
        int l = DataFixes.m_82267464(j);
        long m = (long)k << 32 | l;
        if (!this.f_76114974.containsKey(m)) {
            C_43273078 c_43273078 = C_43273078.m_96913416();

            for (C_78351241 c_78351241 : this.f_96732363) {
                int n = c_78351241.m_37137692();
                if (n > k && n <= l) {
                    C_43273078 c_432730782 = c_78351241.m_41344698();
                    if (c_432730782 != C_43273078.m_96913416()) {
                        if (c_43273078 == C_43273078.m_96913416()) {
                            c_43273078 = c_432730782;
                        } else {
                            c_43273078 = C_43273078.m_66561194(c_432730782, c_43273078);
                        }
                    }
                }
            }

            this.f_76114974.put(m, c_43273078);
        }

        return this.f_76114974.get(m);
    }

    private void m_21450657(C_78351241 c_78351241) {
        int i = DataFixes.m_68753081(c_78351241.m_37137692());
        if (i > this.version) {
            LOGGER.warn("Ignored fix registered for version: {} as the DataVersion of the game is: {}", i, this.version);
        } else {
            this.f_96732363.add(0, c_78351241);
            this.f_26757648.add(c_78351241.m_37137692());
        }
    }

    protected IntSortedSet m_18893319() {
        return this.f_26757648;
    }
}

