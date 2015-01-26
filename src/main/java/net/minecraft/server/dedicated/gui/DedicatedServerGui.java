package net.minecraft.server.dedicated.gui;

import com.mojang.util.QueueLogAppender;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JList;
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
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.MinecraftDedicatedServer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.SERVER)
public class DedicatedServerGui extends JComponent {
    private static final Font FONT_MONOSPACE = new Font("Monospaced", 0, 12);
    private static final Logger LOGGER = LogManager.getLogger();
    private MinecraftDedicatedServer server;

    public static void create(final MinecraftDedicatedServer server) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception var3) {
        }

        DedicatedServerGui dedicatedServerGui = new DedicatedServerGui(server);
        JFrame jFrame = new JFrame("Minecraft server");
        jFrame.add(dedicatedServerGui);
        jFrame.pack();
        jFrame.setLocationRelativeTo(null);
        jFrame.setVisible(true);
        jFrame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent windowEvent) {
                server.stopRunning();

                while (!server.isStopped()) {
                    try {
                        Thread.sleep(100L);
                    } catch (InterruptedException interruptedException) {
                        interruptedException.printStackTrace();
                    }
                }

                System.exit(0);
            }
        });
    }

    public DedicatedServerGui(MinecraftDedicatedServer minecraftDedicatedServer) {
        this.server = minecraftDedicatedServer;
        this.setPreferredSize(new Dimension(854, 480));
        this.setLayout(new BorderLayout());

        try {
            this.add(this.createLogPanel(), "Center");
            this.add(this.createStatsPanel(), "West");
        } catch (Exception exception) {
            LOGGER.error("Couldn't build server GUI", exception);
        }
    }

    private JComponent createStatsPanel() throws Exception {
        JPanel jPanel = new JPanel(new BorderLayout());
        jPanel.add(new PlayerStatsGui(this.server), "North");
        jPanel.add(this.createPlaysPanel(), "Center");
        jPanel.setBorder(new TitledBorder(new EtchedBorder(), "Stats"));
        return jPanel;
    }

    private JComponent createPlaysPanel() throws Exception {
        JList jList = new PlayerListGui(this.server);
        JScrollPane jScrollPane = new JScrollPane(jList, 22, 30);
        jScrollPane.setBorder(new TitledBorder(new EtchedBorder(), "Players"));
        return jScrollPane;
    }

    private JComponent createLogPanel() throws Exception {
        JPanel jPanel = new JPanel(new BorderLayout());
        final JTextArea jTextArea = new JTextArea();
        final JScrollPane jScrollPane = new JScrollPane(jTextArea, 22, 30);
        jTextArea.setEditable(false);
        jTextArea.setFont(FONT_MONOSPACE);
        final JTextField jTextField = new JTextField();
        jTextField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent actionEvent) {
                String string = jTextField.getText().trim();
                if (string.length() > 0) {
                    DedicatedServerGui.this.server.enqueueCommand(string, MinecraftServer.getServer());
                }

                jTextField.setText("");
            }
        });
        jTextArea.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent focusEvent) {
            }
        });
        jPanel.add(jScrollPane, "Center");
        jPanel.add(jTextField, "South");
        jPanel.setBorder(new TitledBorder(new EtchedBorder(), "Log and chat"));
        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                String string;
                while ((string = QueueLogAppender.getNextLogEvent("ServerGuiConsole")) != null) {
                    DedicatedServerGui.this.appendToConsole(jTextArea, jScrollPane, string);
                }
            }
        });
        thread.setDaemon(true);
        thread.start();
        return jPanel;
    }

    public void appendToConsole(final JTextArea textArea, final JScrollPane scrollPane, final String string) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    DedicatedServerGui.this.appendToConsole(textArea, scrollPane, string);
                }
            });
        } else {
            Document document = textArea.getDocument();
            JScrollBar jScrollBar = scrollPane.getVerticalScrollBar();
            boolean bl = false;
            if (scrollPane.getViewport().getView() == textArea) {
                bl = jScrollBar.getValue() + jScrollBar.getSize().getHeight() + FONT_MONOSPACE.getSize() * 4 > jScrollBar.getMaximum();
            }

            try {
                document.insertString(document.getLength(), string, null);
            } catch (BadLocationException var8) {
            }

            if (bl) {
                jScrollBar.setValue(Integer.MAX_VALUE);
            }
        }
    }
}

