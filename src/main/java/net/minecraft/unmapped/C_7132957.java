package net.minecraft.unmapped;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.SectionPos;
import net.minecraft.world.LightType;
import net.minecraft.world.chunk.ChunkNibbleStorage;

public class C_7132957 extends C_3449060<C_7132957.C_0119819> {
    protected C_7132957(C_4983465 c_4983465) {
        super(LightType.BLOCK, c_4983465, new C_7132957.C_0119819(new Long2ObjectOpenHashMap<>()));
    }

    @Override
    protected int m_6791745(long l) {
        long m = SectionPos.blockToSectionPos(l);
        ChunkNibbleStorage chunkNibbleStorage = this.m_3117414(m, false);
        return chunkNibbleStorage == null
            ? 0
            : chunkNibbleStorage.get(
                SectionPos.blockToLocalCoord(BlockPos.parseX(l)),
                SectionPos.blockToLocalCoord(BlockPos.parseY(l)),
                SectionPos.blockToLocalCoord(BlockPos.parseZ(l))
            );
    }

    public static final class C_0119819 extends C_3403949<C_7132957.C_0119819> {
        public C_0119819(Long2ObjectOpenHashMap<ChunkNibbleStorage> long2ObjectOpenHashMap) {
            super(long2ObjectOpenHashMap);
        }

        public C_7132957.C_0119819 m_1385441() {
            return new C_7132957.C_0119819(this.f_8623067.clone());
        }
    }
}

