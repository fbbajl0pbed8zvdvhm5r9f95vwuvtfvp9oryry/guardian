package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtShort;
import net.minecraft.util.datafix.DataFix;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.ProtoChunk;

public class C_51231156 extends DataFix {
    public C_51231156(int i) {
        super(i);
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        if (nbtCompound.contains("Level", 10)) {
            NbtCompound nbtCompound2 = nbtCompound.getCompound("Level");
            NbtCompound nbtCompound3 = new NbtCompound();
            ChunkStatus chunkStatus = ChunkStatus.EMPTY;
            if (nbtCompound2.getBoolean("TerrainPopulated") && nbtCompound2.getBoolean("LightPopulated")) {
                chunkStatus = ChunkStatus.MOBS_SPAWNED;
            }

            nbtCompound3.putString("Status", chunkStatus.getKey());
            if (nbtCompound2.contains("xPos", 99)) {
                nbtCompound3.put("xPos", nbtCompound2.get("xPos"));
            }

            if (nbtCompound2.contains("zPos", 99)) {
                nbtCompound3.put("zPos", nbtCompound2.get("zPos"));
            }

            if (chunkStatus != ChunkStatus.EMPTY) {
                if (nbtCompound2.contains("Biomes", 7)) {
                    byte[] bs = nbtCompound2.getByteArray("Biomes");
                    int[] is = new int[256];

                    for (int i = 0; i < is.length; i++) {
                        if (i < bs.length) {
                            is[i] = bs[i] & 255;
                        }
                    }

                    nbtCompound3.putIntArray("Biomes", is);
                }

                if (nbtCompound2.contains("Sections", 9)) {
                    nbtCompound3.put("Sections", nbtCompound2.get("Sections"));
                }

                if (nbtCompound2.contains("Entities", 9)) {
                    nbtCompound3.put("Entities", nbtCompound2.get("Entities"));
                }

                if (nbtCompound2.contains("TileEntities", 9)) {
                    nbtCompound3.put("TileEntities", nbtCompound2.get("TileEntities"));
                }

                if (nbtCompound2.contains("TileTicks", 9)) {
                    NbtList nbtList = nbtCompound2.getList("TileTicks", 10);
                    NbtList nbtList2 = new NbtList();

                    for (int j = 0; j < 16; j++) {
                        nbtList2.addElement(new NbtList());
                    }

                    for (int k = 0; k < nbtList.size(); k++) {
                        NbtCompound nbtCompound4 = nbtList.getCompound(k);
                        int l = nbtCompound4.getInt("x");
                        int m = nbtCompound4.getInt("y");
                        int n = nbtCompound4.getInt("z");
                        short s = ProtoChunk.packBlockPos(new BlockPos(l, m, n));
                        nbtList2.getList(m >> 4).addElement(new NbtShort(s));
                    }

                    nbtCompound3.put("ToBeTicked", nbtList2);
                }

                if (nbtCompound2.contains("UpgradeData", 10)) {
                    nbtCompound3.put("UpgradeData", nbtCompound2.get("UpgradeData"));
                }
            }

            nbtCompound.put("Level", nbtCompound3);
        }

        return nbtCompound;
    }
}

