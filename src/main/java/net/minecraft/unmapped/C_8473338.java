package net.minecraft.unmapped;

import java.util.Objects;
import java.util.function.Function;
import net.minecraft.nbt.NbtCompound;

public abstract class C_8473338 extends C_2182729 {
    private final String f_3099365;

    public C_8473338(int i, String string) {
        super(i, false);
        this.f_3099365 = string;
    }

    @Override
    public C_6383824 m_2569017() {
        C_9475358<?> c_9475358 = this.m_6724949().m_2073957(C_3580359.f_8006064);
        C_9475358<C_3327223<String, String>> c_94753582 = C_3580359.m_5125751("block_name", C_3580359.m_0433448());
        if (!Objects.equals(c_9475358, c_94753582)) {
            throw new IllegalStateException("block type is not what was expected.");
        }

        C_6383824 c_6383824 = this.m_3175980(this.f_3099365 + " for block", c_94753582, c_3327223 -> c_3327223.m_2027688(this::m_3960166));
        C_4742812<NbtCompound> c_4742812 = C_3580359.m_3300846().m_5629522();
        C_6383824 c_63838242 = this.m_2540837(this.f_3099365 + " for block_state", this.m_6724949().m_2073957(C_3580359.f_5092771), c_2062529 -> {
            NbtCompound nbtCompound = c_2062529.m_9099615(c_4742812);
            if (nbtCompound.contains("Name", 8)) {
                String string = nbtCompound.getString("Name");
                nbtCompound.putString("Name", this.m_3960166(string));
                return c_2062529.m_1112527(c_4742812, nbtCompound);
            } else {
                return c_2062529;
            }
        });
        return C_6383824.m_1918997(c_6383824, c_63838242);
    }

    protected abstract String m_3960166(String string);

    public static C_2182729 m_7519824(int i, String string, final Function<String, String> function) {
        return new C_8473338(i, string) {
            @Override
            protected String m_3960166(String string) {
                return function.apply(string);
            }
        };
    }
}

