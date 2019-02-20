package net.minecraft.unmapped;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.SectionPos;
import net.minecraft.world.LightType;
import net.minecraft.world.chunk.ChunkNibbleStorage;

public class C_64609550 extends C_60041178<C_64609550.C_49127402> {
    protected C_64609550(C_23010493 c_23010493) {
        super(LightType.BLOCK, c_23010493, new C_64609550.C_49127402(new Long2ObjectOpenHashMap<>()));
    }

    @Override
    protected int m_76184289(long l) {
        long m = SectionPos.blockToSectionPos(l);
        ChunkNibbleStorage chunkNibbleStorage = this.m_46496608(m, false);
        return chunkNibbleStorage == null
            ? 0
            : chunkNibbleStorage.get(
                SectionPos.blockToLocalCoord(BlockPos.parseX(l)),
                SectionPos.blockToLocalCoord(BlockPos.parseY(l)),
                SectionPos.blockToLocalCoord(BlockPos.parseZ(l))
            );
    }

    public static final class C_49127402 extends C_76216631<C_64609550.C_49127402> {
        public C_49127402(Long2ObjectOpenHashMap<ChunkNibbleStorage> long2ObjectOpenHashMap) {
            super(long2ObjectOpenHashMap);
        }

        public C_64609550.C_49127402 m_14490044() {
            return new C_64609550.C_49127402(this.f_12996179.clone());
        }
    }
}

