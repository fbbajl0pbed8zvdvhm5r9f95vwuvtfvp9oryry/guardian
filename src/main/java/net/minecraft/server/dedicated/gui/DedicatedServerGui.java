package net.minecraft.server.dedicated.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EtchedBorder;
import javax.swing.border.TitledBorder;
import javax.swing.text.BadLocationException;
import javax.swing.text.Document;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.class_2097;
import net.minecraft.server.class_2098;
import net.minecraft.server.class_778;
import net.minecraft.server.class_779;
import net.minecraft.server.class_780;
import net.minecraft.server.dedicated.MinecraftDedicatedServer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.SERVER)
public class DedicatedServerGui extends JComponent {
    private static final Font FONT_MONOSPACE = new Font("Monospaced", 0, 12);
    private static final Logger LOGGER = LogManager.getLogger();
    private MinecraftDedicatedServer server;

    public static void create(MinecraftDedicatedServer var0) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception var3) {
        }

        DedicatedServerGui var1 = new DedicatedServerGui(var0);
        JFrame var2 = new JFrame("Minecraft server");
        var2.add(var1);
        var2.pack();
        var2.setLocationRelativeTo(null);
        var2.setVisible(true);
        var2.addWindowListener(new class_778(var0));
    }

    public DedicatedServerGui(MinecraftDedicatedServer var1) {
        this.server = var1;
        this.setPreferredSize(new Dimension(854, 480));
        this.setLayout(new BorderLayout());

        try {
            this.add(this.createLogPanel(), "Center");
            this.add(this.createStatsPanel(), "West");
        } catch (Exception var3) {
            LOGGER.error("Couldn't build server GUI", var3);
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
        JScrollPane var3 = new JScrollPane(var2, 22, 30);
        var2.setEditable(false);
        var2.setFont(FONT_MONOSPACE);
        JTextField var4 = new JTextField();
        var4.addActionListener(new class_779(this, var4));
        var2.addFocusListener(new class_780(this));
        var1.add(var3, "Center");
        var1.add(var4, "South");
        var1.setBorder(new TitledBorder(new EtchedBorder(), "Log and chat"));
        Thread var5 = new Thread(new class_2097(this, var2, var3));
        var5.setDaemon(true);
        var5.start();
        return var1;
    }

    public void appendToConsole(JTextArea var1, JScrollPane var2, String var3) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(new class_2098(this, var1, var2, var3));
        } else {
            Document var4 = var1.getDocument();
            JScrollBar var5 = var2.getVerticalScrollBar();
            boolean var6 = false;
            if (var2.getViewport().getView() == var1) {
                var6 = var5.getValue() + var5.getSize().getHeight() + FONT_MONOSPACE.getSize() * 4 > var5.getMaximum();
            }

            try {
                var4.insertString(var4.getLength(), var3, null);
            } catch (BadLocationException var8) {
            }

            if (var6) {
                var5.setValue(Integer.MAX_VALUE);
            }
        }
    }
}

