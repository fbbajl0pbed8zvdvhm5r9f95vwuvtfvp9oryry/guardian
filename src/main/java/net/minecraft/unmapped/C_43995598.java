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
public class C_43995598 implements DebugRenderer.SimpleDebugRenderer {
    private static final Logger f_75695204 = LogManager.getLogger();
    private final Minecraft f_23036658;
    private final Map<BlockPos, C_43995598.C_49282059> f_90893371 = Maps.newHashMap();
    private final Set<SectionPos> f_65039017 = Sets.newHashSet();
    private final Map<UUID, C_43995598.C_57732524> f_93707926 = Maps.newHashMap();
    private UUID f_54173634;

    public C_43995598(Minecraft minecraft) {
        this.f_23036658 = minecraft;
    }

    @Override
    public void m_04721891() {
        this.f_90893371.clear();
        this.f_65039017.clear();
        this.f_93707926.clear();
        this.f_54173634 = null;
    }

    public void m_41964044(C_43995598.C_49282059 c_49282059) {
        this.f_90893371.put(c_49282059.f_45801962, c_49282059);
    }

    public void m_34795915(BlockPos blockPos) {
        this.f_90893371.remove(blockPos);
    }

    public void m_98944603(BlockPos blockPos, int i) {
        C_43995598.C_49282059 c_49282059 = this.f_90893371.get(blockPos);
        if (c_49282059 == null) {
            f_75695204.warn("Strange, setFreeTicketCount was called for an unknown POI: " + blockPos);
        } else {
            c_49282059.f_59105090 = i;
        }
    }

    public void m_77134721(SectionPos sectionPos) {
        this.f_65039017.add(sectionPos);
    }

    public void m_64885292(SectionPos sectionPos) {
        this.f_65039017.remove(sectionPos);
    }

    public void m_16750555(C_43995598.C_57732524 c_57732524) {
        this.f_93707926.put(c_57732524.f_22659960, c_57732524);
    }

    @Override
    public void render(long l) {
        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.disableBoundTexture();
        this.m_37218581();
        GlStateManager.enableBoundTexture();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
        this.m_02869924();
    }

    private void m_37218581() {
        BlockPos blockPos = this.m_30392977().m_80425967();

        for (BlockPos blockPos2 : this.f_90893371.keySet()) {
            if (blockPos.m_53847091(blockPos2, 160.0)) {
                m_50976923(blockPos2);
            }
        }

        for (SectionPos sectionPos : this.f_65039017) {
            if (blockPos.m_53847091(sectionPos.center(), 160.0)) {
                m_98902167(sectionPos);
            }
        }

        for (C_43995598.C_57732524 c_57732524 : this.f_93707926.values()) {
            if (this.m_76166779(c_57732524)) {
                this.m_63012840(c_57732524);
            }
        }

        for (C_43995598.C_49282059 c_49282059 : this.f_90893371.values()) {
            if (blockPos.m_53847091(c_49282059.f_45801962, 160.0)) {
                this.m_35040715(c_49282059);
            }
        }
    }

    private static void m_98902167(SectionPos sectionPos) {
        float f = 1.0F;
        BlockPos blockPos = sectionPos.center();
        BlockPos blockPos2 = blockPos.add(-1.0, -1.0, -1.0);
        BlockPos blockPos3 = blockPos.add(1.0, 1.0, 1.0);
        DebugRenderer.m_88592620(blockPos2, blockPos3, 0.2F, 1.0F, 0.2F, 0.15F);
    }

    private static void m_50976923(BlockPos blockPos) {
        float f = 0.05F;
        DebugRenderer.m_66875512(blockPos, 0.05F, 0.2F, 0.2F, 1.0F, 0.3F);
    }

    private void m_35040715(C_43995598.C_49282059 c_49282059) {
        int i = 0;
        m_52398027("Ticket holders: " + this.m_74223836(c_49282059), c_49282059, i, -256);
        m_52398027("Free tickets: " + c_49282059.f_59105090, c_49282059, ++i, -256);
        m_52398027(c_49282059.f_85163587, c_49282059, ++i, -1);
    }

