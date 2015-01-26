package net.minecraft.client.gui.screen.multiplayer;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.gui.widget.LanServerEntry;
import net.minecraft.client.gui.widget.ServerListEntryWidget;
import net.minecraft.client.network.LanServerQueryManager;
import net.minecraft.client.options.ServerList;

@Environment(EnvType.CLIENT)
public class MultiplayerServerListWidget extends EntryListWidget {
    private final MultiplayerScreen parent;
    private final List<ServerListEntryWidget> servers = Lists.newArrayList();
    private final List<LanServerEntry> lanServers = Lists.newArrayList();
    private final EntryListWidget.Entry scanningWidget = new LanScanWidget();
    private int currentServerIndex = -1;

    public MultiplayerServerListWidget(MultiplayerScreen multiplayerScreen, Minecraft minecraft, int i, int j, int k, int l, int m) {
        super(minecraft, i, j, k, l, m);
        this.parent = multiplayerScreen;
    }

    @Override
    public EntryListWidget.Entry getEntry(int i) {
        if (i < this.servers.size()) {
            return this.servers.get(i);
        }

        i -= this.servers.size();
        return i == 0 ? this.scanningWidget : this.lanServers.get(--i);
    }

    @Override
    protected int size() {
        return this.servers.size() + 1 + this.lanServers.size();
    }

    public void setCurrentServerIndex(int i) {
        this.currentServerIndex = i;
    }

    @Override
    protected boolean isEntrySelected(int i) {
        return i == this.currentServerIndex;
    }

    public int getCurrentServerIndex() {
        return this.currentServerIndex;
    }

    public void setServers(ServerList serverList) {
        this.servers.clear();

        for (int i = 0; i < serverList.size(); i++) {
            this.servers.add(new ServerListEntryWidget(this.parent, serverList.get(i)));
        }
    }

    public void setLanServers(List<LanServerQueryManager.LanServer> list) {
        this.lanServers.clear();

        for (LanServerQueryManager.LanServer lanServer : list) {
            this.lanServers.add(new LanServerEntry(this.parent, lanServer));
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

