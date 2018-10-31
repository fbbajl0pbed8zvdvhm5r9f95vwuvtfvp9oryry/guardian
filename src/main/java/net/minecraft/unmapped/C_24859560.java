package net.minecraft.unmapped;

import com.mojang.datafixers.Dynamic;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.feature.decorator.EndIslandDecorator;

public class C_24859560 implements Configuration {
    private final boolean f_65353664;
    private final List<EndIslandDecorator.C_52940601> f_38875386;
    @Nullable
    private final BlockPos f_01177909;

    public C_24859560(boolean bl, List<EndIslandDecorator.C_52940601> list, @Nullable BlockPos blockPos) {
        this.f_65353664 = bl;
        this.f_38875386 = list;
        this.f_01177909 = blockPos;
    }

    public static <T> C_24859560 m_72886508(Dynamic<T> dynamic) {
        List<EndIslandDecorator.C_52940601> list = dynamic.get("spikes")
            .flatMap(Dynamic::getStream)
            .orElse(Stream.empty())
            .map(EndIslandDecorator.C_52940601::m_79311788)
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

        return new C_24859560(dynamic.getBoolean("crystalInvulnerable"), list, blockPos);
    }

    public boolean m_51264554() {
        return this.f_65353664;
    }

    public List<EndIslandDecorator.C_52940601> m_41737680() {
        return this.f_38875386;
    }

    @Nullable
    public BlockPos m_74509942() {
        return this.f_01177909;
    }
}

