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
public class C_3860552 extends RealmsScreen {
    private static final Logger f_4970141 = LogManager.getLogger();
    private final C_8069826 f_5254632;
    private final long f_7623464;
    private final int f_3242250;
    private RealmsButton f_7279959;
    private final DateFormat f_4605754 = new SimpleDateFormat();
    private List<RealmsLevelSummary> f_4454731 = new ArrayList<>();
    private int f_8181286 = -1;
    private C_3860552.C_6089928 f_2518175;
    private String f_2121432;
    private String f_5160624;
    private final String[] f_9463920 = new String[4];
    private RealmsLabel f_5670545;
    private RealmsLabel f_1236870;
    private RealmsLabel f_5147975;

    public C_3860552(long l, int i, C_8069826 c_8069826) {
        this.f_5254632 = c_8069826;
        this.f_7623464 = l;
        this.f_3242250 = i;
    }

    private void m_9504039() throws Exception {
        RealmsAnvilLevelStorageSource realmsAnvilLevelStorageSource = this.getLevelStorageSource();
        this.f_4454731 = realmsAnvilLevelStorageSource.getLevelList();
        Collections.sort(this.f_4454731);

        for (RealmsLevelSummary realmsLevelSummary : this.f_4454731) {
            this.f_2518175.m_7780203(realmsLevelSummary);
        }
    }

    @Override
    public void init() {
        this.setKeyboardHandlerSendRepeatsToGui(true);
        this.f_2518175 = new C_3860552.C_6089928();

        try {
            this.m_9504039();
        } catch (Exception exception) {
            f_4970141.error("Couldn't load level list", exception);
            Realms.setScreen(new C_2567058("Unable to load worlds", exception.getMessage(), this.f_5254632));
            return;
        }

        this.f_2121432 = getLocalizedString("selectWorld.world");
        this.f_5160624 = getLocalizedString("selectWorld.conversion");
        this.f_9463920[Realms.survivalId()] = getLocalizedString("gameMode.survival");
        this.f_9463920[Realms.creativeId()] = getLocalizedString("gameMode.creative");
        this.f_9463920[Realms.adventureId()] = getLocalizedString("gameMode.adventure");
        this.f_9463920[Realms.spectatorId()] = getLocalizedString("gameMode.spectator");
        this.addWidget(this.f_2518175);
        this.buttonsAdd(new RealmsButton(1, this.width() / 2 + 6, this.height() - 32, 153, 20, getLocalizedString("gui.back")) {
            @Override
            public void onPress() {
                Realms.setScreen(C_3860552.this.f_5254632);
            }
        });
        this.buttonsAdd(
            this.f_7279959 = new RealmsButton(2, this.width() / 2 - 154, this.height() - 32, 153, 20, getLocalizedString("mco.upload.button.name")) {
                @Override
                public void onPress() {
                    C_3860552.this.m_9043899();
                }
            }
        );
        this.f_7279959.active(this.f_8181286 >= 0 && this.f_8181286 < this.f_4454731.size());
        this.addWidget(this.f_5670545 = new RealmsLabel(getLocalizedString("mco.upload.select.world.title"), this.width() / 2, 13, 16777215));
        this.addWidget(
            this.f_1236870 = new RealmsLabel(getLocalizedString("mco.upload.select.world.subtitle"), this.width() / 2, C_5477698.m_8811248(-1), 10526880)
        );
        if (this.f_4454731.isEmpty()) {
            this.addWidget(
                this.f_5147975 = new RealmsLabel(getLocalizedString("mco.upload.select.world.none"), this.width() / 2, this.height() / 2 - 20, 16777215)
            );
        } else {
            this.f_5147975 = null;
        }

        this.narrateLabels();
    }

    @Override
    public void removed() {
        this.setKeyboardHandlerSendRepeatsToGui(false);
    }

