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

public class C_5121313 {
    private final C_9760061 f_6495534;
    private final C_9760061 f_1051295;
    private final BlockState f_5447315;
    @Nullable
    private final NbtCompound f_2270486;

    public C_5121313(C_9760061 c_9760061, C_9760061 c_97600612, BlockState blockState) {
        this(c_9760061, c_97600612, blockState, null);
    }

    public C_5121313(C_9760061 c_9760061, C_9760061 c_97600612, BlockState blockState, @Nullable NbtCompound nbtCompound) {
        this.f_6495534 = c_9760061;
        this.f_1051295 = c_97600612;
        this.f_5447315 = blockState;
        this.f_2270486 = nbtCompound;
    }

    public boolean m_9595718(BlockState blockState, BlockState blockState2, Random random) {
        return this.f_6495534.m_6214299(blockState, random) && this.f_1051295.m_6214299(blockState2, random);
    }

    public BlockState m_0081872() {
        return this.f_5447315;
    }

    @Nullable
    public NbtCompound m_7039169() {
        return this.f_2270486;
    }

    public <T> Dynamic<T> m_8251729(DynamicOps<T> dynamicOps) {
        T object = dynamicOps.createMap(
            ImmutableMap.of(
                dynamicOps.createString("input_predicate"),
                this.f_6495534.m_2521869(dynamicOps).getValue(),
                dynamicOps.createString("location_predicate"),
                this.f_1051295.m_2521869(dynamicOps).getValue(),
                dynamicOps.createString("output_state"),
                BlockState.m_0532093(dynamicOps, this.f_5447315).getValue()
            )
        );
        return this.f_2270486 == null
            ? new Dynamic<>(dynamicOps, object)
            : new Dynamic<>(
                dynamicOps,
                dynamicOps.mergeInto(
                    object, dynamicOps.createString("output_nbt"), new Dynamic<>(NbtOps.INSTANCE, this.f_2270486).convert(dynamicOps).getValue()
                )
            );
    }

    public static <T> C_5121313 m_5614208(Dynamic<T> dynamic) {
        Dynamic<T> dynamic2 = dynamic.get("input_predicate").orElse(dynamic.emptyMap());
        Dynamic<T> dynamic3 = dynamic.get("location_predicate").orElse(dynamic.emptyMap());
        C_9760061 c_9760061 = C_6023402.m_4300857(dynamic2, Registry.f_9533145, "predicate_type", C_3214853.f_0104300);
        C_9760061 c_97600612 = C_6023402.m_4300857(dynamic3, Registry.f_9533145, "predicate_type", C_3214853.f_0104300);
        BlockState blockState = BlockState.m_3594061(dynamic.get("output_state").orElse(dynamic.emptyMap()));
        NbtCompound nbtCompound = (NbtCompound)dynamic.get("output_nbt").map(dynamicx -> dynamicx.convert(NbtOps.INSTANCE).getValue()).orElse(null);
        return new C_5121313(c_9760061, c_97600612, blockState, nbtCompound);
    }
}

