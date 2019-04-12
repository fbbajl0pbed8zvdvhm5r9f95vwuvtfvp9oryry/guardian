package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.blaze3d.platform.GlStateManager;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.debug.DebugRenderer;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.IPosition;
import net.minecraft.util.math.SectionPos;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class C_4764327 implements DebugRenderer.SimpleDebugRenderer {
    private static final Logger f_1385256 = LogManager.getLogger();
    private final Minecraft f_7804435;
    private final Map<BlockPos, C_4764327.C_9189886> f_8792756 = Maps.newHashMap();
    private final Set<SectionPos> f_8232759 = Sets.newHashSet();
    private final Map<UUID, C_4764327.C_0764660> f_3393210 = Maps.newHashMap();
    private UUID f_2066395;

    public C_4764327(Minecraft minecraft) {
        this.f_7804435 = minecraft;
    }

    @Override
    public void m_9673565() {
        this.f_8792756.clear();
        this.f_8232759.clear();
        this.f_3393210.clear();
        this.f_2066395 = null;
    }

    public void m_4430042(C_4764327.C_9189886 c_9189886) {
        this.f_8792756.put(c_9189886.f_7964234, c_9189886);
    }

    public void m_8851662(BlockPos blockPos) {
        this.f_8792756.remove(blockPos);
    }

    public void m_6034755(BlockPos blockPos, int i) {
        C_4764327.C_9189886 c_9189886 = this.f_8792756.get(blockPos);
        if (c_9189886 == null) {
            f_1385256.warn("Strange, setFreeTicketCount was called for an unknown POI: " + blockPos);
        } else {
            c_9189886.f_8438090 = i;
        }
    }

    public void m_2443010(SectionPos sectionPos) {
        this.f_8232759.add(sectionPos);
    }

    public void m_3549353(SectionPos sectionPos) {
        this.f_8232759.remove(sectionPos);
    }

    public void m_1900962(C_4764327.C_0764660 c_0764660) {
        this.f_3393210.put(c_0764660.f_3472449, c_0764660);
    }

    @Override
    public void render(long l) {
        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.disableTexture();
        this.m_6247985();
        GlStateManager.enableTexture();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
        this.m_9443836();
    }

    private void m_6247985() {
        BlockPos blockPos = this.m_1310225().m_8495147();

        for (BlockPos blockPos2 : this.f_8792756.keySet()) {
            if (blockPos.m_1062224(blockPos2, 160.0)) {
                m_1661057(blockPos2);
            }
        }

        for (SectionPos sectionPos : this.f_8232759) {
            if (blockPos.m_1062224(sectionPos.center(), 160.0)) {
                m_3248648(sectionPos);
            }
        }

        for (C_4764327.C_0764660 c_0764660 : this.f_3393210.values()) {
            if (this.m_3200459(c_0764660)) {
                this.m_4530276(c_0764660);
            }
        }

        for (C_4764327.C_9189886 c_9189886 : this.f_8792756.values()) {
            if (blockPos.m_1062224(c_9189886.f_7964234, 160.0)) {
                this.m_6735877(c_9189886);
            }
        }
    }

    private static void m_3248648(SectionPos sectionPos) {
        float f = 1.0F;
        BlockPos blockPos = sectionPos.center();
        BlockPos blockPos2 = blockPos.add(-1.0, -1.0, -1.0);
        BlockPos blockPos3 = blockPos.add(1.0, 1.0, 1.0);
        DebugRenderer.m_5181403(blockPos2, blockPos3, 0.2F, 1.0F, 0.2F, 0.15F);
    }

    private static void m_1661057(BlockPos blockPos) {
        float f = 0.05F;
        DebugRenderer.m_7366644(blockPos, 0.05F, 0.2F, 0.2F, 1.0F, 0.3F);
    }

    private void m_6735877(C_4764327.C_9189886 c_9189886) {
        int i = 0;
        m_1711264("Ticket holders: " + this.m_0117923(c_9189886), c_9189886, i, -256);
        m_1711264("Free tickets: " + c_9189886.f_8438090, c_9189886, ++i, -256);
        m_1711264(c_9189886.f_0929344, c_9189886, ++i, -1);
    }

    private void m_4530276(C_4764327.C_0764660 c_0764660) {
        int i = 0;
        m_8200314(c_0764660.f_2616758, i, c_0764660.f_7123818, -1, 0.03F);
        i++;

        for (String string : c_0764660.f_9398794) {
            m_8200314(c_0764660.f_2616758, i, string, -16711681, 0.02F);
            i++;
        }

        for (String string2 : c_0764660.f_8103466) {
            m_8200314(c_0764660.f_2616758, i, string2, -16711936, 0.02F);
            i++;
        }

        if (this.m_4542580(c_0764660)) {
            for (String string3 : Lists.reverse(c_0764660.f_8804460)) {
                m_8200314(c_0764660.f_2616758, i, string3, -3355444, 0.02F);
                i++;
            }
        }
    }

    private static void m_1711264(String string, C_4764327.C_9189886 c_9189886, int i, int j) {
        double d = 1.3;
        double e = 0.2;
        double f = c_9189886.f_7964234.getX() + 0.5;
        double g = c_9189886.f_7964234.getY() + 1.3 + i * 0.2;
        double h = c_9189886.f_7964234.getZ() + 0.5;
        DebugRenderer.renderText(string, f, g, h, j, 0.02F, true, 0.0F, true);
    }

    private static void m_8200314(IPosition iPosition, int i, String string, int j, float f) {
        double d = 2.4;
        double e = 0.25;
        BlockPos blockPos = new BlockPos(iPosition);
        double g = blockPos.getX() + 0.5;
        double h = iPosition.getY() + 2.4 + i * 0.25;
        double k = blockPos.getZ() + 0.5;
        float l = 0.5F;
        DebugRenderer.renderText(string, g, h, k, j, f, false, 0.5F, true);
    }

    private Camera m_1310225() {
        return this.f_7804435.gameRenderer.m_8594964();
    }

    private Set<String> m_0117923(C_4764327.C_9189886 c_9189886) {
        return this.m_2769440(c_9189886.f_7964234).stream().map(C_9540872::m_8085108).collect(Collectors.toSet());
    }

    private boolean m_4542580(C_4764327.C_0764660 c_0764660) {
        return Objects.equals(this.f_2066395, c_0764660.f_3472449);
    }

    private boolean m_3200459(C_4764327.C_0764660 c_0764660) {
        PlayerEntity playerEntity = this.f_7804435.player;
        BlockPos blockPos = new BlockPos(playerEntity.x, 0.0, playerEntity.z);
        BlockPos blockPos2 = new BlockPos(c_0764660.f_2616758);
        return blockPos.m_1062224(blockPos2, 160.0);
    }

    private Collection<UUID> m_2769440(BlockPos blockPos) {
        return this.f_3393210
            .values()
            .stream()
            .filter(c_0764660 -> c_0764660.m_8706180(blockPos))
            .map(C_4764327.C_0764660::m_6891436)
            .collect(Collectors.toSet());
    }

    private void m_9443836() {
        DebugRenderer.m_6262243(this.f_7804435.getCamera(), 16).ifPresent(entity -> this.f_2066395 = entity.getUuid());
    }

    @Environment(EnvType.CLIENT)
    public static class C_0764660 {
        public final UUID f_3472449;
        public final int f_0313909;
        public final String f_7123818;
        public final IPosition f_2616758;
        public final List<String> f_8103466 = Lists.newArrayList();
        public final List<String> f_9398794 = Lists.newArrayList();
        public final List<String> f_8804460 = Lists.newArrayList();
        public final Set<BlockPos> f_0081682 = Sets.newHashSet();

        public C_0764660(UUID uUID, int i, String string, IPosition iPosition) {
            this.f_3472449 = uUID;
            this.f_0313909 = i;
            this.f_7123818 = string;
            this.f_2616758 = iPosition;
        }

        private boolean m_8706180(BlockPos blockPos) {
            return this.f_0081682.stream().anyMatch(blockPos::equals);
        }

        public UUID m_6891436() {
            return this.f_3472449;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_9189886 {
        public final BlockPos f_7964234;
        public String f_0929344;
        public int f_8438090;

        public C_9189886(BlockPos blockPos, String string, int i) {
            this.f_7964234 = blockPos;
            this.f_0929344 = string;
            this.f_8438090 = i;
        }
    }
}

