package net.minecraft;

import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.datafixer.fix.LeavesFix;
import net.minecraft.util.PackedIntegerArray;

public final class class_1191$class_1192 extends class_1191$class_1193 {
    @Nullable
    private IntSet field_5689;
    @Nullable
    private IntSet field_5691;
    @Nullable
    private Int2IntMap field_5690;

    public class_1191$class_1192(Typed<?> typed, Schema schema) {
        super(typed, schema);
    }

    @Override
    protected boolean method_5076() {
        this.field_5689 = new IntOpenHashSet();
        this.field_5691 = new IntOpenHashSet();
        this.field_5690 = new Int2IntOpenHashMap();

        for (int i = 0; i < this.field_5692.size(); i++) {
            Dynamic<?> dynamic = this.field_5692.get(i);
            String string = dynamic.get("Name").asString("");
            if (LeavesFix.method_5060().containsKey(string)) {
                boolean bl = Objects.equals(dynamic.get("Properties").get("decayable").asString(""), "false");
                this.field_5689.add(i);
                this.field_5690.put(this.method_5082(string, bl, 7), i);
                this.field_5692.set(i, this.method_5072(dynamic, string, bl, 7));
            }

            if (LeavesFix.method_5053().contains(string)) {
                this.field_5691.add(i);
            }
        }

        return this.field_5689.isEmpty() && this.field_5691.isEmpty();
    }

    private Dynamic<?> method_5072(Dynamic<?> dynamic, String string, boolean bl, int i) {
        Dynamic<?> dynamic2 = dynamic.emptyMap();
        dynamic2 = dynamic2.set("persistent", dynamic2.createString(bl ? "true" : "false"));
        dynamic2 = dynamic2.set("distance", dynamic2.createString(Integer.toString(i)));
        Dynamic<?> dynamic3 = dynamic.emptyMap();
        dynamic3 = dynamic3.set("Properties", dynamic2);
        return dynamic3.set("Name", dynamic3.createString(string));
    }

    public boolean method_5068(int i) {
        return this.field_5691.contains(i);
    }

    public boolean method_5071(int i) {
        return this.field_5689.contains(i);
    }

    private int method_5065(int i) {
        return this.method_5068(i) ? 0 : Integer.parseInt(this.field_5692.get(i).get("Properties").get("distance").asString(""));
    }

    private void method_5070(int i, int j, int k) {
        Dynamic<?> dynamic = this.field_5692.get(j);
        String string = dynamic.get("Name").asString("");
        boolean bl = Objects.equals(dynamic.get("Properties").get("persistent").asString(""), "true");
        int l = this.method_5082(string, bl, k);
        if (!this.field_5690.containsKey(l)) {
            int m = this.field_5692.size();
            this.field_5689.add(m);
            this.field_5690.put(l, m);
            this.field_5692.add(this.method_5072(dynamic, string, bl, k));
        }

        int n = this.field_5690.get(l);
        if (1 << this.field_5696.getElementBits() <= n) {
            PackedIntegerArray packedIntegerArray = new PackedIntegerArray(this.field_5696.getElementBits() + 1, 4096);

            for (int o = 0; o < 4096; o++) {
                packedIntegerArray.set(o, this.field_5696.get(o));
            }

            this.field_5696 = packedIntegerArray;
        }

        this.field_5696.set(i, n);
    }
}

