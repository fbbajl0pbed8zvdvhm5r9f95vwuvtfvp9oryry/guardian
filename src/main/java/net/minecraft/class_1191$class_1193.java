package net.minecraft;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.datafixer.TypeReferences;
import net.minecraft.datafixer.fix.LeavesFix;
import net.minecraft.util.PackedIntegerArray;

public abstract class class_1191$class_1193 {
    private final Type<Pair<String, Dynamic<?>>> field_5695 = DSL.named(TypeReferences.BLOCK_STATE.typeName(), DSL.remainderType());
    protected final OpticFinder<List<Pair<String, Dynamic<?>>>> field_5693 = DSL.fieldFinder("Palette", DSL.list(this.field_5695));
    protected final List<Dynamic<?>> field_5692;
    protected final int field_5694;
    @Nullable
    protected PackedIntegerArray field_5696;

    public class_1191$class_1193(Typed<?> typed, Schema schema) {
        if (!Objects.equals(schema.getType(TypeReferences.BLOCK_STATE), this.field_5695)) {
            throw new IllegalStateException("Block state type is not what was expected.");
        }

        Optional<List<Pair<String, Dynamic<?>>>> optional = typed.getOptional(this.field_5693);
        this.field_5692 = optional.<List>map(list -> list.stream().map(Pair::getSecond).collect(Collectors.toList())).orElse(ImmutableList.of());
        Dynamic<?> dynamic = typed.get(DSL.remainderFinder());
        this.field_5694 = dynamic.get("Y").asInt(0);
        this.method_5074(dynamic);
    }

    protected void method_5074(Dynamic<?> dynamic) {
        if (this.method_5076()) {
            this.field_5696 = null;
        } else {
            long[] ls = dynamic.get("BlockStates").asLongStreamOpt().get().toArray();
            int i = Math.max(4, DataFixUtils.ceillog2(this.field_5692.size()));
            this.field_5696 = new PackedIntegerArray(i, 4096, ls);
        }
    }

    public Typed<?> method_5083(Typed<?> typed) {
        return this.method_5079()
            ? typed
            : typed.update(DSL.remainderFinder(), dynamic -> dynamic.set("BlockStates", dynamic.createLongList(Arrays.stream(this.field_5696.getStorage()))))
                .set(
                    this.field_5693,
                    this.field_5692.stream().map(dynamic -> Pair.of(TypeReferences.BLOCK_STATE.typeName(), dynamic)).collect(Collectors.toList())
                );
    }

    public boolean method_5079() {
        return this.field_5696 == null;
    }

    public int method_5075(int i) {
        return this.field_5696.get(i);
    }

    protected int method_5082(String string, boolean bl, int i) {
        return LeavesFix.method_5060().get(string) << 5 | (bl ? 16 : 0) | i;
    }

    int method_5077() {
        return this.field_5694;
    }

    protected abstract boolean method_5076();
}

