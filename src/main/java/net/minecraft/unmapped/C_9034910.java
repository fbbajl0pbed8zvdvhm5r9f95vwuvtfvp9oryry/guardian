package net.minecraft.unmapped;

import java.util.Optional;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtEnd;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtShort;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.ProtoChunk;

public class C_9034910 extends C_2182729 {
    public C_9034910(int i, boolean bl) {
        super(i, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        C_4742812<NbtCompound> c_4742812 = C_3580359.m_3300846().m_5629522();
        C_9475358<?> c_9475358 = this.m_6724949().m_2073957(C_3580359.f_6861002);
        C_9475358<?> c_94753582 = c_9475358.m_7960740("Level");
        C_9475358<?> c_94753583 = c_94753582.m_7960740("TileTicks");
        C_4742812<?> c_47428122 = C_3580359.m_8534045("Level", c_94753582);
        C_4742812<?> c_47428123 = C_3580359.m_8534045("TileTicks", c_94753583);
        return this.m_2540837("ChunkToProtoChunkFix", c_9475358, c_2062529 -> {
            Optional<? extends C_2062529<?>> optional = c_2062529.m_9067389(c_47428122);
            if (optional.isPresent()) {
                NbtList nbtList = optional.get().m_9067389(c_47428123).map(c_2062529x -> (NbtList)c_2062529x.m_0909115(new NbtEnd())).orElseGet(NbtList::new);
                C_2062529<?> c_20625292 = optional.get().m_1112527(c_4742812, this.m_7496976(optional.get().m_9099615(c_4742812), nbtList));
                return c_2062529.m_2792316(c_47428122, c_20625292);
            } else {
                return c_2062529;
            }
        });
    }

    private NbtCompound m_7496976(NbtCompound nbtCompound, NbtList nbtList) {
        ChunkStatus chunkStatus = ChunkStatus.EMPTY;
        if (nbtCompound.getBoolean("TerrainPopulated") && (!nbtCompound.contains("LightPopulated", 99) || nbtCompound.getBoolean("LightPopulated"))) {
            chunkStatus = ChunkStatus.MOBS_SPAWNED;
        }

        nbtCompound.putString("Status", chunkStatus.getKey());
        if (chunkStatus != ChunkStatus.EMPTY) {
            if (nbtCompound.contains("Biomes", 7)) {
                byte[] bs = nbtCompound.getByteArray("Biomes");
                int[] is = new int[256];

                for (int i = 0; i < is.length; i++) {
                    if (i < bs.length) {
                        is[i] = bs[i] & 255;
                    }
                }

                nbtCompound.putIntArray("Biomes", is);
            }

            NbtList nbtList2 = new NbtList();

            for (int j = 0; j < 16; j++) {
                nbtList2.add(new NbtList());
            }

            if (!nbtList.isEmpty()) {
                for (int k = 0; k < nbtList.size(); k++) {
                    NbtCompound nbtCompound2 = nbtList.getCompound(k);
                    int l = nbtCompound2.getInt("x");
                    int m = nbtCompound2.getInt("y");
                    int n = nbtCompound2.getInt("z");
                    short s = ProtoChunk.packBlockPos(new BlockPos(l, m, n));
                    nbtList2.getList(m >> 4).add(new NbtShort(s));
                }

                nbtCompound.put("ToBeTicked", nbtList2);
            }
        }

        return nbtCompound;
    }
}

