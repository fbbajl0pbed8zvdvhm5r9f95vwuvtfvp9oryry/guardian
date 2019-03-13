package net.minecraft.unmapped;

import com.mojang.datafixers.DataFixTypes;
import com.mojang.datafixers.DataFixer;
import java.io.File;
import java.io.IOException;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.storage.RegionIo;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.gen.structure.LegacyStructureDataHandler;
import net.minecraft.world.storage.SavedDataStorage;

public class C_5798871 extends RegionIo {
    protected final DataFixer f_5124831;
    @Nullable
    private LegacyStructureDataHandler f_2823737;

    public C_5798871(File file, DataFixer dataFixer) {
        super(file);
        this.f_5124831 = dataFixer;
    }

    public NbtCompound m_7550732(DimensionType dimensionType, Supplier<SavedDataStorage> supplier, NbtCompound nbtCompound) {
        int i = m_4726830(nbtCompound);
        int j = 1493;
        if (i < 1493) {
            nbtCompound = NbtUtils.fix(this.f_5124831, DataFixTypes.CHUNK, nbtCompound, i, 1493);
            if (nbtCompound.getCompound("Level").getBoolean("hasLegacyStructureData")) {
                if (this.f_2823737 == null) {
                    this.f_2823737 = LegacyStructureDataHandler.forDimension(dimensionType, supplier.get());
                }

                nbtCompound = this.f_2823737.update(nbtCompound);
            }
        }

        nbtCompound = NbtUtils.fix(this.f_5124831, DataFixTypes.CHUNK, nbtCompound, Math.max(1493, i));
        if (i < SharedConstants.m_0171173().getWorldVersion()) {
            nbtCompound.putInt("DataVersion", SharedConstants.m_0171173().getWorldVersion());
        }

        return nbtCompound;
    }

    public static int m_4726830(NbtCompound nbtCompound) {
        return nbtCompound.contains("DataVersion", 99) ? nbtCompound.getInt("DataVersion") : -1;
    }

    @Override
    public void m_2859614(ChunkPos chunkPos, NbtCompound nbtCompound) throws IOException {
        super.m_2859614(chunkPos, nbtCompound);
        if (this.f_2823737 != null) {
            this.f_2823737.removeIndex(chunkPos.toLong());
        }
    }
}

