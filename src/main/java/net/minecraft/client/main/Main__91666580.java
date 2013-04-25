package net.minecraft.client.main;

import java.net.Authenticator;
import java.net.PasswordAuthentication;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class Main__91666580 extends Authenticator {
    public Main__91666580(String var1, String var2) {
        this.username = var1;
        this.password = var2;
    }

    @Override
    protected PasswordAuthentication getPasswordAuthentication() {
        return new PasswordAuthentication(this.username, this.password.toCharArray());
    }
}

