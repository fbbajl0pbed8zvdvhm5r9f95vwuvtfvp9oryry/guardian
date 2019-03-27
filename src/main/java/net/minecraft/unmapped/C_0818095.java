package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class C_0818095 extends C_8936942 {
    protected final C_0818095.C_6298894 onPress;

    public C_0818095(int i, int j, int k, int l, String string, C_0818095.C_6298894 c_6298894) {
        super(i, j, k, l, string);
        this.onPress = c_6298894;
    }

    @Override
    public void onPress() {
        this.onPress.onPress(this);
    }

    @Environment(EnvType.CLIENT)
    public interface C_6298894 {
        void onPress(C_0818095 c_0818095);
    }
}

