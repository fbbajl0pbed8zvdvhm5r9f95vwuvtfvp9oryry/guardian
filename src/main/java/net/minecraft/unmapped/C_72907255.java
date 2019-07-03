package net.minecraft.unmapped;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.RealmListEntry;
import net.minecraft.realms.Realms;
import net.minecraft.realms.RealmsAnvilLevelStorageSource;
import net.minecraft.realms.RealmsButton;
import net.minecraft.realms.RealmsLabel;
import net.minecraft.realms.RealmsLevelSummary;
import net.minecraft.realms.RealmsObjectSelectionList;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.realms.Tezzelator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class C_72907255 extends RealmsScreen {
    private static final Logger f_78921871 = LogManager.getLogger();
    private final C_68188649 f_85357290;
    private final long f_59115506;
    private final int f_52142928;
    private RealmsButton f_33006972;
    private final DateFormat f_74663815 = new SimpleDateFormat();
    private List<RealmsLevelSummary> f_69587607 = new ArrayList<>();
    private int f_04443003 = -1;
    private C_72907255.C_92192143 f_11196299;
    private String f_94618431;
    private String f_92759138;
    private final String[] f_99639608 = new String[4];
    private RealmsLabel f_00316492;
    private RealmsLabel f_55911833;
    private RealmsLabel f_17700278;

    public C_72907255(long l, int i, C_68188649 c_68188649) {
        this.f_85357290 = c_68188649;
        this.f_59115506 = l;
        this.f_52142928 = i;
    }

    private void m_61531951() throws Exception {
        RealmsAnvilLevelStorageSource realmsAnvilLevelStorageSource = this.m_26277836();
        this.f_69587607 = realmsAnvilLevelStorageSource.m_27842058();
        Collections.sort(this.f_69587607);

        for (RealmsLevelSummary realmsLevelSummary : this.f_69587607) {
            this.f_11196299.m_73069453(realmsLevelSummary);
        }
    }

    @Override
    public void init() {
        this.m_32307124(true);
        this.f_11196299 = new C_72907255.C_92192143();

        try {
            this.m_61531951();
        } catch (Exception exception) {
            f_78921871.error("Couldn't load level list", exception);
            Realms.setScreen(new C_16896441("Unable to load worlds", exception.getMessage(), this.f_85357290));
            return;
        }

        this.f_94618431 = m_05352511("selectWorld.world");
        this.f_92759138 = m_05352511("selectWorld.conversion");
        this.f_99639608[Realms.m_24521274()] = m_05352511("gameMode.survival");
        this.f_99639608[Realms.m_91619450()] = m_05352511("gameMode.creative");
        this.f_99639608[Realms.m_02909182()] = m_05352511("gameMode.adventure");
        this.f_99639608[Realms.m_31028087()] = m_05352511("gameMode.spectator");
        this.m_74837724(this.f_11196299);
        this.addButton(new RealmsButton(1, this.getWidth() / 2 + 6, this.getHeight() - 32, 153, 20, m_05352511("gui.back")) {
            @Override
            public void mouseClicked() {
                Realms.setScreen(C_72907255.this.f_85357290);
            }
        });
        this.addButton(this.f_33006972 = new RealmsButton(2, this.getWidth() / 2 - 154, this.getHeight() - 32, 153, 20, m_05352511("mco.upload.button.name")) {
            @Override
            public void mouseClicked() {
                C_72907255.this.m_19414670();
            }
        });
        this.f_33006972.m_77707615(this.f_04443003 >= 0 && this.f_04443003 < this.f_69587607.size());
        this.m_74837724(this.f_00316492 = new RealmsLabel(m_05352511("mco.upload.select.world.title"), this.getWidth() / 2, 13, 16777215));
        this.m_74837724(
            this.f_55911833 = new RealmsLabel(m_05352511("mco.upload.select.world.subtitle"), this.getWidth() / 2, C_98027579.m_11231687(-1), 10526880)
        );
        if (this.f_69587607.isEmpty()) {
            this.m_74837724(
                this.f_17700278 = new RealmsLabel(m_05352511("mco.upload.select.world.none"), this.getWidth() / 2, this.getHeight() / 2 - 20, 16777215)
            );
        } else {
            this.f_17700278 = null;
        }

        this.m_45729157();
    }

    @Override
    public void removed() {
        this.m_32307124(false);
    }

    private void m_19414670() {
        if (this.f_04443003 != -1 && !this.f_69587607.get(this.f_04443003).m_02107907()) {
            RealmsLevelSummary realmsLevelSummary = this.f_69587607.get(this.f_04443003);
            Realms.setScreen(new C_18892947(this.f_59115506, this.f_52142928, this.f_85357290, realmsLevelSummary));
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.f_11196299.m_16436240(i, j, f);
        this.f_00316492.m_75175693(this);
        this.f_55911833.m_75175693(this);
        if (this.f_17700278 != null) {
            this.f_17700278.m_75175693(this);
        }

        super.render(i, j, f);
    }

    @Override
    public boolean m_56852870(int i, int j, int k) {
        if (i == 256) {
            Realms.setScreen(this.f_85357290);
            return true;
        } else {
            return super.m_56852870(i, j, k);
        }
    }

    @Override
    public void m_39245299() {
        super.m_39245299();
    }

    private String m_51666270(RealmsLevelSummary realmsLevelSummary) {
        return this.f_99639608[realmsLevelSummary.m_57190648()];
    }

    private String m_14153710(RealmsLevelSummary realmsLevelSummary) {
        return this.f_74663815.format(new Date(realmsLevelSummary.getLastPlayed()));
    }

    @Environment(EnvType.CLIENT)
    class C_58912381 extends RealmListEntry {
        final RealmsLevelSummary f_02450272;

        public C_58912381(RealmsLevelSummary realmsLevelSummary) {
            this.f_02450272 = realmsLevelSummary;
        }

        @Override
        public void m_79286027(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            this.m_41941651(this.f_02450272, i, k, j, m, Tezzelator.INSTANCE, n, o);
        }

        @Override
        public boolean mouseClicked(double d, double e, int i) {
            C_72907255.this.f_11196299.m_14799550(C_72907255.this.f_69587607.indexOf(this.f_02450272));
            return true;
        }

        protected void m_41941651(RealmsLevelSummary realmsLevelSummary, int i, int j, int k, int l, Tezzelator tezzelator, int m, int n) {
            String string = realmsLevelSummary.m_01641058();
            if (string == null || string.isEmpty()) {
                string = C_72907255.this.f_94618431 + " " + (i + 1);
            }

            String string2 = realmsLevelSummary.getSaveName();
            string2 = string2 + " (" + C_72907255.this.m_14153710(realmsLevelSummary);
            string2 = string2 + ")";
            String string3 = "";
            if (realmsLevelSummary.m_25573813()) {
                string3 = C_72907255.this.f_92759138 + " " + string3;
            } else {
                string3 = C_72907255.this.m_51666270(realmsLevelSummary);
                if (realmsLevelSummary.m_02107907()) {
                    string3 = C_54834762.DARK_RED + RealmsScreen.m_05352511("mco.upload.hardcore") + C_54834762.RESET;
                }

                if (realmsLevelSummary.m_80018420()) {
                    string3 = string3 + ", " + RealmsScreen.m_05352511("selectWorld.cheats");
                }
            }

            C_72907255.this.m_77885516(string, j + 2, k + 1, 16777215);
            C_72907255.this.m_77885516(string2, j + 2, k + 12, 8421504);
            C_72907255.this.m_77885516(string3, j + 2, k + 12 + 10, 8421504);
        }
    }

    @Environment(EnvType.CLIENT)
    class C_92192143 extends RealmsObjectSelectionList {
        public C_92192143() {
            super(C_72907255.this.getWidth(), C_72907255.this.getHeight(), C_98027579.m_11231687(0), C_72907255.this.getHeight() - 40, 36);
        }

        public void m_73069453(RealmsLevelSummary realmsLevelSummary) {
            this.m_33958347(C_72907255.this.new C_58912381(realmsLevelSummary));
        }

        @Override
        public int m_94345432() {
            return C_72907255.this.f_69587607.size();
        }

        @Override
        public int m_73253971() {
            return C_72907255.this.f_69587607.size() * 36;
        }

        @Override
        public boolean m_41267172() {
            return C_72907255.this.m_03346955(this);
        }

        @Override
        public void m_82604020() {
            C_72907255.this.renderBackground();
        }

        @Override
        public void m_14799550(int i) {
            this.m_39866239(i);
            if (i != -1) {
                RealmsLevelSummary realmsLevelSummary = C_72907255.this.f_69587607.get(i);
                String string = RealmsScreen.m_87326710("narrator.select.list.position", i + 1, C_72907255.this.f_69587607.size());
                String string2 = Realms.m_40604236(
                    Arrays.asList(
                        realmsLevelSummary.m_01641058(), C_72907255.this.m_14153710(realmsLevelSummary), C_72907255.this.m_51666270(realmsLevelSummary), string
                    )
                );
                Realms.m_58352341(RealmsScreen.m_87326710("narrator.select", string2));
            }

            C_72907255.this.f_04443003 = i;
            C_72907255.this.f_33006972
                .m_77707615(
                    C_72907255.this.f_04443003 >= 0
                        && C_72907255.this.f_04443003 < this.m_94345432()
                        && !C_72907255.this.f_69587607.get(C_72907255.this.f_04443003).m_02107907()
                );
        }
    }
}

