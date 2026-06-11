package test.lab.client.gui;

import main_classes.Color;
import main_classes.Coordinates;
import main_classes.Dragon;
import main_classes.DragonCharacter;
import main_classes.Person;

import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JButton;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.text.NumberFormat;
import java.text.ParseException;
import java.util.Locale;

public class DragonDialog extends JDialog {
    private final LocaleManager localeManager;
    private final JTextField nameField = new JTextField(24);
    private final JTextField xField = new JTextField(12);
    private final JTextField yField = new JTextField(12);
    private final JTextField ageField = new JTextField(12);
    private final JTextArea descriptionArea = new JTextArea(4, 24);
    private final JTextField weightField = new JTextField(12);
    private final JComboBox<DragonCharacter> characterBox = new JComboBox<DragonCharacter>(DragonCharacter.values());
    private final JCheckBox killerCheck = new JCheckBox();
    private final JTextField killerNameField = new JTextField(24);
    private final JTextField killerHeightField = new JTextField(12);
    private final JComboBox<Object> eyeColorBox = new JComboBox<Object>();
    private Dragon result;

    private DragonDialog(JFrame owner, LocaleManager localeManager, Dragon source, boolean editMode) {
        super(owner, localeManager.text(editMode ? "dialog.edit.title" : "dialog.add.title"), true);
        this.localeManager = localeManager;
        buildUi();
        fill(source);
        pack();
        setLocationRelativeTo(owner);
    }

    public static Dragon showDialog(JFrame owner, LocaleManager localeManager, Dragon source, boolean editMode) {
        DragonDialog dialog = new DragonDialog(owner, localeManager, source, editMode);
        dialog.setVisible(true);
        return dialog.result;
    }

    private void buildUi() {
        setLayout(new BorderLayout(10, 10));
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        int row = 0;
        addRow(form, row++, "field.name", nameField);
        addRow(form, row++, "field.x", xField);
        addRow(form, row++, "field.y", yField);
        addRow(form, row++, "field.age", ageField);
        addRow(form, row++, "field.description", new JScrollPane(descriptionArea));
        addRow(form, row++, "field.weight", weightField);
        addRow(form, row++, "field.character", characterBox);
        killerCheck.setText(localeManager.text("field.killer"));
        addRow(form, row++, "field.killer", killerCheck);
        addRow(form, row++, "field.killerName", killerNameField);
        addRow(form, row++, "field.killerHeight", killerHeightField);
        eyeColorBox.addItem(null);
        for (Color color : Color.values()) {
            eyeColorBox.addItem(color);
        }
        addRow(form, row, "field.eyeColor", eyeColorBox);
        add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        JButton ok = new JButton(localeManager.text("button.ok"));
        JButton cancel = new JButton(localeManager.text("button.cancel"));
        ok.addActionListener(event -> save());
        cancel.addActionListener(event -> dispose());
        buttons.add(ok);
        buttons.add(cancel);
        add(buttons, BorderLayout.SOUTH);

        killerCheck.addActionListener(event -> updateKillerState());
        updateKillerState();
    }

    private void addRow(JPanel form, int row, String labelKey, java.awt.Component component) {
        GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = 0;
        labelConstraints.gridy = row;
        labelConstraints.anchor = GridBagConstraints.WEST;
        labelConstraints.insets = new Insets(4, 4, 4, 8);
        form.add(new JLabel(localeManager.text(labelKey)), labelConstraints);

        GridBagConstraints fieldConstraints = new GridBagConstraints();
        fieldConstraints.gridx = 1;
        fieldConstraints.gridy = row;
        fieldConstraints.weightx = 1.0;
        fieldConstraints.fill = GridBagConstraints.HORIZONTAL;
        fieldConstraints.insets = new Insets(4, 4, 4, 4);
        form.add(component, fieldConstraints);
    }

