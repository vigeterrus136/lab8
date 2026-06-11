package test.lab.client.gui;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class LocaleManager {
    public static final Locale RU = new Locale("ru", "RU");
    public static final Locale NO = new Locale("no", "NO");
    public static final Locale EL = new Locale("el", "GR");
    public static final Locale EN_ZA = new Locale("en", "ZA");
    private static final List<Locale> SUPPORTED = Collections.unmodifiableList(Arrays.asList(RU, NO, EL, EN_ZA));

    private final List<LocaleChangeListener> listeners = new ArrayList<LocaleChangeListener>();
    private Locale locale = RU;

    public Locale getLocale() {
        return locale;
    }

    public List<Locale> getSupportedLocales() {
        return SUPPORTED;
    }

    public void setLocale(Locale locale) {
        if (locale == null || this.locale.equals(locale)) {
            return;
        }
        this.locale = locale;
        for (LocaleChangeListener listener : new ArrayList<LocaleChangeListener>(listeners)) {
            listener.localeChanged(locale);
        }
    }

    public String text(String key) {
        return GuiMessages.get(locale, key);
    }

    public String format(String key, Object... args) {
        MessageFormat format = new MessageFormat(text(key), locale);
        return format.format(args);
    }

    public void addListener(LocaleChangeListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeListener(LocaleChangeListener listener) {
        listeners.remove(listener);
    }

    /** Слушатель смены локали. */
    public interface LocaleChangeListener {
        void localeChanged(Locale newLocale);
    }
}
