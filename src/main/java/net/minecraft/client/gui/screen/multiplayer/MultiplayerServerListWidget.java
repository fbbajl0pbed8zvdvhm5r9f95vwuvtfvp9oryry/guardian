package net.minecraft.client.gui.screen.multiplayer;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.gui.widget.ServerListEntryWidget;
import net.minecraft.client.network.LanServerEntry;
import net.minecraft.client.options.ServerList;

@Environment(EnvType.CLIENT)
public class MultiplayerServerListWidget extends EntryListWidget<MultiplayerServerListWidget.C_41899503> {
    private final MultiplayerScreen parent;
    private final List<ServerListEntryWidget> servers = Lists.newArrayList();
    private final MultiplayerServerListWidget.C_41899503 scanningWidget = new LanScanWidget();
    private final List<net.minecraft.client.gui.widget.LanServerEntry> lanServers = Lists.newArrayList();
    private int currentServerIndex = -1;

    private void m_47047687() {
        this.clear();
        this.servers.forEach(this::add);
        this.add(this.scanningWidget);
        this.lanServers.forEach(this::add);
    }

    public MultiplayerServerListWidget(MultiplayerScreen multiplayerScreen, Minecraft minecraft, int i, int j, int k, int l, int m) {
        super(minecraft, i, j, k, l, m);
        this.parent = multiplayerScreen;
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

        this.m_47047687();
    }

    public void setLanServers(List<LanServerEntry> list) {
        this.lanServers.clear();

        for (LanServerEntry lanServerEntry : list) {
            this.lanServers.add(new net.minecraft.client.gui.widget.LanServerEntry(this.parent, lanServerEntry));
        }

        this.m_47047687();
    }

    @Override
    protected int getScrollbarPosition() {
        return super.getScrollbarPosition() + 30;
    }

    @Override
    public int getRowWidth() {
        return super.getRowWidth() + 85;
    }

    @Environment(EnvType.CLIENT)
    public abstract static class C_41899503 extends EntryListWidget.Entry<MultiplayerServerListWidget.C_41899503> {
    }
}

