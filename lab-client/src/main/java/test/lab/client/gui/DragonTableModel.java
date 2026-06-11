package test.lab.client.gui;

import main_classes.Dragon;
import main_classes.Person;

import javax.swing.table.AbstractTableModel;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class DragonTableModel extends AbstractTableModel implements LocaleManager.LocaleChangeListener {
    private static final String[] COLUMN_KEYS = new String[] {
            "table.id",
            "table.owner",
            "table.name",
            "table.x",
            "table.y",
            "table.creationDate",
            "table.age",
            "table.description",
            "table.weight",
            "table.character",
            "table.killerName",
            "table.killerHeight",
            "table.killerEyeColor"
    };

    private final LocaleManager localeManager;
    private final Map<Integer, String> filters = new HashMap<Integer, String>();
    private List<Dragon> allDragons = new ArrayList<Dragon>();
    private List<Dragon> viewDragons = new ArrayList<Dragon>();
    private int sortColumn = -1;
    private boolean ascending = true;

    public DragonTableModel(LocaleManager localeManager) {
        this.localeManager = localeManager;
        this.localeManager.addListener(this);
    }

    public void setDragons(Collection<Dragon> dragons) {
        allDragons = dragons == null ? new ArrayList<Dragon>() : new ArrayList<Dragon>(dragons);
        applyStreams();
    }

    public List<Dragon> getAllDragons() {
        return Collections.unmodifiableList(allDragons);
    }

    public void setFilter(int column, String value) {
        if (column < 0 || column >= getColumnCount()) {
            return;
        }
        if (value == null || value.trim().isEmpty()) {
            filters.remove(column);
        } else {
            filters.put(column, value.trim());
        }
        applyStreams();
    }

    public void clearFilters() {
        filters.clear();
        applyStreams();
    }

    public void toggleSort(int column) {
        if (column < 0 || column >= getColumnCount()) {
            return;
        }
        if (sortColumn == column) {
            ascending = !ascending;
        } else {
            sortColumn = column;
            ascending = true;
        }
        applyStreams();
    }

    public String getSortDescription() {
        if (sortColumn < 0) {
            return "";
        }
        return getColumnName(sortColumn) + " " + localeManager.text(ascending ? "sort.asc" : "sort.desc");
    }

    public Dragon getDragonAt(int row) {
        if (row < 0 || row >= viewDragons.size()) {
            return null;
        }
        return viewDragons.get(row);
    }

    @Override
    public int getRowCount() {
        return viewDragons.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMN_KEYS.length;
    }

    @Override
    public String getColumnName(int column) {
        return localeManager.text(COLUMN_KEYS[column]);
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Dragon dragon = getDragonAt(rowIndex);
        return formatValue(rawValue(dragon, columnIndex));
    }

    @Override
    public void localeChanged(Locale newLocale) {
        applyStreams();
        fireTableStructureChanged();
    }

    private void applyStreams() {
        Comparator<Dragon> comparator = comparatorFor(sortColumn);
        List<Dragon> filtered = allDragons.stream()
                .filter(this::matchesFilters)
                .collect(Collectors.toList());
        if (comparator != null) {
            if (!ascending) {
                comparator = comparator.reversed();
            }
            filtered = filtered.stream()
                    .sorted(comparator)
                    .collect(Collectors.toList());
        }
        viewDragons = filtered;
        fireTableDataChanged();
    }

    private boolean matchesFilters(Dragon dragon) {
        Locale locale = localeManager.getLocale();
        return filters.entrySet().stream().allMatch(entry -> {
            String filter = entry.getValue().toLowerCase(locale);
            String value = formatValue(rawValue(dragon, entry.getKey())).toLowerCase(locale);
            return value.contains(filter);
        });
    }

    private Comparator<Dragon> comparatorFor(final int column) {
        if (column < 0) {
            return null;
        }
        return new Comparator<Dragon>() {
            @Override
            public int compare(Dragon first, Dragon second) {
                Object a = rawValue(first, column);
                Object b = rawValue(second, column);
                return compareValues(a, b);
            }
        };
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private int compareValues(Object a, Object b) {
        if (a == b) {
            return 0;
        }
        if (a == null) {
            return -1;
        }
        if (b == null) {
            return 1;
        }
        if (a instanceof String || b instanceof String) {
            Collator collator = Collator.getInstance(localeManager.getLocale());
            return collator.compare(String.valueOf(a), String.valueOf(b));
        }
        if (a instanceof Comparable && b instanceof Comparable) {
            return ((Comparable) a).compareTo(b);
        }
        return String.valueOf(a).compareTo(String.valueOf(b));
    }

    private Object rawValue(Dragon dragon, int column) {
        if (dragon == null) {
            return null;
        }
        Person killer = dragon.getKiller();
        switch (column) {
            case 0:
                return dragon.getId();
            case 1:
                return dragon.getOwnerLogin();
            case 2:
                return dragon.getName();
            case 3:
                return dragon.getCoordinates() == null ? null : dragon.getCoordinates().getX();
            case 4:
                return dragon.getCoordinates() == null ? null : dragon.getCoordinates().getY();
            case 5:
                return dragon.getCreationDate();
            case 6:
                return dragon.getAge();
            case 7:
                return dragon.getDescription();
            case 8:
                return dragon.getWeight();
            case 9:
                return dragon.getCharacter();
            case 10:
                return killer == null ? null : killer.getName();
            case 11:
                return killer == null ? null : killer.getHeight();
            case 12:
                return killer == null ? null : killer.getEyeColor();
            default:
                return null;
        }
    }

    private String formatValue(Object value) {
        if (value == null) {
            return "";
        }
        if (value instanceof Number) {
            return DragonFormatter.number((Number) value, localeManager.getLocale());
        }
        if (value instanceof java.time.ZonedDateTime) {
            return DragonFormatter.dateTime((java.time.ZonedDateTime) value, localeManager.getLocale());
        }
        return String.valueOf(value);
    }
}
