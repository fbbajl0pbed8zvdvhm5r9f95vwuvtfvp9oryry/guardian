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
public final class C_77704617 implements AutoCloseable {
    private final Minecraft f_92642898;
    private final ScreenManager f_50714805;

    public C_77704617(Minecraft minecraft) {
        this.f_92642898 = minecraft;
        this.f_50714805 = new ScreenManager(this::m_18247211);
    }

    public Monitor m_18247211(long l) {
        Monitor monitor = new Monitor(this.f_50714805, l);
        Option.f_16117511.setMaxValue(monitor.getModeCount());
        return monitor;
    }

    public Window m_61158324(WindowOptions windowOptions, String string, String string2) {
        return new Window(this.f_92642898, this.f_50714805, windowOptions, string, string2);
    }

    @Override
    public void close() {
        this.f_50714805.shutdown();
    }
}

