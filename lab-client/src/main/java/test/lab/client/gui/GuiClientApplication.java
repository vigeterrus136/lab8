package test.lab.client.gui;

import test.lab.client.DatagramCommandClient;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class GuiClientApplication {
    private final DatagramCommandClient networkClient;

    public GuiClientApplication(DatagramCommandClient networkClient) {
        this.networkClient = networkClient;
    }

    public void start() {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception ignored) {
                }
                LocaleManager localeManager = new LocaleManager();
                CommandGateway gateway = new CommandGateway(networkClient);
                LoginDialog loginDialog = new LoginDialog(null, gateway, localeManager);
                if (loginDialog.showDialog()) {
                    MainFrame frame = new MainFrame(gateway, localeManager);
                    frame.setVisible(true);
                } else {
                    gateway.close();
                    JOptionPane.showMessageDialog(null, localeManager.text("login.failed"));
                }
            }
        });
    }
}
