package net.minecraft;

import com.mojang.authlib.GameProfile;

public class class_2082 {
    private final int field_8851;
    private final int field_8852;
    private GameProfile[] field_8853;

    public class_2082(int var1, int var2) {
        this.field_8851 = var1;
        this.field_8852 = var2;
    }

    public int method_8077() {
        return this.field_8851;
    }

    public int method_8079() {
        return this.field_8852;
    }

    public GameProfile[] method_8080() {
        return this.field_8853;
    }

    public void method_8078(GameProfile[] var1) {
        this.field_8853 = var1;
    }
}

