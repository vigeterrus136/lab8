package test.lab.client.gui;

import reqres.CommandResponse;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import java.util.Locale;

public class LoginDialog extends JDialog implements LocaleManager.LocaleChangeListener {
    private final CommandGateway gateway;
    private final LocaleManager localeManager;
    private final JLabel languageLabel = new JLabel();
    private final JLabel loginLabel = new JLabel();
    private final JLabel passwordLabel = new JLabel();
    private final JTextField loginField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private final JComboBox<Locale> localeBox = new JComboBox<Locale>();
    private final JButton signInButton = new JButton();
    private final JButton registerButton = new JButton();
    private boolean authenticated;

    public LoginDialog(JFrame owner, CommandGateway gateway, LocaleManager localeManager) {
        super(owner, true);
        this.gateway = gateway;
        this.localeManager = localeManager;
        this.localeManager.addListener(this);
        buildUi();
        updateTexts();
        pack();
        setLocationRelativeTo(owner);
    }

    public boolean showDialog() {
        setVisible(true);
        return authenticated;
    }

    @Override
    public void localeChanged(Locale newLocale) {
        updateTexts();
    }

    private void buildUi() {
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(14, 14, 8, 14));
        addRow(form, 0, languageLabel, localeBox);
        addRow(form, 1, loginLabel, loginField);
        addRow(form, 2, passwordLabel, passwordField);
        add(form, BorderLayout.CENTER);

        DefaultComboBoxModel<Locale> model = new DefaultComboBoxModel<Locale>();
        for (Locale locale : localeManager.getSupportedLocales()) {
            model.addElement(locale);
        }
        localeBox.setModel(model);
        localeBox.setRenderer((list, value, index, selected, focus) -> new JLabel(GuiMessages.localeTitle(value)));
        localeBox.setSelectedItem(localeManager.getLocale());
        localeBox.addActionListener(event -> localeManager.setLocale((Locale) localeBox.getSelectedItem()));

        JPanel buttons = new JPanel();
        signInButton.addActionListener(event -> authenticate("login"));
        registerButton.addActionListener(event -> authenticate("register"));
        buttons.add(signInButton);
        buttons.add(registerButton);
        add(buttons, BorderLayout.SOUTH);
    }

    private void addRow(JPanel form, int row, JLabel label, java.awt.Component field) {
        GridBagConstraints lc = new GridBagConstraints();
        lc.gridx = 0;
        lc.gridy = row;
        lc.anchor = GridBagConstraints.WEST;
        lc.insets = new Insets(5, 5, 5, 10);
        form.add(label, lc);

        GridBagConstraints fc = new GridBagConstraints();
        fc.gridx = 1;
        fc.gridy = row;
        fc.weightx = 1.0;
        fc.fill = GridBagConstraints.HORIZONTAL;
        fc.insets = new Insets(5, 5, 5, 5);
        form.add(field, fc);
    }

    private void updateTexts() {
        setTitle(localeManager.text("login.title"));
        languageLabel.setText(localeManager.text("login.language"));
        loginLabel.setText(localeManager.text("login.login"));
        passwordLabel.setText(localeManager.text("login.password"));
        signInButton.setText(localeManager.text("login.signIn"));
        registerButton.setText(localeManager.text("login.register"));
        repaint();
        pack();
    }

    private void authenticate(final String command) {
        final String login = loginField.getText() == null ? "" : loginField.getText().trim();
        final String password = new String(passwordField.getPassword());
        setButtonsEnabled(false);
        new SwingWorker<CommandResponse, Void>() {
            @Override
            protected CommandResponse doInBackground() throws IOException {
                return gateway.authenticate(command, login, password);
            }

            @Override
            protected void done() {
                setButtonsEnabled(true);
                try {
                    CommandResponse response = get();
                    if (response.isSuccess()) {
                        authenticated = true;
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(LoginDialog.this, response.getMessage(),
                                localeManager.text("login.failed"), JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(LoginDialog.this, e.getMessage(),
                            localeManager.text("login.failed"), JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void setButtonsEnabled(boolean enabled) {
        signInButton.setEnabled(enabled);
        registerButton.setEnabled(enabled);
    }
}
