package net.minecraft.unmapped;

import com.mojang.realmsclient.dto.Backup;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.Realms;
import net.minecraft.realms.RealmsButton;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.realms.RealmsSimpleScrolledSelectionList;
import net.minecraft.realms.Tezzelator;

@Environment(EnvType.CLIENT)
public class C_4908527 extends RealmsScreen {
    private final RealmsScreen f_1458059;
    private final int f_6899897 = 0;
    private final Backup f_4994755;
    private final List<String> f_1304104 = new ArrayList<>();
    private C_4908527.C_4772384 f_8368829;
    String[] f_3971369 = new String[]{
        getLocalizedString("options.difficulty.peaceful"),
        getLocalizedString("options.difficulty.easy"),
        getLocalizedString("options.difficulty.normal"),
        getLocalizedString("options.difficulty.hard")
    };
    String[] f_7447764 = new String[]{
        getLocalizedString("selectWorld.gameMode.survival"),
        getLocalizedString("selectWorld.gameMode.creative"),
        getLocalizedString("selectWorld.gameMode.adventure")
    };

    public C_4908527(RealmsScreen realmsScreen, Backup backup) {
        this.f_1458059 = realmsScreen;
        this.f_4994755 = backup;
        if (backup.changeList != null) {
            for (Entry<String, String> entry : backup.changeList.entrySet()) {
                this.f_1304104.add(entry.getKey());
            }
        }
    }

    @Override
    public void tick() {
    }

    @Override
    public void init() {
        this.setKeyboardHandlerSendRepeatsToGui(true);
        this.buttonsAdd(new RealmsButton(0, this.width() / 2 - 100, this.height() / 4 + 120 + 24, getLocalizedString("gui.back")) {
            @Override
            public void onPress() {
                Realms.setScreen(C_4908527.this.f_1458059);
            }
        });
        this.f_8368829 = new C_4908527.C_4772384();
        this.addWidget(this.f_8368829);
        this.focusOn(this.f_8368829);
    }

    @Override
    public void removed() {
        this.setKeyboardHandlerSendRepeatsToGui(false);
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (i == 256) {
            Realms.setScreen(this.f_1458059);
            return true;
        } else {
            return super.keyPressed(i, j, k);
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString("Changes from last backup", this.width() / 2, 10, 16777215);
        this.f_8368829.render(i, j, f);
        super.render(i, j, f);
    }

    private String m_2128278(String string, String string2) {
        String string3 = string.toLowerCase(Locale.ROOT);
        if (string3.contains("game") && string3.contains("mode")) {
            return this.m_3772604(string2);
        } else {
            return string3.contains("game") && string3.contains("difficulty") ? this.m_3127853(string2) : string2;
        }
    }

    private String m_3127853(String string) {
        try {
            return this.f_3971369[Integer.parseInt(string)];
        } catch (Exception exception) {
            return "UNKNOWN";
        }
    }

    private String m_3772604(String string) {
        try {
            return this.f_7447764[Integer.parseInt(string)];
        } catch (Exception exception) {
            return "UNKNOWN";
        }
    }

    @Environment(EnvType.CLIENT)
    class C_4772384 extends RealmsSimpleScrolledSelectionList {
        public C_4772384() {
            super(C_4908527.this.width(), C_4908527.this.height(), 32, C_4908527.this.height() - 64, 36);
        }

        @Override
        public int getItemCount() {
            return C_4908527.this.f_4994755.changeList.size();
        }

        @Override
        public boolean isSelectedItem(int i) {
            return false;
        }

        @Override
        public int getMaxPosition() {
            return this.getItemCount() * 36;
        }

        @Override
        public void renderBackground() {
        }

        @Override
        public void renderItem(int i, int j, int k, int l, Tezzelator tezzelator, int m, int n) {
            String string = C_4908527.this.f_1304104.get(i);
            C_4908527.this.drawString(string, this.width() / 2 - 40, k, 10526880);
            String string2 = C_4908527.this.f_4994755.changeList.get(string);
            C_4908527.this.drawString(C_4908527.this.m_2128278(string, string2), this.width() / 2 - 40, k + 12, 16777215);
        }
    }
}

