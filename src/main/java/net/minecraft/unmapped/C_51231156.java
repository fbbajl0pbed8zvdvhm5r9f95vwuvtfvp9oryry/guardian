package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtEnd;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtShort;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.ProtoChunk;

public class C_51231156 extends C_78351241 {
    public C_51231156(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    public C_43273078 m_01806794() {
        C_50967849<?> c_50967849 = this.m_72622138().m_12844247(C_17592268.f_90491188);
        C_50967849<?> c_509678492 = this.m_25473915().m_12844247(C_17592268.f_90491188);
        C_50967849<?> c_509678493 = c_50967849.m_14105428("Level");
        C_50967849<?> c_509678494 = c_509678492.m_14105428("Level");
        C_50967849<?> c_509678495 = c_509678493.m_14105428("TileTicks");
        C_82644596<?> c_82644596 = C_17592268.m_30143339("Level", c_509678493);
        C_82644596<?> c_826445962 = C_17592268.m_30143339("TileTicks", c_509678495);
        return this.m_17688254(
            "ChunkToProtoChunkFix",
            c_50967849,
            this.m_25473915().m_12844247(C_17592268.f_90491188),
            c_32811432 -> c_32811432.m_80759990(
                c_82644596,
                c_509678494,
                c_32811432x -> {
                    NbtList nbtList = c_32811432x.m_17268687(c_826445962)
                        .map(c_32811432xx -> (NbtList)c_32811432xx.m_48961936(new NbtEnd()))
                        .orElseGet(NbtList::new);
                    return c_509678494.m_85950793(
                            c_32811432x.m_21880976(C_17592268.m_72489512(), nbtCompound -> this.m_45819653(nbtCompound, nbtList)).m_48961936(new NbtEnd())
                        )
                        .m_43755248()
                        .orElseThrow(() -> new IllegalStateException("Could not read the new chunk"));
                }
            )
        );
    }

    private NbtCompound m_45819653(NbtCompound nbtCompound, NbtList nbtList) {
        ChunkStatus chunkStatus = ChunkStatus.EMPTY;
        if (nbtCompound.getBoolean("TerrainPopulated") && (!nbtCompound.contains("LightPopulated", 99) || nbtCompound.getBoolean("LightPopulated"))) {
            chunkStatus = ChunkStatus.MOBS_SPAWNED;
        }

        nbtCompound.putString("Status", chunkStatus.getKey());
        nbtCompound.putBoolean("hasLegacyStructureData", true);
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

