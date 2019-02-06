package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class C_7960165 {
    private final Minecraft f_8975165;
    private final C_9169016 f_8803404;
    private float f_3654479;

    public C_7960165(C_9169016 c_9169016) {
        this.f_8803404 = c_9169016;
        this.f_8975165 = Minecraft.getInstance();
    }

    public void m_3725073(float f, float g) {
        this.f_3654479 += f;
        this.f_8803404.m_7478374(this.f_8975165, MathHelper.sin(this.f_3654479 * 0.001F) * 5.0F + 25.0F, -this.f_3654479 * 0.1F, g);
        this.f_8975165.window.setupGuiState(Minecraft.IS_MAC);
    }
}

