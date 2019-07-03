package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.Realms;
import net.minecraft.realms.RealmsButton;
import net.minecraft.realms.RealmsScreen;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class C_27571446 extends RealmsScreen {
    private static final Logger f_63552118 = LogManager.getLogger();
    private final int f_09385270 = 666;
    private final int f_52107047 = 667;
    private final RealmsScreen f_42339822;
    private final C_41374165 f_54269185;
    private volatile String f_33679598 = "";
    private volatile boolean f_22667452;
    private volatile String f_72267899;
    private volatile boolean f_65794767;
    private int f_91056645;
    private final C_41374165 f_89253658;
    private final int f_25290570 = 212;
    public static final String[] f_85121621 = new String[]{
        "▃ ▄ ▅ ▆ ▇ █ ▇ ▆ ▅ ▄ ▃",
        "_ ▃ ▄ ▅ ▆ ▇ █ ▇ ▆ ▅ ▄",
        "_ _ ▃ ▄ ▅ ▆ ▇ █ ▇ ▆ ▅",
        "_ _ _ ▃ ▄ ▅ ▆ ▇ █ ▇ ▆",
        "_ _ _ _ ▃ ▄ ▅ ▆ ▇ █ ▇",
        "_ _ _ _ _ ▃ ▄ ▅ ▆ ▇ █",
        "_ _ _ _ ▃ ▄ ▅ ▆ ▇ █ ▇",
        "_ _ _ ▃ ▄ ▅ ▆ ▇ █ ▇ ▆",
        "_ _ ▃ ▄ ▅ ▆ ▇ █ ▇ ▆ ▅",
        "_ ▃ ▄ ▅ ▆ ▇ █ ▇ ▆ ▅ ▄",
        "▃ ▄ ▅ ▆ ▇ █ ▇ ▆ ▅ ▄ ▃",
        "▄ ▅ ▆ ▇ █ ▇ ▆ ▅ ▄ ▃ _",
        "▅ ▆ ▇ █ ▇ ▆ ▅ ▄ ▃ _ _",
        "▆ ▇ █ ▇ ▆ ▅ ▄ ▃ _ _ _",
        "▇ █ ▇ ▆ ▅ ▄ ▃ _ _ _ _",
        "█ ▇ ▆ ▅ ▄ ▃ _ _ _ _ _",
        "▇ █ ▇ ▆ ▅ ▄ ▃ _ _ _ _",
        "▆ ▇ █ ▇ ▆ ▅ ▄ ▃ _ _ _",
        "▅ ▆ ▇ █ ▇ ▆ ▅ ▄ ▃ _ _",
        "▄ ▅ ▆ ▇ █ ▇ ▆ ▅ ▄ ▃ _"
    };

    public C_27571446(RealmsScreen realmsScreen, C_41374165 c_41374165) {
        this.f_42339822 = realmsScreen;
        this.f_89253658 = c_41374165;
        c_41374165.m_91013629(this);
        this.f_54269185 = c_41374165;
    }

    public void m_62318470() {
        Thread thread = new Thread(this.f_54269185, "Realms-long-running-task");
        thread.setUncaughtExceptionHandler(new C_17835138(f_63552118));
        thread.start();
    }

    @Override
    public void m_39245299() {
        super.m_39245299();
        Realms.m_63669312(this.f_33679598);
        this.f_91056645++;
        this.f_89253658.m_29478033();
    }

    @Override
    public boolean m_56852870(int i, int j, int k) {
        if (i == 256) {
            this.m_77083852();
            return true;
        } else {
            return super.m_56852870(i, j, k);
        }
    }

    @Override
    public void init() {
        this.f_89253658.m_91766082();
        this.addButton(new RealmsButton(666, this.getWidth() / 2 - 106, C_98027579.m_11231687(12), 212, 20, m_05352511("gui.cancel")) {
            @Override
            public void mouseClicked() {
                C_27571446.this.m_77083852();
            }
        });
    }

    private void m_77083852() {
        this.f_65794767 = true;
        this.f_89253658.m_57646434();
        Realms.setScreen(this.f_42339822);
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.f_33679598, this.getWidth() / 2, C_98027579.m_11231687(3), 16777215);
        if (!this.f_22667452) {
            this.drawCenteredString(f_85121621[this.f_91056645 % f_85121621.length], this.getWidth() / 2, C_98027579.m_11231687(8), 8421504);
        }

        if (this.f_22667452) {
            this.drawCenteredString(this.f_72267899, this.getWidth() / 2, C_98027579.m_11231687(8), 16711680);
        }

        super.render(i, j, f);
    }

    public void m_40195377(String string) {
        this.f_22667452 = true;
        this.f_72267899 = string;
        Realms.m_58352341(string);
        this.m_40011366();
        this.addButton(new RealmsButton(667, this.getWidth() / 2 - 106, this.getHeight() / 4 + 120 + 12, m_05352511("gui.back")) {
            @Override
            public void mouseClicked() {
                C_27571446.this.m_77083852();
            }
        });
    }

    public void m_34606368(String string) {
        this.f_33679598 = string;
    }

    public boolean m_48198621() {
        return this.f_65794767;
    }
}

