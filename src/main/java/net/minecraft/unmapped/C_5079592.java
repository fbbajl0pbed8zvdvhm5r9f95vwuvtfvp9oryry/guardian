package net.minecraft.unmapped;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.SectionPos;
import net.minecraft.world.LightType;
import net.minecraft.world.chunk.ChunkNibbleStorage;

public class C_5079592 implements C_1531917 {
    @Nullable
    private final C_9800569<?, ?> f_4723522;
    @Nullable
    private final C_9800569<?, ?> f_0282087;

    public C_5079592(C_4983465 c_4983465, boolean bl, boolean bl2) {
        this.f_4723522 = bl ? new C_0686013(c_4983465) : null;
        this.f_0282087 = bl2 ? new C_2127940(c_4983465) : null;
    }

    public void m_2065530(BlockPos blockPos) {
        if (this.f_4723522 != null) {
            this.f_4723522.m_7979386(blockPos);
        }

        if (this.f_0282087 != null) {
            this.f_0282087.m_7979386(blockPos);
        }
    }

    public void m_6088664(BlockPos blockPos, int i) {
        if (this.f_4723522 != null) {
            this.f_4723522.m_2866815(blockPos, i);
        }
    }

    public boolean m_9257012() {
        return this.f_0282087 != null && this.f_0282087.m_6833204() ? true : this.f_4723522 != null && this.f_4723522.m_6833204();
    }

    public int m_6588904(int i, boolean bl, boolean bl2) {
        if (this.f_4723522 != null && this.f_0282087 != null) {
            int j = i / 2;
            int k = this.f_4723522.m_7713225(j, bl, bl2);
            int l = i - j + k;
            int m = this.f_0282087.m_7713225(l, bl, bl2);
            return k == 0 && m > 0 ? this.f_4723522.m_7713225(m, bl, bl2) : m;
        } else if (this.f_4723522 != null) {
            return this.f_4723522.m_7713225(i, bl, bl2);
        } else {
            return this.f_0282087 != null ? this.f_0282087.m_7713225(i, bl, bl2) : i;
        }
    }

    @Override
    public void m_3567210(SectionPos sectionPos, boolean bl) {
        if (this.f_4723522 != null) {
            this.f_4723522.m_3567210(sectionPos, bl);
        }

        if (this.f_0282087 != null) {
            this.f_0282087.m_3567210(sectionPos, bl);
        }
    }

    public void m_0306347(ChunkPos chunkPos, boolean bl) {
        if (this.f_4723522 != null) {
            this.f_4723522.m_3077572(chunkPos, bl);
        }

        if (this.f_0282087 != null) {
            this.f_0282087.m_3077572(chunkPos, bl);
        }
    }

    public C_9768178 m_5433833(LightType lightType) {
        if (lightType == LightType.BLOCK) {
            return this.f_4723522 == null ? C_9768178.C_0660484.f_8758563 : this.f_4723522;
        } else {
            return this.f_0282087 == null ? C_9768178.C_0660484.f_8758563 : this.f_0282087;
        }
    }

    @Environment(EnvType.CLIENT)
    public String m_1852599(LightType lightType, SectionPos sectionPos) {
        if (lightType == LightType.BLOCK) {
            if (this.f_4723522 != null) {
                return this.f_4723522.m_2119320(sectionPos.toLong());
            }
        } else if (this.f_0282087 != null) {
            return this.f_0282087.m_2119320(sectionPos.toLong());
        }

        return "n/a";
    }

    public void m_2414596(LightType lightType, SectionPos sectionPos, @Nullable ChunkNibbleStorage chunkNibbleStorage) {
        if (lightType == LightType.BLOCK) {
            if (this.f_4723522 != null) {
                this.f_4723522.m_8968193(sectionPos.toLong(), chunkNibbleStorage);
            }
        } else if (this.f_0282087 != null) {
            this.f_0282087.m_8968193(sectionPos.toLong(), chunkNibbleStorage);
        }
    }

    public void m_1948259(ChunkPos chunkPos, boolean bl) {
        if (this.f_4723522 != null) {
            this.f_4723522.m_1726608(chunkPos, bl);
        }

        if (this.f_0282087 != null) {
            this.f_0282087.m_1726608(chunkPos, bl);
        }
    }
}