    private void m_63012840(C_43995598.C_57732524 c_57732524) {
        int i = 0;
        m_42995189(c_57732524.f_34269952, i, c_57732524.f_60272616, -1, 0.03F);
        i++;

        for (String string : c_57732524.f_54626335) {
            m_42995189(c_57732524.f_34269952, i, string, -16711681, 0.02F);
            i++;
        }

        for (String string2 : c_57732524.f_04368260) {
            m_42995189(c_57732524.f_34269952, i, string2, -16711936, 0.02F);
            i++;
        }

        if (this.m_10612030(c_57732524)) {
            for (String string3 : Lists.reverse(c_57732524.f_02033445)) {
                m_42995189(c_57732524.f_34269952, i, string3, -3355444, 0.02F);
                i++;
            }
        }
    }

    private static void m_52398027(String string, C_43995598.C_49282059 c_49282059, int i, int j) {
        double d = 1.3;
        double e = 0.2;
        double f = c_49282059.f_45801962.getX() + 0.5;
        double g = c_49282059.f_45801962.getY() + 1.3 + i * 0.2;
        double h = c_49282059.f_45801962.getZ() + 0.5;
        DebugRenderer.renderText(string, f, g, h, j, 0.02F, true, 0.0F, true);
    }

    private static void m_42995189(IPosition iPosition, int i, String string, int j, float f) {
        double d = 2.4;
        double e = 0.25;
        BlockPos blockPos = new BlockPos(iPosition);
        double g = blockPos.getX() + 0.5;
        double h = iPosition.getY() + 2.4 + i * 0.25;
        double k = blockPos.getZ() + 0.5;
        float l = 0.5F;
        DebugRenderer.renderText(string, g, h, k, j, f, false, 0.5F, true);
    }

    private Camera m_30392977() {
        return this.f_23036658.gameRenderer.m_96156592();
    }

    private Set<String> m_74223836(C_43995598.C_49282059 c_49282059) {
        return this.m_82819925(c_49282059.f_45801962).stream().map(C_48893394::m_22762457).collect(Collectors.toSet());
    }

    private boolean m_10612030(C_43995598.C_57732524 c_57732524) {
        return Objects.equals(this.f_54173634, c_57732524.f_22659960);
    }

    private boolean m_76166779(C_43995598.C_57732524 c_57732524) {
        PlayerEntity playerEntity = this.f_23036658.player;
        BlockPos blockPos = new BlockPos(playerEntity.x, 0.0, playerEntity.z);
        BlockPos blockPos2 = new BlockPos(c_57732524.f_34269952);
        return blockPos.m_53847091(blockPos2, 160.0);
    }

    private Collection<UUID> m_82819925(BlockPos blockPos) {
        return this.f_93707926
            .values()
            .stream()
            .filter(c_57732524 -> c_57732524.m_75825969(blockPos))
            .map(C_43995598.C_57732524::m_67226197)
            .collect(Collectors.toSet());
    }

    private void m_02869924() {
        DebugRenderer.m_19498670(this.f_23036658.getCamera(), 16).ifPresent(entity -> this.f_54173634 = entity.getUuid());
    }

    @Environment(EnvType.CLIENT)
    public static class C_49282059 {
        public final BlockPos f_45801962;
        public String f_85163587;
        public int f_59105090;

        public C_49282059(BlockPos blockPos, String string, int i) {
            this.f_45801962 = blockPos;
            this.f_85163587 = string;
            this.f_59105090 = i;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_57732524 {
        public final UUID f_22659960;
        public final int f_74131351;
        public final String f_60272616;
        public final IPosition f_34269952;
        public final List<String> f_04368260 = Lists.newArrayList();
        public final List<String> f_54626335 = Lists.newArrayList();
        public final List<String> f_02033445 = Lists.newArrayList();
        public final Set<BlockPos> f_99910678 = Sets.newHashSet();

        public C_57732524(UUID uUID, int i, String string, IPosition iPosition) {
            this.f_22659960 = uUID;
            this.f_74131351 = i;
            this.f_60272616 = string;
            this.f_34269952 = iPosition;
        }

        private boolean m_75825969(BlockPos blockPos) {
            return this.f_99910678.stream().anyMatch(blockPos::equals);
        }

        public UUID m_67226197() {
            return this.f_22659960;
        }
    }
}

