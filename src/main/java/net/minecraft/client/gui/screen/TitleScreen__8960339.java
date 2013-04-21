package net.minecraft.client.gui.screen;

import java.net.URL;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Formatting;
import net.minecraft.util.HttpUtil;

@Environment(EnvType.CLIENT)
class TitleScreen__8960339 implements Runnable {
    TitleScreen__8960339(TitleScreen var1) {
        this.f_3670582 = var1;
    }

    @Override
    public void run() {
        try {
            String var1 = HttpUtil.get(new URL("http://assets.minecraft.net/1_6_has_been_released.flag"));
            if (var1 != null && var1.length() > 0) {
                var1 = var1.trim();
                synchronized (TitleScreen.m_0898161(this.f_3670582)) {
                    TitleScreen.m_0774599(this.f_3670582, Formatting.BOLD + "Notice!" + Formatting.RESET + " Minecraft 1.6 is available for manual download.");
                    TitleScreen.m_8606765(this.f_3670582, var1);
                    TitleScreen.m_8699937(this.f_3670582, TitleScreen.m_8467385(this.f_3670582).getWidth(TitleScreen.m_3531056(this.f_3670582)));
                    TitleScreen.m_4645016(this.f_3670582, TitleScreen.m_9994412(this.f_3670582).getWidth(TitleScreen.MORE_INFO));
                    int var3 = Math.max(TitleScreen.m_0685144(this.f_3670582), TitleScreen.m_2587639(this.f_3670582));
                    TitleScreen.m_2432236(this.f_3670582, (this.f_3670582.width - var3) / 2);
                    TitleScreen.m_0245065(this.f_3670582, ((ButtonWidget)TitleScreen.m_5770904(this.f_3670582).get(0)).y - 24);
                    TitleScreen.m_7654922(this.f_3670582, TitleScreen.m_5889491(this.f_3670582) + var3);
                    TitleScreen.m_0439591(this.f_3670582, TitleScreen.m_1042344(this.f_3670582) + 24);
                }
            }
        } catch (Throwable var6) {
            var6.printStackTrace();
        }
    }
}

