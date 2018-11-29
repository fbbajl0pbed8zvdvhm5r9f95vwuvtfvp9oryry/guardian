package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.state.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtOps;
import net.minecraft.util.registry.Registry;

public class C_81010548 {
    private final C_39791074 f_41739900;
    private final C_39791074 f_84211435;
    private final BlockState f_67873411;
    @Nullable
    private final NbtCompound f_64377791;

    public C_81010548(C_39791074 c_39791074, C_39791074 c_397910742, BlockState blockState) {
        this(c_39791074, c_397910742, blockState, null);
    }

    public C_81010548(C_39791074 c_39791074, C_39791074 c_397910742, BlockState blockState, @Nullable NbtCompound nbtCompound) {
        this.f_41739900 = c_39791074;
        this.f_84211435 = c_397910742;
        this.f_67873411 = blockState;
        this.f_64377791 = nbtCompound;
    }

    public boolean m_43864319(BlockState blockState, BlockState blockState2, Random random) {
        return this.f_41739900.m_40270976(blockState, random) && this.f_84211435.m_40270976(blockState2, random);
    }

    public BlockState m_01002365() {
        return this.f_67873411;
    }

    @Nullable
    public NbtCompound m_18236393() {
        return this.f_64377791;
    }

    public <T> Dynamic<T> m_76603090(DynamicOps<T> dynamicOps) {
        T object = dynamicOps.createMap(
            ImmutableMap.of(
                dynamicOps.createString("input_predicate"),
                this.f_41739900.m_50710670(dynamicOps).getValue(),
                dynamicOps.createString("location_predicate"),
                this.f_84211435.m_50710670(dynamicOps).getValue(),
                dynamicOps.createString("output_state"),
                BlockState.m_12177257(dynamicOps, this.f_67873411).getValue()
            )
        );
        return this.f_64377791 == null
            ? new Dynamic<>(dynamicOps, object)
            : new Dynamic<>(
                dynamicOps,
                dynamicOps.mergeInto(
                    object, dynamicOps.createString("output_nbt"), new Dynamic<>(NbtOps.INSTANCE, this.f_64377791).convert(dynamicOps).getValue()
                )
            );
    }

    public static <T> C_81010548 m_57850850(Dynamic<T> dynamic) {
        Dynamic<T> dynamic2 = dynamic.get("input_predicate").orElse(dynamic.emptyMap());
        Dynamic<T> dynamic3 = dynamic.get("location_predicate").orElse(dynamic.emptyMap());
        C_39791074 c_39791074 = C_70705804.m_66802779(dynamic2, Registry.RULE_TEST, "predicate_type", C_54292313.f_35333305);
        C_39791074 c_397910742 = C_70705804.m_66802779(dynamic3, Registry.RULE_TEST, "predicate_type", C_54292313.f_35333305);
        BlockState blockState = BlockState.m_49083147(dynamic.get("output_state").orElse(dynamic.emptyMap()));
        NbtCompound nbtCompound = (NbtCompound)dynamic.get("output_nbt").map(dynamicx -> dynamicx.convert(NbtOps.INSTANCE).getValue()).orElse(null);
        return new C_81010548(c_39791074, c_397910742, blockState, nbtCompound);
    }
}

