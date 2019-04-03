package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.Monitor;
import com.mojang.blaze3d.platform.ScreenManager;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.platform.WindowOptions;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.options.Option;

@Environment(EnvType.CLIENT)
public final class C_0391467 implements AutoCloseable {
    private final Minecraft f_8224578;
    private final ScreenManager f_8951923;

    public C_0391467(Minecraft minecraft) {
        this.f_8224578 = minecraft;
        this.f_8951923 = new ScreenManager(this::m_1713773);
    }

    public Monitor m_1713773(long l) {
        Monitor monitor = new Monitor(this.f_8951923, l);
        Option.f_5179422.setMaxValue(monitor.getModeCount());
        return monitor;
    }

    public Window m_4807316(WindowOptions windowOptions, String string, String string2) {
        return new Window(this.f_8224578, this.f_8951923, windowOptions, string, string2);
    }

    @Override
    public void close() {
        this.f_8951923.shutdown();
    }
}

