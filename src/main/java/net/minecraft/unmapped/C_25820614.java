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

public class C_25820614 extends RegionIo {
    protected final DataFixer f_61735610;
    @Nullable
    private LegacyStructureDataHandler f_44309392;

    public C_25820614(File file, DataFixer dataFixer) {
        super(file);
        this.f_61735610 = dataFixer;
    }

    public NbtCompound m_34071739(DimensionType dimensionType, Supplier<SavedDataStorage> supplier, NbtCompound nbtCompound) {
        int i = m_22498096(nbtCompound);
        int j = 1493;
        if (i < 1493) {
            nbtCompound = NbtUtils.fix(this.f_61735610, DataFixTypes.CHUNK, nbtCompound, i, 1493);
            if (nbtCompound.getCompound("Level").getBoolean("hasLegacyStructureData")) {
                if (this.f_44309392 == null) {
                    this.f_44309392 = LegacyStructureDataHandler.forDimension(dimensionType, supplier.get());
                }

                nbtCompound = this.f_44309392.update(nbtCompound);
            }
        }

        nbtCompound = NbtUtils.fix(this.f_61735610, DataFixTypes.CHUNK, nbtCompound, Math.max(1493, i));
        if (i < SharedConstants.m_66841122().getWorldVersion()) {
            nbtCompound.putInt("DataVersion", SharedConstants.m_66841122().getWorldVersion());
        }

        return nbtCompound;
    }

    public static int m_22498096(NbtCompound nbtCompound) {
        return nbtCompound.contains("DataVersion", 99) ? nbtCompound.getInt("DataVersion") : -1;
    }

    @Override
    public void m_69077461(ChunkPos chunkPos, NbtCompound nbtCompound) throws IOException {
        super.m_69077461(chunkPos, nbtCompound);
        if (this.f_44309392 != null) {
            this.f_44309392.removeIndex(chunkPos.toLong());
        }
    }
}

