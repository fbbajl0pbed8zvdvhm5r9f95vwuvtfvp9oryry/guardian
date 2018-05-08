package net.minecraft.unmapped;

import java.util.Optional;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public class C_6984930 extends C_2182729 {
    public C_6984930(int i, boolean bl) {
        super(i, bl);
    }

    private void m_7776721(NbtCompound nbtCompound) {
        if (nbtCompound.contains("display", 10)) {
            NbtCompound nbtCompound2 = nbtCompound.getCompound("display");
            if (nbtCompound2.contains("Name", 8)) {
                nbtCompound2.putString("Name", Text.Serializer.toJson(new LiteralText(nbtCompound2.getString("Name"))));
            } else if (nbtCompound2.contains("LocName", 8)) {
                nbtCompound2.putString("Name", Text.Serializer.toJson(new TranslatableText(nbtCompound2.getString("LocName"))));
                nbtCompound2.remove("LocName");
            }
        }
    }

    @Override
    public C_6383824 m_2569017() {
        C_9475358<?> c_9475358 = this.m_6724949().m_2073957(C_3580359.f_3739301);
        C_9475358<?> c_94753582 = c_9475358.m_7960740("tag");
        C_4742812<NbtCompound> c_4742812 = C_3580359.m_3300846().m_5629522();
        C_4742812<?> c_47428122 = C_3580359.m_8534045("tag", c_94753582);
        return this.m_2540837("ItemCustomNameToComponentFix", c_9475358, c_2062529 -> {
            Optional<? extends C_2062529<?>> optional = c_2062529.m_9067389(c_47428122);
            if (optional.isPresent()) {
                NbtCompound nbtCompound = optional.get().m_9099615(c_4742812);
                this.m_7776721(nbtCompound);
                C_2062529<?> c_20625292 = optional.get().m_1112527(c_4742812, nbtCompound);
                return c_2062529.m_2792316(c_47428122, c_20625292);
            } else {
                return c_2062529;
            }
        });
    }
}

