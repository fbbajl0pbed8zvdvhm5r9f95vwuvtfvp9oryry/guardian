package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.Realms;
import net.minecraft.realms.RealmsButton;
import net.minecraft.realms.RealmsScreen;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class C_9684604 extends RealmsScreen {
    private static final Logger f_1787065 = LogManager.getLogger();
    private final int f_3491805 = 666;
    private final int f_8420217 = 667;
    private final RealmsScreen f_2426654;
    private final C_0169072 f_6329361;
    private volatile String f_1355338 = "";
    private volatile boolean f_4842355;
    private volatile String f_4987052;
    private volatile boolean f_5645772;
    private int f_2009375;
    private final C_0169072 f_3870927;
    private final int f_8414782 = 212;
    public static final String[] f_1352821 = new String[]{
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

    public C_9684604(RealmsScreen realmsScreen, C_0169072 c_0169072) {
        this.f_2426654 = realmsScreen;
        this.f_3870927 = c_0169072;
        c_0169072.m_3238027(this);
        this.f_6329361 = c_0169072;
    }

    public void m_6217948() {
        Thread thread = new Thread(this.f_6329361, "Realms-long-running-task");
        thread.setUncaughtExceptionHandler(new C_6430922(f_1787065));
        thread.start();
    }

    @Override
    public void tick() {
        super.tick();
        Realms.narrateRepeatedly(this.f_1355338);
        this.f_2009375++;
        this.f_3870927.m_1728608();
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (i == 256) {
            this.m_2978808();
            return true;
        } else {
            return super.keyPressed(i, j, k);
        }
    }

    @Override
    public void init() {
        this.f_3870927.m_2763835();
        this.buttonsAdd(new RealmsButton(666, this.width() / 2 - 106, C_5477698.m_8811248(12), 212, 20, getLocalizedString("gui.cancel")) {
            @Override
            public void onPress() {
                C_9684604.this.m_2978808();
            }
        });
    }

    private void m_2978808() {
        this.f_5645772 = true;
        this.f_3870927.m_8880024();
        Realms.setScreen(this.f_2426654);
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.f_1355338, this.width() / 2, C_5477698.m_8811248(3), 16777215);
        if (!this.f_4842355) {
            this.drawCenteredString(f_1352821[this.f_2009375 % f_1352821.length], this.width() / 2, C_5477698.m_8811248(8), 8421504);
        }

        if (this.f_4842355) {
            this.drawCenteredString(this.f_4987052, this.width() / 2, C_5477698.m_8811248(8), 16711680);
        }

        super.render(i, j, f);
    }

    public void m_5743995(String string) {
        this.f_4842355 = true;
        this.f_4987052 = string;
        Realms.narrateNow(string);
        this.buttonsClear();
        this.buttonsAdd(new RealmsButton(667, this.width() / 2 - 106, this.height() / 4 + 120 + 12, getLocalizedString("gui.back")) {
            @Override
            public void onPress() {
                C_9684604.this.m_2978808();
            }
        });
    }

    public void m_4664103(String string) {
        this.f_1355338 = string;
    }

    public boolean m_4150324() {
        return this.f_5645772;
    }
}

