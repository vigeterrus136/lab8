package test.lab.client.gui;

import exceptions.InvalidInputException;
import main_classes.Dragon;
import reader_manager.InputSource;
import reader_manager.Reader;
import reqres.CommandParams;
import reqres.CommandResponse;
import utility.DragonCreature;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JToolBar;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

public class MainFrame extends JFrame implements LocaleManager.LocaleChangeListener {
    private static final List<String> COMMANDS = Arrays.asList(
            "help", "info", "show", "add", "update", "remove_by_id", "clear", "execute_script",
            "add_if_min", "remove_greater", "history", "max_by_character", "filter_contains_name",
            "print_unique_killer", "exit"
    );
    private static final Set<String> COMMANDS_WITH_DRAGON = new HashSet<String>(Arrays.asList(
            "add", "update", "add_if_min", "remove_greater"
    ));

    private final CommandGateway gateway;
    private final LocaleManager localeManager;
    private final DragonTableModel tableModel;
    private final JTable table;
    private final DragonCanvas canvas;
    private final JTextArea logArea = new JTextArea(8, 80);
    private final JComboBox<String> commandBox = new JComboBox<String>();
    private final JTextField argumentField = new JTextField(20);
    private final JButton executeButton = new JButton();
    private final JButton addButton = new JButton();
    private final JButton editButton = new JButton();
    private final JButton deleteButton = new JButton();
    private final JButton refreshButton = new JButton();
    private final JButton clearFiltersButton = new JButton();
    private final JLabel userLabel = new JLabel();
    private final JLabel statusLabel = new JLabel();
    private final JLabel commandLabel = new JLabel();
    private final JLabel argumentLabel = new JLabel();
    private final JLabel filterColumnLabel = new JLabel();
    private final JLabel filterTextLabel = new JLabel();
    private final JComboBox<Integer> filterColumnBox = new JComboBox<Integer>();
    private final JTextField filterTextField = new JTextField(18);
    private final JComboBox<Locale> localeBox = new JComboBox<Locale>();
    private final JTabbedPane tabs = new JTabbedPane();
    private final JTextArea hintArea = new JTextArea();
    private final Timer refreshTimer;
    private final AtomicBoolean refreshRunning = new AtomicBoolean(false);
    private Dragon selectedDragon;

    public MainFrame(CommandGateway gateway, LocaleManager localeManager) {
        this.gateway = gateway;
        this.localeManager = localeManager;
        this.localeManager.addListener(this);
        this.tableModel = new DragonTableModel(localeManager);
        this.table = new JTable(tableModel);
        this.canvas = new DragonCanvas(localeManager, new DragonCanvas.SelectionListener() {
            @Override
            public void dragonSelected(Dragon dragon, int clickCount) {
                selectDragonFromCanvas(dragon, clickCount);
            }
        });
        buildUi();
        updateTexts();
        refreshTimer = new Timer(3000, event -> refreshCollection(false));
        refreshTimer.start();
        refreshCollection(true);
    }

    @Override
    public void localeChanged(Locale newLocale) {
        updateTexts();
    }

