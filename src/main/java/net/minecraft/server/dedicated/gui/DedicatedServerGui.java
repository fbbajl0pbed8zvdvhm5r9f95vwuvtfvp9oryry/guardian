package net.minecraft.server.dedicated.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.logging.Logger;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.EtchedBorder;
import javax.swing.border.TitledBorder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.dedicated.DedicatedServer;

@Environment(EnvType.SERVER)
public class DedicatedServerGui extends JComponent {
    public static Logger LOGGER = Logger.getLogger("Minecraft");
    private static boolean enabled = false;
    private DedicatedServer server;

    public static void create(DedicatedServer var0) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception var3) {
        }

        DedicatedServerGui var1 = new DedicatedServerGui(var0);
        enabled = true;
        JFrame var2 = new JFrame("Minecraft server");
        var2.add(var1);
        var2.pack();
        var2.setLocationRelativeTo(null);
        var2.setVisible(true);
        var2.addWindowListener(new DedicatedServerGui__02519014(var0));
    }

    public DedicatedServerGui(DedicatedServer var1) {
        this.server = var1;
        this.setPreferredSize(new Dimension(854, 480));
        this.setLayout(new BorderLayout());

        try {
            this.add(this.createLogPanel(), "Center");
            this.add(this.createStatsPanel(), "West");
        } catch (Exception var3) {
            var3.printStackTrace();
        }
    }

    private JComponent createStatsPanel() {
        JPanel var1 = new JPanel(new BorderLayout());
        var1.add(new PlayerStatsGui(this.server), "North");
        var1.add(this.createPlaysPanel(), "Center");
        var1.setBorder(new TitledBorder(new EtchedBorder(), "Stats"));
        return var1;
    }

    private JComponent createPlaysPanel() {
        PlayerListGui var1 = new PlayerListGui(this.server);
        JScrollPane var2 = new JScrollPane(var1, 22, 30);
        var2.setBorder(new TitledBorder(new EtchedBorder(), "Players"));
        return var2;
    }

    private JComponent createLogPanel() {
        JPanel var1 = new JPanel(new BorderLayout());
        JTextArea var2 = new JTextArea();
        LOGGER.addHandler(new LogHandler(var2));
        JScrollPane var3 = new JScrollPane(var2, 22, 30);
        var2.setEditable(false);
        JTextField var4 = new JTextField();
        var4.addActionListener(new DedicatedServerGui__59009041(this, var4));
        var2.addFocusListener(new DedicatedServerGui__78250670(this));
        var1.add(var3, "Center");
        var1.add(var4, "South");
        var1.setBorder(new TitledBorder(new EtchedBorder(), "Log and chat"));
        return var1;
    }
}

