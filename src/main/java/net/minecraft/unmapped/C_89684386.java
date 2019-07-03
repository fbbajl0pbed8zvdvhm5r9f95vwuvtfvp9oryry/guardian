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
public class C_89684386 extends RealmsScreen {
    private final RealmsScreen f_23292382;
    private final int f_05861451 = 0;
    private final Backup f_16770999;
    private final List<String> f_71929387 = new ArrayList<>();
    private C_89684386.C_31105161 f_79102171;
    String[] f_07817775 = new String[]{
        m_05352511("options.difficulty.peaceful"),
        m_05352511("options.difficulty.easy"),
        m_05352511("options.difficulty.normal"),
        m_05352511("options.difficulty.hard")
    };
    String[] f_27971664 = new String[]{
        m_05352511("selectWorld.gameMode.survival"), m_05352511("selectWorld.gameMode.creative"), m_05352511("selectWorld.gameMode.adventure")
    };

    public C_89684386(RealmsScreen realmsScreen, Backup backup) {
        this.f_23292382 = realmsScreen;
        this.f_16770999 = backup;
        if (backup.f_33278566 != null) {
            for (Entry<String, String> entry : backup.f_33278566.entrySet()) {
                this.f_71929387.add(entry.getKey());
            }
        }
    }

    @Override
    public void m_39245299() {
    }

    @Override
    public void init() {
        this.m_32307124(true);
        this.addButton(new RealmsButton(0, this.getWidth() / 2 - 100, this.getHeight() / 4 + 120 + 24, m_05352511("gui.back")) {
            @Override
            public void mouseClicked() {
                Realms.setScreen(C_89684386.this.f_23292382);
            }
        });
        this.f_79102171 = new C_89684386.C_31105161();
        this.m_74837724(this.f_79102171);
        this.m_00099044(this.f_79102171);
    }

    @Override
    public void removed() {
        this.m_32307124(false);
    }

    @Override
    public boolean m_56852870(int i, int j, int k) {
        if (i == 256) {
            Realms.setScreen(this.f_23292382);
            return true;
        } else {
            return super.m_56852870(i, j, k);
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString("Changes from last backup", this.getWidth() / 2, 10, 16777215);
        this.f_79102171.m_21079432(i, j, f);
        super.render(i, j, f);
    }

    private String m_75475152(String string, String string2) {
        String string3 = string.toLowerCase(Locale.ROOT);
        if (string3.contains("game") && string3.contains("mode")) {
            return this.m_53194982(string2);
        } else {
            return string3.contains("game") && string3.contains("difficulty") ? this.m_31544647(string2) : string2;
        }
    }

    private String m_31544647(String string) {
        try {
            return this.f_07817775[Integer.parseInt(string)];
        } catch (Exception exception) {
            return "UNKNOWN";
        }
    }

    private String m_53194982(String string) {
        try {
            return this.f_27971664[Integer.parseInt(string)];
        } catch (Exception exception) {
            return "UNKNOWN";
        }
    }

    @Environment(EnvType.CLIENT)
    class C_31105161 extends RealmsSimpleScrolledSelectionList {
        public C_31105161() {
            super(C_89684386.this.getWidth(), C_89684386.this.getHeight(), 32, C_89684386.this.getHeight() - 64, 36);
        }

        @Override
        public int m_39761354() {
            return C_89684386.this.f_16770999.f_33278566.size();
        }

        @Override
        public boolean m_13145658(int i) {
            return false;
        }

        @Override
        public int m_02516299() {
            return this.m_39761354() * 36;
        }

        @Override
        public void m_20060187() {
        }

        @Override
        public void m_34583387(int i, int j, int k, int l, Tezzelator tezzelator, int m, int n) {
            String string = C_89684386.this.f_71929387.get(i);
            C_89684386.this.m_77885516(string, this.m_39205332() / 2 - 40, k, 10526880);
            String string2 = C_89684386.this.f_16770999.f_33278566.get(string);
            C_89684386.this.m_77885516(C_89684386.this.m_75475152(string, string2), this.m_39205332() / 2 - 40, k + 12, 16777215);
        }
    }
}

