package utility;

import main_classes.Dragon;
import main_classes.DragonCharacter;
import main_classes.Person;

import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Класс для управления коллекцией HashSet драконов в памяти.
 * Все команды чтения работают только с этой коллекцией, а не с БД.
 */
public class CollectionManager {
    private final Set<Dragon> dragons = new HashSet<Dragon>();
    private final Map<Long, Dragon> ids = new HashMap<Long, Dragon>();
    private final ZonedDateTime initTime = ZonedDateTime.now();

    /**
     * Полностью заменяет коллекцию снимком, загруженным из БД при запуске сервера.
     *
     * @param loaded загруженные элементы
     */
    public synchronized void replaceAll(Collection<Dragon> loaded) {
        dragons.clear();
        ids.clear();
        if (loaded == null) {
            return;
        }
        for (Dragon dragon : loaded) {
            addLoaded(dragon);
        }
    }

    /**
     * Добавляет элемент, уже успешно сохранённый в БД.
     * id и creationDate не генерируются в памяти.
     *
     * @param dragon элемент из БД
     * @return true, если добавление прошло успешно
     */
    public synchronized boolean addLoaded(Dragon dragon) {
        if (dragon == null || dragon.getId() == null) {
            return false;
        }
        if (ids.containsKey(dragon.getId())) {
            return false;
        }
        dragons.add(dragon);
        ids.put(dragon.getId(), dragon);
        return true;
    }

    /**
     * Удаляет элемент по id.
     *
     * @param id id элемента
     * @return true, если элемент найден и удалён
     */
    public synchronized boolean removeById(Long id) {
        Dragon dragon = ids.get(id);
        if (dragon == null) {
            return false;
        }
        dragons.remove(dragon);
        ids.remove(id);
        return true;
    }

    /**
     * Удаляет из памяти все элементы указанного владельца.
     *
     * @param ownerLogin логин владельца
     * @return количество удалённых элементов
     */
    public synchronized int removeOwnedBy(String ownerLogin) {
        List<Long> ownedIds = dragons.stream()
                .filter(dragon -> isSameOwner(dragon, ownerLogin))
                .map(Dragon::getId)
                .collect(Collectors.toList());
        for (Long id : ownedIds) {
            removeById(id);
        }
        return ownedIds.size();
    }

    /**
     * Проверяет наличие элемента с указанным id.
     *
     * @param id id элемента
     * @return true, если элемент существует
     */
    public synchronized boolean containsId(Long id) {
        return ids.containsKey(id);
    }

    /**
     * Проверяет, принадлежит ли объект пользователю.
     *
     * @param id id объекта
     * @param ownerLogin логин пользователя
     * @return true, если пользователь является владельцем
     */
    public synchronized boolean isOwner(Long id, String ownerLogin) {
        Dragon dragon = ids.get(id);
        return isSameOwner(dragon, ownerLogin);
    }

    /**
     * Обновляет элемент по id после успешного UPDATE в БД.
     * Новый объект получает старые id и creationDate уже до вызова этого метода.
     *
     * @param id id обновляемого элемента
     * @param created новый объект
     * @return true, если обновление удалось
     */
    public synchronized boolean update(Long id, Dragon created) {
        Dragon old = ids.get(id);
        if (old == null || created == null || created.getId() == null) {
            return false;
        }

        dragons.remove(old);
        ids.remove(id);

        dragons.add(created);
        ids.put(id, created);
        return true;
    }

    /**
     * @return true, если коллекция пуста
     */
    public synchronized boolean isEmpty() {
        return dragons.isEmpty();
    }

    /**
     * @return размер коллекции
     */
    public synchronized int size() {
        return dragons.size();
    }

    /**
     * @return дата инициализации менеджера
     */
    public ZonedDateTime getInitTime() {
        return initTime;
    }

    /**
     * @return имя класса коллекции
     */
    public String getCollectionType() {
        return dragons.getClass().getName();
    }

    /**
     * Возвращает копию коллекции.
     *
     * @return все элементы коллекции
     */
    public synchronized Collection<Dragon> getAll() {
        return new HashSet<Dragon>(dragons);
    }

    /**
     * Возвращает коллекцию в порядке сортировки по умолчанию.
     *
     * @return отсортированный список драконов
     */
    public synchronized List<Dragon> getSorted() {
        return dragons.stream()
                .sorted()
                .collect(Collectors.toList());
    }

    /**
     * Находит минимальный элемент коллекции.
     *
     * @return минимальный Dragon
     */
    public synchronized Optional<Dragon> min() {
        return dragons.stream()
                .min(Dragon::compareTo);
    }

    /**
     * Фильтрует элементы, имена которых содержат подстроку.
     *
     * @param substring подстрока поиска
     * @return отсортированный список совпадений
     */
    public synchronized List<Dragon> filterByNameContains(String substring) {
        return dragons.stream()
                .filter(dragon -> dragon.getName() != null && dragon.getName().contains(substring))
                .sorted()
                .collect(Collectors.toList());
    }

    /**
     * Возвращает id элементов указанного владельца, которые больше заданного Dragon.
     *
     * @param dragon элемент для сравнения
     * @param ownerLogin логин владельца
     * @return список id для удаления
     */
    public synchronized List<Long> getIdsGreaterThan(Dragon dragon, String ownerLogin) {
        return dragons.stream()
                .filter(current -> isSameOwner(current, ownerLogin))
                .filter(current -> current.compareTo(dragon) > 0)
                .map(Dragon::getId)
                .collect(Collectors.toList());
    }

    /**
     * Возвращает Dragon с максимальным character.
     *
     * @return максимальный по character элемент
     */
    public synchronized Optional<Dragon> maxByCharacter() {
        return dragons.stream()
                .filter(dragon -> dragon.getCharacter() != null)
                .max((first, second) -> first.getCharacter().compareTo(second.getCharacter()));
    }

    /**
     * Возвращает уникальных killer всех элементов коллекции.
     *
     * @return список уникальных killer
     */
    public synchronized List<Person> getUniqueKillers() {
        return dragons.stream()
                .map(Dragon::getKiller)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * Возвращает элементы с заданным character.
     *
     * @param character character
     * @return отсортированный список элементов
     */
    public synchronized List<Dragon> findByCharacter(DragonCharacter character) {
        return dragons.stream()
                .filter(dragon -> dragon.getCharacter() == character)
                .sorted()
                .collect(Collectors.toList());
    }

    /**
     * Возвращает копию id указанного владельца.
     *
     * @param ownerLogin логин владельца
     * @return список id
     */
    public synchronized List<Long> getOwnedIds(String ownerLogin) {
        return dragons.stream()
                .filter(dragon -> isSameOwner(dragon, ownerLogin))
                .map(Dragon::getId)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    private boolean isSameOwner(Dragon dragon, String ownerLogin) {
        return dragon != null
                && dragon.getOwnerLogin() != null
                && ownerLogin != null
                && dragon.getOwnerLogin().equals(ownerLogin);
    }
}
