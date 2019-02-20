package net.minecraft.server.dedicated;

import com.mojang.authlib.GameProfile;
import java.io.IOException;
import net.minecraft.server.PlayerManager;
import net.minecraft.unmapped.C_41635789;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DedicatedPlayerManager extends PlayerManager {
    private static final Logger LOGGER = LogManager.getLogger();

    public DedicatedPlayerManager(DedicatedServer dedicatedServer) {
        super(dedicatedServer, dedicatedServer.m_90008518().f_46306222);
        C_41635789 c_41635789 = dedicatedServer.m_90008518();
        this.updateViewDistance(c_41635789.f_48010406, c_41635789.f_48010406 - 2);
        super.setEnforceWhitelist(c_41635789.f_85256598.get());
        if (!dedicatedServer.isSingleplayer()) {
            this.getBans().setEnabled(true);
            this.getIpBans().setEnabled(true);
        }

        this.loadPlayerBans();
        this.savePlayerBans();
        this.loadIpBans();
        this.saveIpBans();
        this.loadOps();
        this.loadWhitelist();
        this.saveOps();
        if (!this.getWhitelist().getFile().exists()) {
            this.saveWhitelist();
        }
    }

    @Override
    public void setEnforceWhitelist(boolean bl) {
        super.setEnforceWhitelist(bl);
        this.getServer().m_81709437(bl);
    }

    @Override
    public void addOp(GameProfile gameProfile) {
        super.addOp(gameProfile);
        this.saveOps();
    }

    @Override
    public void removeOp(GameProfile gameProfile) {
        super.removeOp(gameProfile);
        this.saveOps();
    }

    @Override
    public void reloadWhitelist() {
        this.loadWhitelist();
    }

    private void saveIpBans() {
        try {
            this.getIpBans().save();
        } catch (IOException iOException) {
            LOGGER.warn("Failed to save ip banlist: ", iOException);
        }
    }

    private void savePlayerBans() {
        try {
            this.getBans().save();
        } catch (IOException iOException) {
            LOGGER.warn("Failed to save user banlist: ", iOException);
        }
    }

    private void loadIpBans() {
        try {
            this.getIpBans().load();
        } catch (IOException iOException) {
            LOGGER.warn("Failed to load ip banlist: ", iOException);
        }
    }

    private void loadPlayerBans() {
        try {
            this.getBans().load();
        } catch (IOException iOException) {
            LOGGER.warn("Failed to load user banlist: ", iOException);
        }
    }

    private void loadOps() {
        try {
            this.getOps().load();
        } catch (Exception exception) {
            LOGGER.warn("Failed to load operators list: ", exception);
        }
    }

    private void saveOps() {
        try {
            this.getOps().save();
        } catch (Exception exception) {
            LOGGER.warn("Failed to save operators list: ", exception);
        }
    }

    private void loadWhitelist() {
        try {
            this.getWhitelist().load();
        } catch (Exception exception) {
            LOGGER.warn("Failed to load white-list: ", exception);
        }
    }

    private void saveWhitelist() {
        try {
            this.getWhitelist().save();
        } catch (Exception exception) {
            LOGGER.warn("Failed to save white-list: ", exception);
        }
    }

    @Override
    public boolean isWhitelisted(GameProfile gameProfile) {
        return !this.isWhitelistEnforced() || this.isOp(gameProfile) || this.getWhitelist().isWhitelisted(gameProfile);
    }

    public DedicatedServer getServer() {
        return (DedicatedServer)super.getServer();
    }

    @Override
    public boolean canBypassPlayerLimit(GameProfile gameProfile) {
        return this.getOps().bypassesPlayerLimit(gameProfile);
    }
}