    private void fill(Dragon source) {
        Locale locale = localeManager.getLocale();
        if (source == null) {
            if (characterBox.getItemCount() > 0) {
                characterBox.setSelectedIndex(0);
            }
            return;
        }
        nameField.setText(source.getName());
        if (source.getCoordinates() != null) {
            xField.setText(DragonFormatter.number(source.getCoordinates().getX(), locale));
            yField.setText(DragonFormatter.number(source.getCoordinates().getY(), locale));
        }
        ageField.setText(DragonFormatter.number(source.getAge(), locale));
        descriptionArea.setText(source.getDescription() == null ? "" : source.getDescription());
        weightField.setText(DragonFormatter.number(source.getWeight(), locale));
        characterBox.setSelectedItem(source.getCharacter());
        Person killer = source.getKiller();
        killerCheck.setSelected(killer != null);
        if (killer != null) {
            killerNameField.setText(killer.getName());
            killerHeightField.setText(DragonFormatter.number(killer.getHeight(), locale));
            eyeColorBox.setSelectedItem(killer.getEyeColor());
        }
        updateKillerState();
    }

    private void updateKillerState() {
        boolean enabled = killerCheck.isSelected();
        killerNameField.setEnabled(enabled);
        killerHeightField.setEnabled(enabled);
        eyeColorBox.setEnabled(enabled);
    }

    private void save() {
        try {
            String name = required(nameField.getText(), "validation.name");
            double x = parseDouble(xField.getText(), "validation.x");
            if (x > 155.0) {
                throw new IllegalArgumentException(localeManager.text("validation.x"));
            }
            int y = parseInt(yField.getText(), "validation.y");
            int age = parsePositiveInt(ageField.getText(), "validation.age");
            long weight = parsePositiveLong(weightField.getText(), "validation.weight");
            DragonCharacter character = (DragonCharacter) characterBox.getSelectedItem();
            if (character == null) {
                throw new IllegalArgumentException(localeManager.text("validation.character"));
            }
            Person killer = null;
            if (killerCheck.isSelected()) {
                String killerName = required(killerNameField.getText(), "validation.killerName");
                int killerHeight = parsePositiveInt(killerHeightField.getText(), "validation.killerHeight");
                killer = Person.builder()
                        .name(killerName)
                        .height(killerHeight)
                        .eyeColor((Color) eyeColorBox.getSelectedItem())
                        .build();
            }
            String description = descriptionArea.getText() == null || descriptionArea.getText().trim().isEmpty()
                    ? null : descriptionArea.getText();
            result = Dragon.builder()
                    .name(name)
                    .coordinates(Coordinates.builder().x(x).y(y).build())
                    .age(age)
                    .description(description)
                    .weight(weight)
                    .character(character)
                    .killer(killer)
                    .build();
            dispose();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), localeManager.text("message.error"), JOptionPane.ERROR_MESSAGE);
        }
    }

    private String required(String text, String errorKey) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException(localeManager.text(errorKey));
        }
        return text.trim();
    }

    private int parseInt(String text, String errorKey) {
        try {
            Number number = parseNumber(text);
            return number.intValue();
        } catch (ParseException e) {
            throw new IllegalArgumentException(localeManager.text(errorKey));
        }
    }

    private int parsePositiveInt(String text, String errorKey) {
        int value = parseInt(text, errorKey);
        if (value <= 0) {
            throw new IllegalArgumentException(localeManager.text(errorKey));
        }
        return value;
    }

    private long parsePositiveLong(String text, String errorKey) {
        try {
            Number number = parseNumber(text);
            long value = number.longValue();
            if (value <= 0) {
                throw new IllegalArgumentException(localeManager.text(errorKey));
            }
            return value;
        } catch (ParseException e) {
            throw new IllegalArgumentException(localeManager.text(errorKey));
        }
    }

    private double parseDouble(String text, String errorKey) {
        try {
            return parseNumber(text).doubleValue();
        } catch (ParseException e) {
            throw new IllegalArgumentException(localeManager.text(errorKey));
        }
    }

    private Number parseNumber(String text) throws ParseException {
        if (text == null || text.trim().isEmpty()) {
            throw new ParseException("empty", 0);
        }
        NumberFormat format = NumberFormat.getNumberInstance(localeManager.getLocale());
        format.setParseIntegerOnly(false);
        return format.parse(text.trim());
    }
}
