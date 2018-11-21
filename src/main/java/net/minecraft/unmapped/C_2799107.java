package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.feature.decorator.EndIslandDecorator;

public class C_2799107 implements Configuration {
    private final boolean f_8513783;
    private final List<EndIslandDecorator.C_2547748> f_4527547;
    @Nullable
    private final BlockPos f_4326497;

    public C_2799107(boolean bl, List<EndIslandDecorator.C_2547748> list, @Nullable BlockPos blockPos) {
        this.f_8513783 = bl;
        this.f_4527547 = list;
        this.f_4326497 = blockPos;
    }

    @Override
    public <T> Dynamic<T> m_0420110(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("crystalInvulnerable"),
                    dynamicOps.createBoolean(this.f_8513783),
                    dynamicOps.createString("spikes"),
                    dynamicOps.createList(this.f_4527547.stream().map(c_2547748 -> c_2547748.m_8864395(dynamicOps).getValue())),
                    dynamicOps.createString("crystalBeamTarget"),
                    this.f_4326497 == null
                        ? dynamicOps.createList(Stream.empty())
                        : dynamicOps.createList(
                            IntStream.of(this.f_4326497.getX(), this.f_4326497.getY(), this.f_4326497.getZ()).mapToObj(dynamicOps::createInt)
                        )
                )
            )
        );
    }

    public static <T> C_2799107 m_4538967(Dynamic<T> dynamic) {
        List<EndIslandDecorator.C_2547748> list = dynamic.get("spikes")
            .flatMap(Dynamic::getStream)
            .orElse(Stream.empty())
            .map(EndIslandDecorator.C_2547748::m_5009190)
            .collect(Collectors.toList());
        List<Number> list2 = dynamic.get("crystalBeamTarget")
            .flatMap(Dynamic::getStream)
            .map(stream -> stream.map(dynamicx -> dynamicx.getNumberValue(0)))
            .orElseGet(Stream::empty)
            .collect(Collectors.toList());
        BlockPos blockPos;
        if (list2.size() == 3) {
            blockPos = new BlockPos(list2.get(0).intValue(), list2.get(1).intValue(), list2.get(2).intValue());
        } else {
            blockPos = null;
        }

        return new C_2799107(dynamic.getBoolean("crystalInvulnerable"), list, blockPos);
    }

    public boolean m_8504640() {
        return this.f_8513783;
    }

    public List<EndIslandDecorator.C_2547748> m_2923712() {
        return this.f_4527547;
    }

    @Nullable
    public BlockPos m_0932009() {
        return this.f_4326497;
    }
}

