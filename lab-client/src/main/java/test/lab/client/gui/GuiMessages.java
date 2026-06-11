package test.lab.client.gui;

import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public final class GuiMessages {
    private static final String FALLBACK = "en-ZA";
    private static final Map<String, Map<String, String>> VALUES = buildValues();

    private GuiMessages() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static String get(Locale locale, String key) {
        String localeKey = locale == null ? FALLBACK : locale.toLanguageTag();
        Map<String, String> bundle = VALUES.get(localeKey);
        if (bundle != null && bundle.containsKey(key)) {
            return bundle.get(key);
        }
        Map<String, String> fallback = VALUES.get(FALLBACK);
        String value = fallback == null ? null : fallback.get(key);
        return value == null ? key : value;
    }

    public static String localeTitle(Locale locale) {
        String key = locale == null ? FALLBACK : locale.toLanguageTag();
        if ("ru-RU".equals(key)) {
            return "Русский";
        }
        if ("no-NO".equals(key)) {
            return "Norsk";
        }
        if ("el-GR".equals(key)) {
            return "Ελληνικά";
        }
        return "English (South Africa)";
    }

    private static Map<String, Map<String, String>> buildValues() {
        Map<String, Map<String, String>> values = new HashMap<String, Map<String, String>>();
        values.put("ru-RU", bundleRu());
        values.put("no-NO", bundleNo());
        values.put("el-GR", bundleEl());
        values.put("en-ZA", bundleEnZa());
        return Collections.unmodifiableMap(values);
    }

    private static Map<String, String> commonEnglish() {
        Map<String, String> m = new HashMap<String, String>();
        m.put("app.title", "Dragon collection client");
        m.put("login.title", "Sign in or register");
        m.put("login.login", "Login");
        m.put("login.password", "Password");
        m.put("login.signIn", "Sign in");
        m.put("login.register", "Register");
        m.put("login.language", "Language");
        m.put("login.failed", "Authorisation failed");
        m.put("current.user", "Current user");
        m.put("language", "Language");
        m.put("tab.table", "Table");
        m.put("tab.map", "Visualisation");
        m.put("commands", "Commands");
        m.put("command", "Command");
        m.put("argument", "Argument");
        m.put("execute", "Execute");
        m.put("refresh", "Refresh");
        m.put("add", "Add");
        m.put("edit", "Edit");
        m.put("delete", "Delete");
        m.put("clear.filters", "Clear filters");
        m.put("filter.column", "Filter column");
        m.put("filter.text", "Filter text");
        m.put("status.ready", "Ready");
        m.put("status.loading", "Loading...");
        m.put("status.command", "Sending command...");
        m.put("status.error", "Error");
        m.put("message.select.object", "Select an object first.");
        m.put("message.only.owner", "You can edit or delete only your own objects.");
        m.put("message.confirm.delete", "Delete selected object?");
        m.put("message.confirm.clear", "Clear all of your objects?");
        m.put("message.info", "Information");
        m.put("message.error", "Error");
        m.put("message.script.done", "Script finished.");
        m.put("table.id", "ID");
        m.put("table.owner", "Owner");
        m.put("table.name", "Name");
        m.put("table.x", "X");
        m.put("table.y", "Y");
        m.put("table.creationDate", "Created");
        m.put("table.age", "Age");
        m.put("table.description", "Description");
        m.put("table.weight", "Weight");
        m.put("table.character", "Character");
        m.put("table.killerName", "Killer name");
        m.put("table.killerHeight", "Killer height");
        m.put("table.killerEyeColor", "Killer eye colour");
        m.put("dialog.add.title", "Add dragon");
        m.put("dialog.edit.title", "Edit dragon");
        m.put("field.name", "Name");
        m.put("field.x", "Coordinate X (<= 155)");
        m.put("field.y", "Coordinate Y");
        m.put("field.age", "Age (> 0)");
        m.put("field.description", "Description");
        m.put("field.weight", "Weight (> 0)");
        m.put("field.character", "Character");
        m.put("field.killer", "Has killer");
        m.put("field.killerName", "Killer name");
        m.put("field.killerHeight", "Killer height (> 0)");
        m.put("field.eyeColor", "Eye colour");
        m.put("button.ok", "OK");
        m.put("button.cancel", "Cancel");
        m.put("validation.name", "Name must not be empty.");
        m.put("validation.x", "X must be a number not greater than 155.");
        m.put("validation.y", "Y must be an integer.");
        m.put("validation.age", "Age must be a positive integer.");
        m.put("validation.weight", "Weight must be a positive integer.");
        m.put("validation.character", "Choose character.");
        m.put("validation.killerName", "Killer name must not be empty.");
        m.put("validation.killerHeight", "Killer height must be a positive integer.");
        m.put("visual.hint", "Click a dragon to see details. Double click or use Edit to modify your own dragon.");
        m.put("visual.empty", "Collection is empty");
        m.put("sort.asc", "ascending");
        m.put("sort.desc", "descending");
        return m;
    }

    private static Map<String, String> bundleEnZa() {
        return Collections.unmodifiableMap(commonEnglish());
    }

    private static Map<String, String> bundleRu() {
        Map<String, String> m = commonEnglish();
        m.put("app.title", "Клиент коллекции драконов");
        m.put("login.title", "Вход или регистрация");
        m.put("login.login", "Логин");
        m.put("login.password", "Пароль");
        m.put("login.signIn", "Войти");
        m.put("login.register", "Зарегистрироваться");
        m.put("login.language", "Язык");
        m.put("login.failed", "Авторизация не выполнена");
        m.put("current.user", "Текущий пользователь");
        m.put("language", "Язык");
        m.put("tab.table", "Таблица");
        m.put("tab.map", "Визуализация");
        m.put("commands", "Команды");
        m.put("command", "Команда");
        m.put("argument", "Аргумент");
        m.put("execute", "Выполнить");
        m.put("refresh", "Обновить");
        m.put("add", "Добавить");
        m.put("edit", "Редактировать");
        m.put("delete", "Удалить");
        m.put("clear.filters", "Сбросить фильтры");
        m.put("filter.column", "Колонка фильтра");
        m.put("filter.text", "Текст фильтра");
        m.put("status.ready", "Готово");
        m.put("status.loading", "Загрузка...");
        m.put("status.command", "Отправка команды...");
        m.put("status.error", "Ошибка");
        m.put("message.select.object", "Сначала выберите объект.");
        m.put("message.only.owner", "Редактировать и удалять можно только свои объекты.");
        m.put("message.confirm.delete", "Удалить выбранный объект?");
        m.put("message.confirm.clear", "Удалить все ваши объекты?");
        m.put("message.info", "Информация");
        m.put("message.error", "Ошибка");
        m.put("message.script.done", "Скрипт завершён.");
        m.put("table.id", "ID");
        m.put("table.owner", "Владелец");
        m.put("table.name", "Имя");
        m.put("table.x", "X");
        m.put("table.y", "Y");
        m.put("table.creationDate", "Дата создания");
        m.put("table.age", "Возраст");
        m.put("table.description", "Описание");
        m.put("table.weight", "Вес");
        m.put("table.character", "Характер");
        m.put("table.killerName", "Имя убийцы");
        m.put("table.killerHeight", "Рост убийцы");
        m.put("table.killerEyeColor", "Цвет глаз убийцы");
        m.put("dialog.add.title", "Добавить дракона");
        m.put("dialog.edit.title", "Редактировать дракона");
        m.put("field.name", "Имя");
        m.put("field.x", "Координата X (<= 155)");
        m.put("field.y", "Координата Y");
        m.put("field.age", "Возраст (> 0)");
        m.put("field.description", "Описание");
        m.put("field.weight", "Вес (> 0)");
        m.put("field.character", "Характер");
        m.put("field.killer", "Есть убийца");
        m.put("field.killerName", "Имя убийцы");
        m.put("field.killerHeight", "Рост убийцы (> 0)");
        m.put("field.eyeColor", "Цвет глаз");
        m.put("button.ok", "OK");
        m.put("button.cancel", "Отмена");
        m.put("validation.name", "Имя не должно быть пустым.");
        m.put("validation.x", "X должен быть числом не больше 155.");
        m.put("validation.y", "Y должен быть целым числом.");
        m.put("validation.age", "Возраст должен быть положительным целым числом.");
        m.put("validation.weight", "Вес должен быть положительным целым числом.");
        m.put("validation.character", "Выберите характер.");
        m.put("validation.killerName", "Имя убийцы не должно быть пустым.");
        m.put("validation.killerHeight", "Рост убийцы должен быть положительным целым числом.");
        m.put("visual.hint", "Нажмите на дракона для информации. Двойной щелчок или кнопка редактирует ваш объект.");
        m.put("visual.empty", "Коллекция пуста");
        m.put("sort.asc", "по возрастанию");
        m.put("sort.desc", "по убыванию");
        return Collections.unmodifiableMap(m);
    }

    private static Map<String, String> bundleNo() {
        Map<String, String> m = commonEnglish();
        m.put("app.title", "Klient for dragesamling");
        m.put("login.title", "Logg inn eller registrer");
        m.put("login.login", "Brukernavn");
        m.put("login.password", "Passord");
        m.put("login.signIn", "Logg inn");
        m.put("login.register", "Registrer");
        m.put("login.language", "Språk");
        m.put("login.failed", "Autorisasjon mislyktes");
        m.put("current.user", "Gjeldende bruker");
        m.put("language", "Språk");
        m.put("tab.table", "Tabell");
        m.put("tab.map", "Visualisering");
        m.put("commands", "Kommandoer");
        m.put("command", "Kommando");
        m.put("argument", "Argument");
        m.put("execute", "Kjør");
        m.put("refresh", "Oppdater");
        m.put("add", "Legg til");
        m.put("edit", "Rediger");
        m.put("delete", "Slett");
        m.put("clear.filters", "Nullstill filtre");
        m.put("filter.column", "Filterkolonne");
        m.put("filter.text", "Filtertekst");
        m.put("status.ready", "Klar");
        m.put("status.loading", "Laster...");
        m.put("status.command", "Sender kommando...");
        m.put("status.error", "Feil");
        m.put("message.select.object", "Velg et objekt først.");
        m.put("message.only.owner", "Du kan bare redigere eller slette dine egne objekter.");
        m.put("message.confirm.delete", "Slette valgt objekt?");
        m.put("message.confirm.clear", "Slette alle dine objekter?");
        m.put("message.info", "Informasjon");
        m.put("message.error", "Feil");
        m.put("message.script.done", "Skriptet er ferdig.");
        m.put("table.owner", "Eier");
        m.put("table.name", "Navn");
        m.put("table.creationDate", "Opprettet");
        m.put("table.age", "Alder");
        m.put("table.description", "Beskrivelse");
        m.put("table.weight", "Vekt");
        m.put("table.character", "Karakter");
        m.put("table.killerName", "Drepernavn");
        m.put("table.killerHeight", "Dreperhøyde");
        m.put("table.killerEyeColor", "Dreperens øyefarge");
        m.put("dialog.add.title", "Legg til drage");
        m.put("dialog.edit.title", "Rediger drage");
        m.put("field.name", "Navn");
        m.put("field.x", "Koordinat X (<= 155)");
        m.put("field.y", "Koordinat Y");
        m.put("field.age", "Alder (> 0)");
        m.put("field.description", "Beskrivelse");
        m.put("field.weight", "Vekt (> 0)");
        m.put("field.character", "Karakter");
        m.put("field.killer", "Har dreper");
        m.put("field.killerName", "Drepernavn");
        m.put("field.killerHeight", "Dreperhøyde (> 0)");
        m.put("field.eyeColor", "Øyefarge");
        m.put("button.cancel", "Avbryt");
        m.put("validation.name", "Navnet kan ikke være tomt.");
        m.put("validation.x", "X må være et tall som ikke er større enn 155.");
        m.put("validation.y", "Y må være et heltall.");
        m.put("validation.age", "Alder må være et positivt heltall.");
        m.put("validation.weight", "Vekt må være et positivt heltall.");
        m.put("validation.character", "Velg karakter.");
        m.put("validation.killerName", "Drepernavn kan ikke være tomt.");
        m.put("validation.killerHeight", "Dreperhøyde må være et positivt heltall.");
        m.put("visual.hint", "Klikk på en drage for detaljer. Dobbeltklikk eller bruk Rediger for egne objekter.");
        m.put("visual.empty", "Samlingen er tom");
        m.put("sort.asc", "stigende");
        m.put("sort.desc", "synkende");
        return Collections.unmodifiableMap(m);
    }

    private static Map<String, String> bundleEl() {
        Map<String, String> m = commonEnglish();
        m.put("app.title", "Πελάτης συλλογής δράκων");
        m.put("login.title", "Σύνδεση ή εγγραφή");
        m.put("login.login", "Όνομα χρήστη");
        m.put("login.password", "Κωδικός");
        m.put("login.signIn", "Σύνδεση");
        m.put("login.register", "Εγγραφή");
        m.put("login.language", "Γλώσσα");
        m.put("login.failed", "Η εξουσιοδότηση απέτυχε");
        m.put("current.user", "Τρέχων χρήστης");
        m.put("language", "Γλώσσα");
        m.put("tab.table", "Πίνακας");
        m.put("tab.map", "Οπτικοποίηση");
        m.put("commands", "Εντολές");
        m.put("command", "Εντολή");
        m.put("argument", "Όρισμα");
        m.put("execute", "Εκτέλεση");
        m.put("refresh", "Ανανέωση");
        m.put("add", "Προσθήκη");
        m.put("edit", "Επεξεργασία");
        m.put("delete", "Διαγραφή");
        m.put("clear.filters", "Καθαρισμός φίλτρων");
        m.put("filter.column", "Στήλη φίλτρου");
        m.put("filter.text", "Κείμενο φίλτρου");
        m.put("status.ready", "Έτοιμο");
        m.put("status.loading", "Φόρτωση...");
        m.put("status.command", "Αποστολή εντολής...");
        m.put("status.error", "Σφάλμα");
        m.put("message.select.object", "Επιλέξτε πρώτα ένα αντικείμενο.");
        m.put("message.only.owner", "Μπορείτε να επεξεργαστείτε ή να διαγράψετε μόνο δικά σας αντικείμενα.");
        m.put("message.confirm.delete", "Να διαγραφεί το επιλεγμένο αντικείμενο;");
        m.put("message.confirm.clear", "Να διαγραφούν όλα τα δικά σας αντικείμενα;");
        m.put("message.info", "Πληροφορίες");
        m.put("message.error", "Σφάλμα");
        m.put("message.script.done", "Το σενάριο ολοκληρώθηκε.");
        m.put("table.owner", "Ιδιοκτήτης");
        m.put("table.name", "Όνομα");
        m.put("table.creationDate", "Δημιουργήθηκε");
        m.put("table.age", "Ηλικία");
        m.put("table.description", "Περιγραφή");
        m.put("table.weight", "Βάρος");
        m.put("table.character", "Χαρακτήρας");
        m.put("table.killerName", "Όνομα φονιά");
        m.put("table.killerHeight", "Ύψος φονιά");
        m.put("table.killerEyeColor", "Χρώμα ματιών φονιά");
        m.put("dialog.add.title", "Προσθήκη δράκου");
        m.put("dialog.edit.title", "Επεξεργασία δράκου");
        m.put("field.name", "Όνομα");
        m.put("field.x", "Συντεταγμένη X (<= 155)");
        m.put("field.y", "Συντεταγμένη Y");
        m.put("field.age", "Ηλικία (> 0)");
        m.put("field.description", "Περιγραφή");
        m.put("field.weight", "Βάρος (> 0)");
        m.put("field.character", "Χαρακτήρας");
        m.put("field.killer", "Έχει φονιά");
        m.put("field.killerName", "Όνομα φονιά");
        m.put("field.killerHeight", "Ύψος φονιά (> 0)");
        m.put("field.eyeColor", "Χρώμα ματιών");
        m.put("button.cancel", "Άκυρο");
        m.put("validation.name", "Το όνομα δεν πρέπει να είναι κενό.");
        m.put("validation.x", "Το X πρέπει να είναι αριθμός όχι μεγαλύτερος από 155.");
        m.put("validation.y", "Το Y πρέπει να είναι ακέραιος.");
        m.put("validation.age", "Η ηλικία πρέπει να είναι θετικός ακέραιος.");
        m.put("validation.weight", "Το βάρος πρέπει να είναι θετικός ακέραιος.");
        m.put("validation.character", "Επιλέξτε χαρακτήρα.");
        m.put("validation.killerName", "Το όνομα φονιά δεν πρέπει να είναι κενό.");
        m.put("validation.killerHeight", "Το ύψος φονιά πρέπει να είναι θετικός ακέραιος.");
        m.put("visual.hint", "Κάντε κλικ σε έναν δράκο για λεπτομέρειες. Διπλό κλικ ή Επεξεργασία για δικά σας αντικείμενα.");
        m.put("visual.empty", "Η συλλογή είναι κενή");
        m.put("sort.asc", "αύξουσα");
        m.put("sort.desc", "φθίνουσα");
        return Collections.unmodifiableMap(m);
    }
}
