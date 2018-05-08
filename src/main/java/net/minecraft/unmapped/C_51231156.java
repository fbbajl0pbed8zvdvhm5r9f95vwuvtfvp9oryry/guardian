package net.minecraft.unmapped;

import java.util.Optional;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtEnd;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtShort;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.ProtoChunk;

public class C_51231156 extends C_78351241 {
    public C_51231156(int i, boolean bl) {
        super(i, bl);
    }

    @Override
    public C_43273078 m_01806794() {
        C_82644596<NbtCompound> c_82644596 = C_17592268.m_30097819().m_83153719();
        C_50967849<?> c_50967849 = this.m_72622138().m_12844247(C_17592268.f_90491188);
        C_50967849<?> c_509678492 = c_50967849.m_14105428("Level");
        C_50967849<?> c_509678493 = c_509678492.m_14105428("TileTicks");
        C_82644596<?> c_826445962 = C_17592268.m_30143339("Level", c_509678492);
        C_82644596<?> c_826445963 = C_17592268.m_30143339("TileTicks", c_509678493);
        return this.m_72574737(
            "ChunkToProtoChunkFix",
            c_50967849,
            c_32811432 -> {
                Optional<? extends C_32811432<?>> optional = c_32811432.m_17268687(c_826445962);
                if (optional.isPresent()) {
                    NbtList nbtList = optional.get()
                        .m_17268687(c_826445963)
                        .map(c_32811432x -> (NbtList)c_32811432x.m_48961936(new NbtEnd()))
                        .orElseGet(NbtList::new);
                    C_32811432<?> c_328114322 = optional.get().m_57521111(c_82644596, this.m_45819653(optional.get().m_13619890(c_82644596), nbtList));
                    return c_32811432.m_95699255(c_826445962, c_328114322);
                } else {
                    return c_32811432;
                }
            }
        );
    }

    private NbtCompound m_45819653(NbtCompound nbtCompound, NbtList nbtList) {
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

