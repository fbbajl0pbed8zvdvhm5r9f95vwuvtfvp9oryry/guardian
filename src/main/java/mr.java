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
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.SERVER)
public class mr extends JComponent {
    private static final Font a = new Font("Monospaced", 0, 12);
    private static final Logger b = LogManager.getLogger();
    private mm c;

    public static void a(mm var0) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception var3) {
        }

        mr var1 = new mr(var0);
        JFrame var2 = new JFrame("Minecraft server");
        var2.add(var1);
        var2.pack();
        var2.setLocationRelativeTo(null);
        var2.setVisible(true);
        var2.addWindowListener(new ms(var0));
    }

    public mr(mm var1) {
        this.c = var1;
        this.setPreferredSize(new Dimension(854, 480));
        this.setLayout(new BorderLayout());

        try {
            this.add(this.c(), "Center");
            this.add(this.a(), "West");
        } catch (Exception var3) {
            b.error("Couldn't build server GUI", var3);
        }
    }

    private JComponent a() {
        JPanel var1 = new JPanel(new BorderLayout());
        var1.add(new my(this.c), "North");
        var1.add(this.b(), "Center");
        var1.setBorder(new TitledBorder(new EtchedBorder(), "Stats"));
        return var1;
    }

    private JComponent b() {
        mx var1 = new mx(this.c);
        JScrollPane var2 = new JScrollPane(var1, 22, 30);
        var2.setBorder(new TitledBorder(new EtchedBorder(), "Players"));
        return var2;
    }

    private JComponent c() {
        JPanel var1 = new JPanel(new BorderLayout());
        JTextArea var2 = new JTextArea();
        JScrollPane var3 = new JScrollPane(var2, 22, 30);
        var2.setEditable(false);
        var2.setFont(a);
        JTextField var4 = new JTextField();
        var4.addActionListener(new mt(this, var4));
        var2.addFocusListener(new mu(this));
        var1.add(var3, "Center");
        var1.add(var4, "South");
        var1.setBorder(new TitledBorder(new EtchedBorder(), "Log and chat"));
        Thread var5 = new Thread(new mv(this, var2, var3));
        var5.setDaemon(true);
        var5.start();
        return var1;
    }

    public void a(JTextArea var1, JScrollPane var2, String var3) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(new mw(this, var1, var2, var3));
        } else {
            Document var4 = var1.getDocument();
            JScrollBar var5 = var2.getVerticalScrollBar();
            boolean var6 = false;
            if (var2.getViewport().getView() == var1) {
                var6 = var5.getValue() + var5.getSize().getHeight() + a.getSize() * 4 > var5.getMaximum();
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

