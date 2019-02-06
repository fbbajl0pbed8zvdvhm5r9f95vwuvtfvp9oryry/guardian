package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class C_95787742 {
    private final Minecraft f_96497005;
    private final C_21878629 f_30176554;
    private float f_06420315;

    public C_95787742(C_21878629 c_21878629) {
        this.f_30176554 = c_21878629;
        this.f_96497005 = Minecraft.getInstance();
    }

    public void m_22334914(float f, float g) {
        this.f_06420315 += f;
        this.f_30176554.m_81295546(this.f_96497005, MathHelper.sin(this.f_06420315 * 0.001F) * 5.0F + 25.0F, -this.f_06420315 * 0.1F, g);
        this.f_96497005.window.setupGuiState(Minecraft.IS_MAC);
    }
}

