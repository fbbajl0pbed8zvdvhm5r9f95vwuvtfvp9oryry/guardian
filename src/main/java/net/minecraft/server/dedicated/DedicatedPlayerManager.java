package net.minecraft.server.dedicated;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import net.minecraft.server.PlayerManager;

public class DedicatedPlayerManager extends PlayerManager {
    private File field_2729;
    private File field_2730;

    public DedicatedPlayerManager(MinecraftDedicatedServer var1) {
        super(var1);
        this.field_2729 = var1.getFile("ops.txt");
        this.field_2730 = var1.getFile("white-list.txt");
        this.viewDistance = var1.getIntOrDefault("view-distance", 10);
        this.maxPlayers = var1.getIntOrDefault("max-players", 20);
        this.setWhitelistEnabled(var1.getBooleanOrDefault("white-list", false));
        if (!var1.isSinglePlayer()) {
            this.getBannedIps().setEnabled(true);
            this.getIpBanList().setEnabled(true);
        }

        this.getBannedIps().readFromFile();
        this.getBannedIps().saveWithHeader();
        this.getIpBanList().readFromFile();
        this.getIpBanList().saveWithHeader();
        this.loadOpList();
        this.loadWhitelist();
        this.saveOpList();
        if (!this.field_2730.exists()) {
            this.saveWhitelist();
        }
    }

    @Override
    public void setWhitelistEnabled(boolean var1) {
        super.setWhitelistEnabled(var1);
        this.getServer().setProperty("white-list", var1);
        this.getServer().saveAbstractPropertiesHandler();
    }

    @Override
    public void addAdmin(String var1) {
        super.addAdmin(var1);
        this.saveOpList();
    }

    @Override
    public void removeAdmin(String var1) {
        super.removeAdmin(var1);
        this.saveOpList();
    }

    @Override
    public void removeWhitelisted(String var1) {
        super.removeWhitelisted(var1);
        this.saveWhitelist();
    }

    @Override
    public void addWhitelisted(String var1) {
        super.addWhitelisted(var1);
        this.saveWhitelist();
    }

    @Override
    public void reloadWhitelist() {
        this.loadWhitelist();
    }

    private void loadOpList() {
        try {
            this.getAdmins().clear();
            BufferedReader var1 = new BufferedReader(new FileReader(this.field_2729));
            String var2 = "";

            while ((var2 = var1.readLine()) != null) {
                this.getAdmins().add(var2.trim().toLowerCase());
            }

            var1.close();
        } catch (Exception var3) {
            this.getServer().getLogManager().warn("Failed to load operators list: " + var3);
        }
    }

    private void saveOpList() {
        try {
            PrintWriter var1 = new PrintWriter(new FileWriter(this.field_2729, false));

            for (String var3 : this.getAdmins()) {
                var1.println(var3);
            }

            var1.close();
        } catch (Exception var4) {
            this.getServer().getLogManager().warn("Failed to save operators list: " + var4);
        }
    }

    private void loadWhitelist() {
        try {
            this.getWhitelist().clear();
            BufferedReader var1 = new BufferedReader(new FileReader(this.field_2730));
            String var2 = "";

            while ((var2 = var1.readLine()) != null) {
                this.getWhitelist().add(var2.trim().toLowerCase());
            }

            var1.close();
        } catch (Exception var3) {
            this.getServer().getLogManager().warn("Failed to load white-list: " + var3);
        }
    }

    private void saveWhitelist() {
        try {
            PrintWriter var1 = new PrintWriter(new FileWriter(this.field_2730, false));

            for (String var3 : this.getWhitelist()) {
                var1.println(var3);
            }

            var1.close();
        } catch (Exception var4) {
            this.getServer().getLogManager().warn("Failed to save white-list: " + var4);
        }
    }

    @Override
    public boolean isWhitelisted(String var1) {
        var1 = var1.trim().toLowerCase();
        return !this.isWhitelistEnabled() || this.canCheat(var1) || this.getWhitelist().contains(var1);
    }

    public MinecraftDedicatedServer getServer() {
        return (MinecraftDedicatedServer)super.getServer();
    }
}

