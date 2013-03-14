package net.minecraft.client.realms;

import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.realms.dto.RealmsServer;

@Environment(EnvType.CLIENT)
class RealmsServerList__ServerComparator implements Comparator {
    private final String username;

    private RealmsServerList__ServerComparator(RealmsServerList__ServerListTimerTask var1, String var2) {
        this.f_12620458 = var1;
        this.username = var2;
    }

    public int compare(RealmsServer var1, RealmsServer var2) {
        if (var1.owner.equals(var2.owner)) {
            if (var1.id < var2.id) {
                return 1;
            } else {
                return var1.id > var2.id ? -1 : 0;
            }
        } else {
            if (var1.owner.equals(this.username)) {
                return -1;
            }

            if (var2.owner.equals(this.username)) {
                return 1;
            }

            if (var1.state.equals("CLOSED") || var2.state.equals("CLOSED")) {
                if (var1.state.equals("CLOSED")) {
                    return 1;
                }

                if (var2.state.equals("CLOSED")) {
                    return 0;
                }
            }

            if (var1.id < var2.id) {
                return 1;
            } else {
                return var1.id > var2.id ? -1 : 0;
            }
        }
    }
}

