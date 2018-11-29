package net.minecraft.server.dedicated.gui;

import com.google.common.collect.Lists;
import com.mojang.util.QueueLogAppender;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Collection;
import java.util.concurrent.atomic.AtomicBoolean;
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
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.util.logging.UncaughtExceptionLogger;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DedicatedServerGui extends JComponent {
    private static final Font FONT_MONOSPACE = new Font("Monospaced", 0, 12);
    private static final Logger LOGGER = LogManager.getLogger();
    private final DedicatedServer server;
    private Thread consoleUpdateThread;
    private final Collection<Runnable> f_13628999 = Lists.newArrayList();
    private final AtomicBoolean f_08130978 = new AtomicBoolean();

    public static DedicatedServerGui create(final DedicatedServer dedicatedServer) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception var3) {
        }

        final JFrame jFrame = new JFrame("Minecraft server");
        final DedicatedServerGui dedicatedServerGui = new DedicatedServerGui(dedicatedServer);
        jFrame.setDefaultCloseOperation(2);
        jFrame.add(dedicatedServerGui);
        jFrame.pack();
        jFrame.setLocationRelativeTo(null);
        jFrame.setVisible(true);
        jFrame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent windowEvent) {
                if (!dedicatedServerGui.f_08130978.getAndSet(true)) {
                    jFrame.setTitle("Minecraft server - shutting down!");
                    dedicatedServer.stop(true);
                    dedicatedServerGui.m_14854915();
                }
            }
        });
        dedicatedServerGui.m_14002850(jFrame::dispose);
        dedicatedServerGui.start();
        return dedicatedServerGui;
    }

    private DedicatedServerGui(DedicatedServer dedicatedServer) {
        this.server = dedicatedServer;
        this.setPreferredSize(new Dimension(854, 480));
        this.setLayout(new BorderLayout());

        try {
            this.add(this.createLogPanel(), "Center");
            this.add(this.createStatsPanel(), "West");
        } catch (Exception exception) {
            LOGGER.error("Couldn't build server GUI", exception);
        }
    }

    public void m_14002850(Runnable runnable) {
        this.f_13628999.add(runnable);
    }

    private JComponent createStatsPanel() throws Exception {
        JPanel jPanel = new JPanel(new BorderLayout());
        PlayerStatsGui playerStatsGui = new PlayerStatsGui(this.server);
        this.f_13628999.add(playerStatsGui::m_13492262);
        jPanel.add(playerStatsGui, "North");
        jPanel.add(this.createPlaysPanel(), "Center");
        jPanel.setBorder(new TitledBorder(new EtchedBorder(), "Stats"));
        return jPanel;
    }

    private JComponent createPlaysPanel() throws Exception {
        JList<?> jList = new PlayerListGui(this.server);
        JScrollPane jScrollPane = new JScrollPane(jList, 22, 30);
        jScrollPane.setBorder(new TitledBorder(new EtchedBorder(), "Players"));
        return jScrollPane;
    }

    private JComponent createLogPanel() throws Exception {
        JPanel jPanel = new JPanel(new BorderLayout());
        JTextArea jTextArea = new JTextArea();
        JScrollPane jScrollPane = new JScrollPane(jTextArea, 22, 30);
        jTextArea.setEditable(false);
        jTextArea.setFont(FONT_MONOSPACE);
        JTextField jTextField = new JTextField();
        jTextField.addActionListener(actionEvent -> {
            String string = jTextField.getText().trim();
            if (!string.isEmpty()) {
                this.server.queueCommand(string, this.server.createCommandSourceStack());
            }

            jTextField.setText("");
        });
        jTextArea.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent focusEvent) {
            }
        });
        jPanel.add(jScrollPane, "Center");
        jPanel.add(jTextField, "South");
        jPanel.setBorder(new TitledBorder(new EtchedBorder(), "Log and chat"));
        this.consoleUpdateThread = new Thread(() -> {
            String string;
            while ((string = QueueLogAppender.getNextLogEvent("ServerGuiConsole")) != null) {
                this.appendToConsole(jTextArea, jScrollPane, string);
            }
        });
        this.consoleUpdateThread.setUncaughtExceptionHandler(new UncaughtExceptionLogger(LOGGER));
        this.consoleUpdateThread.setDaemon(true);
        return jPanel;
    }

    public void start() {
        this.consoleUpdateThread.start();
    }

    public void m_22576446() {
        if (!this.f_08130978.getAndSet(true)) {
            this.m_14854915();
        }
    }

    private void m_14854915() {
        this.f_13628999.forEach(Runnable::run);
    }

    public void appendToConsole(JTextArea jTextArea, JScrollPane jScrollPane, String string) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> this.appendToConsole(jTextArea, jScrollPane, string));
        } else {
            Document document = jTextArea.getDocument();
            JScrollBar jScrollBar = jScrollPane.getVerticalScrollBar();
            boolean bl = false;
            if (jScrollPane.getViewport().getView() == jTextArea) {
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