    private void buildUi() {
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 720));
        setLayout(new BorderLayout());
        setLocationByPlatform(true);

        add(buildTopBar(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        add(buildBottom(), BorderLayout.SOUTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(false);
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                selectedDragon = tableModel.getDragonAt(table.getSelectedRow());
                canvas.setSelectedDragon(selectedDragon);
            }
        });
        table.getTableHeader().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                int column = table.columnAtPoint(event.getPoint());
                tableModel.toggleSort(column);
                appendLog(tableModel.getSortDescription());
            }
        });

        for (String command : COMMANDS) {
            commandBox.addItem(command);
        }
        executeButton.addActionListener(event -> executeSelectedCommand());
        addButton.addActionListener(event -> addDragon());
        editButton.addActionListener(event -> editSelectedDragon());
        deleteButton.addActionListener(event -> deleteSelectedDragon());
        refreshButton.addActionListener(event -> refreshCollection(true));
        clearFiltersButton.addActionListener(event -> {
            filterTextField.setText("");
            tableModel.clearFilters();
        });
        filterTextField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                applyFilter();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                applyFilter();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                applyFilter();
            }
        });
        filterColumnBox.addActionListener(event -> applyFilter());

        DefaultComboBoxModel<Locale> localeModel = new DefaultComboBoxModel<Locale>();
        for (Locale locale : localeManager.getSupportedLocales()) {
            localeModel.addElement(locale);
        }
        localeBox.setModel(localeModel);
        localeBox.setRenderer((list, value, index, selected, focus) -> new JLabel(GuiMessages.localeTitle(value)));
        localeBox.setSelectedItem(localeManager.getLocale());
        localeBox.addActionListener(event -> localeManager.setLocale((Locale) localeBox.getSelectedItem()));
    }

    private JToolBar buildTopBar() {
        JToolBar top = new JToolBar();
        top.setFloatable(false);
        top.add(userLabel);
        top.addSeparator();
        top.add(new JLabel("  "));
        top.add(localeBox);
        top.addSeparator();
        top.add(refreshButton);
        return top;
    }

    private JSplitPane buildCenter() {
        JPanel left = new JPanel(new BorderLayout(8, 8));
        left.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 4));
        left.add(buildCommandPanel(), BorderLayout.NORTH);

        JPanel helpPanel = new JPanel(new BorderLayout());
        helpPanel.setBorder(BorderFactory.createEmptyBorder(8, 4, 4, 4));
        hintArea.setEditable(false);
        hintArea.setLineWrap(true);
        hintArea.setWrapStyleWord(true);
        hintArea.setOpaque(false);
        helpPanel.add(hintArea, BorderLayout.NORTH);
        left.add(helpPanel, BorderLayout.CENTER);

        tabs.addTab("", buildTablePanel());
        tabs.addTab("", canvas);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, tabs);
        split.setResizeWeight(0.24);
        return split;
    }

    private JPanel buildCommandPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder(""));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.gridy = 0;
        c.gridx = 0;
        c.anchor = GridBagConstraints.WEST;
        panel.add(commandLabel, c);
        c.gridx = 1;
        panel.add(commandBox, c);
        c.gridx = 2;
        panel.add(argumentLabel, c);
        c.gridx = 3;
        c.weightx = 1.0;
        c.fill = GridBagConstraints.HORIZONTAL;
        panel.add(argumentField, c);
        c.gridx = 4;
        c.weightx = 0.0;
        c.fill = GridBagConstraints.NONE;
        panel.add(executeButton, c);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(deleteButton);
        c.gridy = 1;
        c.gridx = 0;
        c.gridwidth = 5;
        c.fill = GridBagConstraints.HORIZONTAL;
        panel.add(buttons, c);
        return panel;
    }

    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.add(filterColumnLabel);
        filterPanel.add(filterColumnBox);
        filterPanel.add(filterTextLabel);
        filterPanel.add(filterTextField);
        filterPanel.add(clearFiltersButton);
        panel.add(filterPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildBottom() {
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        logArea.setEditable(false);
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);
        panel.add(new JScrollPane(logArea), BorderLayout.CENTER);
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
        statusPanel.add(statusLabel, BorderLayout.WEST);
        panel.add(statusPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void updateTexts() {
        setTitle(localeManager.text("app.title"));
        userLabel.setText(localeManager.text("current.user") + ": " + gateway.getLogin());
        commandLabel.setText(localeManager.text("command"));
        argumentLabel.setText(localeManager.text("argument"));
        executeButton.setText(localeManager.text("execute"));
        addButton.setText(localeManager.text("add"));
        editButton.setText(localeManager.text("edit"));
        deleteButton.setText(localeManager.text("delete"));
        refreshButton.setText(localeManager.text("refresh"));
        clearFiltersButton.setText(localeManager.text("clear.filters"));
        filterColumnLabel.setText(localeManager.text("filter.column"));
        filterTextLabel.setText(localeManager.text("filter.text"));
        tabs.setTitleAt(0, localeManager.text("tab.table"));
        tabs.setTitleAt(1, localeManager.text("tab.map"));
        statusLabel.setText(localeManager.text("status.ready"));
        hintArea.setText(localeManager.text("visual.hint"));
        rebuildFilterColumns();
        repaint();
    }

    private void rebuildFilterColumns() {
        Object selected = filterColumnBox.getSelectedItem();
        int selectedIndex = selected instanceof Integer ? (Integer) selected : 0;
        filterColumnBox.removeAllItems();
        for (int i = 0; i < tableModel.getColumnCount(); i++) {
            filterColumnBox.addItem(i);
        }
        filterColumnBox.setRenderer((list, value, index, selectedCell, focus) ->
                new JLabel(value == null ? "" : tableModel.getColumnName((Integer) value)));
        if (selectedIndex >= 0 && selectedIndex < tableModel.getColumnCount()) {
            filterColumnBox.setSelectedItem(selectedIndex);
        }
    }

    private void applyFilter() {
        Integer column = (Integer) filterColumnBox.getSelectedItem();
        if (column != null) {
            tableModel.setFilter(column, filterTextField.getText());
        }
    }

    private void refreshCollection(final boolean manual) {
        if (!refreshRunning.compareAndSet(false, true)) {
            return;
        }
        if (manual) {
            statusLabel.setText(localeManager.text("status.loading"));
        }
        new SwingWorker<CommandResponse, Void>() {
            @Override
            protected CommandResponse doInBackground() throws IOException {
                return gateway.send("show", null, null);
            }

            @Override
            protected void done() {
                refreshRunning.set(false);
                try {
                    CommandResponse response = get();
                    if (response.isSuccess()) {
                        updateCollection(response.getCollection());
                        if (manual) {
                            appendResponse(response);
                        }
                    } else if (manual) {
                        appendResponse(response);
                    }
                } catch (Exception e) {
                    if (manual) {
                        appendLog(localeManager.text("status.error") + ": " + e.getMessage());
                    }
                } finally {
                    statusLabel.setText(localeManager.text("status.ready"));
                }
            }
        }.execute();
    }

    private void executeSelectedCommand() {
        String command = (String) commandBox.getSelectedItem();
        if (command == null) {
            return;
        }
        String argument = argumentField.getText() == null ? null : argumentField.getText().trim();
        if (argument != null && argument.isEmpty()) {
            argument = null;
        }
        if ("exit".equals(command)) {
            dispose();
            return;
        }
        if ("add".equals(command)) {
            addDragon();
            return;
        }
        if ("update".equals(command)) {
            editSelectedDragon(argument);
            return;
        }
        if ("remove_by_id".equals(command)) {
            deleteByArgumentOrSelection(argument);
            return;
        }
        if ("clear".equals(command)) {
            int result = JOptionPane.showConfirmDialog(this, localeManager.text("message.confirm.clear"),
                    localeManager.text("message.info"), JOptionPane.YES_NO_OPTION);
            if (result != JOptionPane.YES_OPTION) {
                return;
            }
        }
        Dragon dragon = null;
        if (COMMANDS_WITH_DRAGON.contains(command)) {
            dragon = DragonDialog.showDialog(this, localeManager, null, false);
            if (dragon == null) {
                return;
            }
        }
        runCommand(command, argument, dragon, shouldRefreshAfter(command));
    }

    private void addDragon() {
        Dragon dragon = DragonDialog.showDialog(this, localeManager, null, false);
        if (dragon != null) {
            runCommand("add", null, dragon, true);
        }
    }

    private void editSelectedDragon() {
        editSelectedDragon(null);
    }

    private void editSelectedDragon(String explicitId) {
        Dragon source = selectedDragon;
        if (source == null && explicitId == null) {
            showInfo(localeManager.text("message.select.object"));
            return;
        }
        if (source != null && !isOwner(source)) {
            showInfo(localeManager.text("message.only.owner"));
            return;
        }
        String id = explicitId;
        if ((id == null || id.isEmpty()) && source != null && source.getId() != null) {
            id = String.valueOf(source.getId());
        }
        Dragon dragon = DragonDialog.showDialog(this, localeManager, source, true);
        if (dragon != null) {
            runCommand("update", id, dragon, true);
        }
    }

    private void deleteSelectedDragon() {
        deleteByArgumentOrSelection(null);
    }

    private void deleteByArgumentOrSelection(String explicitId) {
        String id = explicitId;
        if ((id == null || id.isEmpty()) && selectedDragon != null && selectedDragon.getId() != null) {
            if (!isOwner(selectedDragon)) {
                showInfo(localeManager.text("message.only.owner"));
                return;
            }
            id = String.valueOf(selectedDragon.getId());
        }
        if (id == null || id.isEmpty()) {
            showInfo(localeManager.text("message.select.object"));
            return;
        }
        int result = JOptionPane.showConfirmDialog(this, localeManager.text("message.confirm.delete"),
                localeManager.text("message.info"), JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION) {
            runCommand("remove_by_id", id, null, true);
        }
    }

    private void runCommand(final String command, final String argument, final Dragon dragon, final boolean refreshAfter) {
        statusLabel.setText(localeManager.text("status.command"));
        executeButton.setEnabled(false);
        new SwingWorker<CommandResponse, Void>() {
            @Override
            protected CommandResponse doInBackground() throws IOException {
                return gateway.send(command, argument, dragon);
            }

            @Override
            protected void done() {
                executeButton.setEnabled(true);
                try {
                    CommandResponse response = get();
                    appendResponse(response);
                    if ("show".equals(command) && response.isSuccess()) {
                        updateCollection(response.getCollection());
                    }
                    if (response.shouldExecuteScript()) {
                        executeScript(response.getScriptFile());
                    }
                    if (refreshAfter) {
                        refreshCollection(false);
                    }
                } catch (Exception e) {
                    appendLog(localeManager.text("status.error") + ": " + e.getMessage());
                } finally {
                    statusLabel.setText(localeManager.text("status.ready"));
                }
            }
        }.execute();
    }

    private boolean shouldRefreshAfter(String command) {
        return "add".equals(command)
                || "update".equals(command)
                || "remove_by_id".equals(command)
                || "clear".equals(command)
                || "add_if_min".equals(command)
                || "remove_greater".equals(command);
    }

    private void executeScript(final String scriptFile) {
        statusLabel.setText(localeManager.text("status.command"));
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                return runScript(scriptFile, new HashSet<String>());
            }

            @Override
            protected void done() {
                try {
                    appendLog(get());
                    appendLog(localeManager.text("message.script.done"));
                } catch (Exception e) {
                    appendLog(localeManager.text("status.error") + ": " + e.getMessage());
                } finally {
                    refreshCollection(false);
                    statusLabel.setText(localeManager.text("status.ready"));
                }
            }
        }.execute();
    }

    private String runScript(String rawPath, Set<String> activeScripts) throws IOException {
        File file = new File(rawPath);
        if (!file.exists()) {
            return "Ошибка: файл не существует: " + rawPath;
        }
        String canonicalPath = file.getCanonicalPath();
        if (activeScripts.contains(canonicalPath)) {
            return "Ай-ай-ай, рекурсия: " + canonicalPath;
        }
        activeScripts.add(canonicalPath);
        StringBuilder output = new StringBuilder();
        Reader commandReader = new Reader();
        InputSource inputSource = new InputSource(canonicalPath,
                new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)), false);
        try {
            String line;
            while ((line = inputSource.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                try {
                    CommandParams params = commandReader.getParams(line);
                    if ("exit".equals(params.getCommandName())) {
                        output.append("exit\n");
                        break;
                    }
                    if (COMMANDS_WITH_DRAGON.contains(params.getCommandName()) && !params.hasDragon()) {
                        params = params.toBuilder().dragon(DragonCreature.createDragon(inputSource)).build();
                    }
                    CommandResponse response = gateway.send(params);
                    output.append("> ").append(line).append('\n');
                    appendResponseText(output, response);
                    if (response.shouldExecuteScript()) {
                        output.append(runScript(response.getScriptFile(), activeScripts));
                    }
                } catch (InvalidInputException e) {
                    output.append("> ").append(line).append('\n').append(e.getMessage()).append('\n');
                }
            }
        } finally {
            activeScripts.remove(canonicalPath);
            inputSource.close();
        }
        return output.toString();
    }

    private void updateCollection(List<Dragon> dragons) {
        Long selectedId = selectedDragon == null ? null : selectedDragon.getId();
        tableModel.setDragons(dragons);
        canvas.setDragons(tableModel.getAllDragons());
        selectedDragon = findById(selectedId);
        canvas.setSelectedDragon(selectedDragon);
    }

    private Dragon findById(Long id) {
        if (id == null) {
            return null;
        }
        return tableModel.getAllDragons().stream()
                .filter(dragon -> id.equals(dragon.getId()))
                .findFirst()
                .orElse(null);
    }

    private void selectDragonFromCanvas(Dragon dragon, int clickCount) {
        selectedDragon = dragon;
        canvas.setSelectedDragon(dragon);
        for (int row = 0; row < tableModel.getRowCount(); row++) {
            Dragon tableDragon = tableModel.getDragonAt(row);
            if (tableDragon != null && dragon != null && dragon.getId().equals(tableDragon.getId())) {
                table.getSelectionModel().setSelectionInterval(row, row);
                table.scrollRectToVisible(table.getCellRect(row, 0, true));
                break;
            }
        }
        showInfo(DragonFormatter.dragonInfo(dragon, localeManager));
        if (clickCount >= 2) {
            SwingUtilities.invokeLater(this::editSelectedDragon);
        }
    }

    private boolean isOwner(Dragon dragon) {
        return dragon != null && gateway.getLogin() != null && gateway.getLogin().equals(dragon.getOwnerLogin());
    }

    private void appendResponse(CommandResponse response) {
        StringBuilder builder = new StringBuilder();
        appendResponseText(builder, response);
        appendLog(builder.toString());
    }

    private void appendResponseText(StringBuilder builder, CommandResponse response) {
        if (response == null) {
            return;
        }
        if (response.hasMessage()) {
            builder.append(response.getMessage()).append('\n');
        }
        if (response.hasCollection()) {
            for (Dragon dragon : response.getCollection()) {
                builder.append(DragonFormatter.dragonInfo(dragon, localeManager)).append('\n');
            }
        }
        if (!response.isSuccess() && !response.hasMessage()) {
            builder.append(localeManager.text("status.error")).append('\n');
        }
    }

    private void appendLog(String text) {
        if (text == null || text.trim().isEmpty()) {
            return;
        }
        logArea.append(text);
        if (!text.endsWith("\n")) {
            logArea.append("\n");
        }
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    private void showInfo(String text) {
        JOptionPane.showMessageDialog(this, text, localeManager.text("message.info"), JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public void dispose() {
        if (refreshTimer != null) {
            refreshTimer.stop();
        }
        localeManager.removeListener(this);
        gateway.close();
        super.dispose();
    }
}