    private void m_9043899() {
        if (this.f_8181286 != -1 && !this.f_4454731.get(this.f_8181286).isHardcore()) {
            RealmsLevelSummary realmsLevelSummary = this.f_4454731.get(this.f_8181286);
            Realms.setScreen(new C_0915824(this.f_7623464, this.f_3242250, this.f_5254632, realmsLevelSummary));
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.f_2518175.render(i, j, f);
        this.f_5670545.render(this);
        this.f_1236870.render(this);
        if (this.f_5147975 != null) {
            this.f_5147975.render(this);
        }

        super.render(i, j, f);
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (i == 256) {
            Realms.setScreen(this.f_5254632);
            return true;
        } else {
            return super.keyPressed(i, j, k);
        }
    }

    @Override
    public void tick() {
        super.tick();
    }

    private String m_7510706(RealmsLevelSummary realmsLevelSummary) {
        return this.f_9463920[realmsLevelSummary.getGameMode()];
    }

    private String m_0622276(RealmsLevelSummary realmsLevelSummary) {
        return this.f_4605754.format(new Date(realmsLevelSummary.getLastPlayed()));
    }

    @Environment(EnvType.CLIENT)
    class C_6089928 extends RealmsObjectSelectionList {
        public C_6089928() {
            super(C_3860552.this.width(), C_3860552.this.height(), C_5477698.m_8811248(0), C_3860552.this.height() - 40, 36);
        }

        public void m_7780203(RealmsLevelSummary realmsLevelSummary) {
            this.addEntry(C_3860552.this.new C_6225403(realmsLevelSummary));
        }

        @Override
        public int getItemCount() {
            return C_3860552.this.f_4454731.size();
        }

        @Override
        public int getMaxPosition() {
            return C_3860552.this.f_4454731.size() * 36;
        }

        @Override
        public boolean isFocused() {
            return C_3860552.this.isFocused(this);
        }

        @Override
        public void renderBackground() {
            C_3860552.this.renderBackground();
        }

        @Override
        public void selectItem(int i) {
            this.setSelected(i);
            if (i != -1) {
                RealmsLevelSummary realmsLevelSummary = C_3860552.this.f_4454731.get(i);
                String string = RealmsScreen.getLocalizedString("narrator.select.list.position", i + 1, C_3860552.this.f_4454731.size());
                String string2 = Realms.joinNarrations(
                    Arrays.asList(
                        realmsLevelSummary.getLevelName(), C_3860552.this.m_0622276(realmsLevelSummary), C_3860552.this.m_7510706(realmsLevelSummary), string
                    )
                );
                Realms.narrateNow(RealmsScreen.getLocalizedString("narrator.select", string2));
            }

            C_3860552.this.f_8181286 = i;
            C_3860552.this.f_7279959
                .active(
                    C_3860552.this.f_8181286 >= 0
                        && C_3860552.this.f_8181286 < this.getItemCount()
                        && !C_3860552.this.f_4454731.get(C_3860552.this.f_8181286).isHardcore()
                );
        }
    }

    @Environment(EnvType.CLIENT)
    class C_6225403 extends RealmListEntry {
        final RealmsLevelSummary f_2273955;

        public C_6225403(RealmsLevelSummary realmsLevelSummary) {
            this.f_2273955 = realmsLevelSummary;
        }

        @Override
        public void render(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            this.m_1609997(this.f_2273955, i, k, j, m, Tezzelator.instance, n, o);
        }

        @Override
        public boolean mouseClicked(double d, double e, int i) {
            C_3860552.this.f_2518175.selectItem(C_3860552.this.f_4454731.indexOf(this.f_2273955));
            return true;
        }

        protected void m_1609997(RealmsLevelSummary realmsLevelSummary, int i, int j, int k, int l, Tezzelator tezzelator, int m, int n) {
            String string = realmsLevelSummary.getLevelName();
            if (string == null || string.isEmpty()) {
                string = C_3860552.this.f_2121432 + " " + (i + 1);
            }

            String string2 = realmsLevelSummary.getLevelId();
            string2 = string2 + " (" + C_3860552.this.m_0622276(realmsLevelSummary);
            string2 = string2 + ")";
            String string3 = "";
            if (realmsLevelSummary.isRequiresConversion()) {
                string3 = C_3860552.this.f_5160624 + " " + string3;
            } else {
                string3 = C_3860552.this.m_7510706(realmsLevelSummary);
                if (realmsLevelSummary.isHardcore()) {
                    string3 = C_1745689.f_3718945 + RealmsScreen.getLocalizedString("mco.upload.hardcore") + C_1745689.f_8436044;
                }

                if (realmsLevelSummary.hasCheats()) {
                    string3 = string3 + ", " + RealmsScreen.getLocalizedString("selectWorld.cheats");
                }
            }

            C_3860552.this.drawString(string, j + 2, k + 1, 16777215);
            C_3860552.this.drawString(string2, j + 2, k + 12, 8421504);
            C_3860552.this.drawString(string3, j + 2, k + 12 + 10, 8421504);
        }
    }
}

