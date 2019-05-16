package net.minecraft.unmapped;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.SectionPos;
import net.minecraft.world.LightType;
import net.minecraft.world.chunk.ChunkNibbleStorage;

public class C_04050123 implements C_41719563 {
    @Nullable
    private final C_71862855<?, ?> f_41914560;
    @Nullable
    private final C_71862855<?, ?> f_93597081;

    public C_04050123(C_23010493 c_23010493, boolean bl, boolean bl2) {
        this.f_41914560 = bl ? new C_01720457(c_23010493) : null;
        this.f_93597081 = bl2 ? new C_59066888(c_23010493) : null;
    }

    public void m_19826746(BlockPos blockPos) {
        if (this.f_41914560 != null) {
            this.f_41914560.m_03494719(blockPos);
        }

        if (this.f_93597081 != null) {
            this.f_93597081.m_03494719(blockPos);
        }
    }

    public void m_53998397(BlockPos blockPos, int i) {
        if (this.f_41914560 != null) {
            this.f_41914560.m_46881776(blockPos, i);
        }
    }

    public boolean m_56287915() {
        return this.f_93597081 != null && this.f_93597081.m_39898025() ? true : this.f_41914560 != null && this.f_41914560.m_39898025();
    }

    public int m_21235404(int i, boolean bl, boolean bl2) {
        if (this.f_41914560 != null && this.f_93597081 != null) {
            int j = i / 2;
            int k = this.f_41914560.m_18181192(j, bl, bl2);
            int l = i - j + k;
            int m = this.f_93597081.m_18181192(l, bl, bl2);
            return k == 0 && m > 0 ? this.f_41914560.m_18181192(m, bl, bl2) : m;
        } else if (this.f_41914560 != null) {
            return this.f_41914560.m_18181192(i, bl, bl2);
        } else {
            return this.f_93597081 != null ? this.f_93597081.m_18181192(i, bl, bl2) : i;
        }
    }

    @Override
    public void m_45169760(SectionPos sectionPos, boolean bl) {
        if (this.f_41914560 != null) {
            this.f_41914560.m_45169760(sectionPos, bl);
        }

        if (this.f_93597081 != null) {
            this.f_93597081.m_45169760(sectionPos, bl);
        }
    }

    public void m_60985086(ChunkPos chunkPos, boolean bl) {
        if (this.f_41914560 != null) {
            this.f_41914560.m_33580596(chunkPos, bl);
        }

        if (this.f_93597081 != null) {
            this.f_93597081.m_33580596(chunkPos, bl);
        }
    }

    public C_30229235 m_29793286(LightType lightType) {
        if (lightType == LightType.BLOCK) {
            return this.f_41914560 == null ? C_30229235.C_51991533.INSTANCE : this.f_41914560;
        } else {
            return this.f_93597081 == null ? C_30229235.C_51991533.INSTANCE : this.f_93597081;
        }
    }

    @Environment(EnvType.CLIENT)
    public String m_83823253(LightType lightType, SectionPos sectionPos) {
        if (lightType == LightType.BLOCK) {
            if (this.f_41914560 != null) {
                return this.f_41914560.m_37827194(sectionPos.toLong());
            }
        } else if (this.f_93597081 != null) {
            return this.f_93597081.m_37827194(sectionPos.toLong());
        }

        return "n/a";
    }

    public void m_99490266(LightType lightType, SectionPos sectionPos, @Nullable ChunkNibbleStorage chunkNibbleStorage) {
        if (lightType == LightType.BLOCK) {
            if (this.f_41914560 != null) {
                this.f_41914560.m_72142591(sectionPos.toLong(), chunkNibbleStorage);
            }
        } else if (this.f_93597081 != null) {
            this.f_93597081.m_72142591(sectionPos.toLong(), chunkNibbleStorage);
        }
    }

    public void m_78827258(ChunkPos chunkPos, boolean bl) {
        if (this.f_41914560 != null) {
            this.f_41914560.m_09733905(chunkPos, bl);
        }

        if (this.f_93597081 != null) {
            this.f_93597081.m_09733905(chunkPos, bl);
        }
    }
}

