package test.lab.client.gui;

import main_classes.Dragon;
import main_classes.Person;

import java.text.NumberFormat;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Locale;

public final class DragonFormatter {
    private DragonFormatter() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static String number(Number number, Locale locale) {
        if (number == null) {
            return "";
        }
        return NumberFormat.getNumberInstance(locale).format(number);
    }

    public static String dateTime(ZonedDateTime dateTime, Locale locale) {
        if (dateTime == null) {
            return "";
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM).withLocale(locale);
        return formatter.format(dateTime);
    }

    public static String dragonInfo(Dragon dragon, LocaleManager localeManager) {
        if (dragon == null) {
            return "";
        }
        Locale locale = localeManager.getLocale();
        StringBuilder text = new StringBuilder();
        append(text, localeManager.text("table.id"), dragon.getId() == null ? "" : number(dragon.getId(), locale));
        append(text, localeManager.text("table.owner"), safe(dragon.getOwnerLogin()));
        append(text, localeManager.text("table.name"), safe(dragon.getName()));
        if (dragon.getCoordinates() != null) {
            append(text, localeManager.text("table.x"), number(dragon.getCoordinates().getX(), locale));
            append(text, localeManager.text("table.y"), number(dragon.getCoordinates().getY(), locale));
        }
        append(text, localeManager.text("table.creationDate"), dateTime(dragon.getCreationDate(), locale));
        append(text, localeManager.text("table.age"), number(dragon.getAge(), locale));
        append(text, localeManager.text("table.description"), safe(dragon.getDescription()));
        append(text, localeManager.text("table.weight"), number(dragon.getWeight(), locale));
        append(text, localeManager.text("table.character"), dragon.getCharacter() == null ? "" : dragon.getCharacter().name());
        Person killer = dragon.getKiller();
        if (killer != null) {
            append(text, localeManager.text("table.killerName"), safe(killer.getName()));
            append(text, localeManager.text("table.killerHeight"), number(killer.getHeight(), locale));
            append(text, localeManager.text("table.killerEyeColor"), killer.getEyeColor() == null ? "" : killer.getEyeColor().name());
        }
        return text.toString();
    }

    private static void append(StringBuilder text, String label, String value) {
        text.append(label).append(": ").append(value == null ? "" : value).append('\n');
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }
}
