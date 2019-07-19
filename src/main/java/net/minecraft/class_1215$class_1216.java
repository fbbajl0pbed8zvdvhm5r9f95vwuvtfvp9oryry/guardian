package net.minecraft;

import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.Objects;
import javax.annotation.Nullable;

public final class class_1215$class_1216 extends class_1191$class_1193 {
    @Nullable
    private IntSet field_5741;

    public class_1215$class_1216(Typed<?> typed, Schema schema) {
        super(typed, schema);
    }

    @Override
    protected boolean method_5076() {
        this.field_5741 = new IntOpenHashSet();

        for (int i = 0; i < this.field_5692.size(); i++) {
            Dynamic<?> dynamic = this.field_5692.get(i);
            String string = dynamic.get("Name").asString("");
            if (Objects.equals(string, "minecraft:trapped_chest")) {
                this.field_5741.add(i);
            }
        }

        return this.field_5741.isEmpty();
    }

    public boolean method_5180(int i) {
        return this.field_5741.contains(i);
    }
}

