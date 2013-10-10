package net.minecraft.client.gui.screen.multiplayer;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.gui.widget.EntryListWidget__Entry;
import net.minecraft.client.gui.widget.LanServerEntry;
import net.minecraft.client.gui.widget.ServerListEntryWidget;
import net.minecraft.client.network.LanServerQueryManager__LanServer;
import net.minecraft.client.options.ServerList;

@Environment(EnvType.CLIENT)
public class MultiplayerServerListWidget extends EntryListWidget {
    private final MultiplayerScreen parent;
    private final List servers = Lists.newArrayList();
    private final List lanServers = Lists.newArrayList();
    private final EntryListWidget__Entry scanningWidget = new LanScanWidget();
    private int currentServerIndex = -1;

    public MultiplayerServerListWidget(MultiplayerScreen var1, Minecraft var2, int var3, int var4, int var5, int var6, int var7) {
        super(var2, var3, var4, var5, var6, var7);
        this.parent = var1;
    }

    @Override
    public EntryListWidget__Entry getEntry(int var1) {
        if (var1 < this.servers.size()) {
            return (EntryListWidget__Entry)this.servers.get(var1);
        }

        var1 -= this.servers.size();
        return var1 == 0 ? this.scanningWidget : (EntryListWidget__Entry)this.lanServers.get(--var1);
    }

    @Override
    protected int size() {
        return this.servers.size() + 1 + this.lanServers.size();
    }

    public void setCurrentServerIndex(int var1) {
        this.currentServerIndex = var1;
    }

    @Override
    protected boolean isEntrySelected(int var1) {
        return var1 == this.currentServerIndex;
    }

    public int getCurrentServerIndex() {
        return this.currentServerIndex;
    }

    public void setServers(ServerList var1) {
        this.servers.clear();

        for (int var2 = 0; var2 < var1.size(); var2++) {
            this.servers.add(new ServerListEntryWidget(this.parent, var1.get(var2)));
        }
    }

    public void setLanServers(List var1) {
        this.lanServers.clear();

        for (LanServerQueryManager__LanServer var3 : var1) {
            this.lanServers.add(new LanServerEntry(this.parent, var3));
        }
    }

    @Override
    protected int getScrollbarPosition() {
        return super.getScrollbarPosition() + 30;
    }

    @Override
    public int getRowWidth() {
        return super.getRowWidth() + 85;
    }
}

