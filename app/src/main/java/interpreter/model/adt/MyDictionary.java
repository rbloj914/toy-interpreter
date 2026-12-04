package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class MyDictionary<K, V> implements IDictionary<K, V> {
    private final Map<K, V> map;

    public MyDictionary() {
        this.map = new HashMap<>();
    }

    @Override
    public boolean isDefined(K key) {
        return map.containsKey(key);
    }

    @Override
    public V lookup(K key) throws ADTException {
        if (!map.containsKey(key)) {
            throw new ADTException("Key '" + key + "' is not defined in dictionary!");
        }
        return map.get(key);
    }

    @Override
    public void put(K key, V value) {
        map.put(key, value);
    }

    @Override
    public void update(K key, V value) throws ADTException {
        if (!map.containsKey(key)) {
            throw new ADTException("Cannot update: key '" + key + "' is not defined!");
        }
        map.put(key, value);
    }

    @Override
    public void remove(K key) throws ADTException {
        if (!map.containsKey(key)) {
            throw new ADTException("Cannot remove: key '" + key + "' is not defined!");
        }
        map.remove(key);
    }

    @Override
    public Map<K, V> toMap() {
        return Map.copyOf(map);
    }

    @Override
    public String toString() {
        if (map.isEmpty()) {
            return "{}\n";
        }
        return map.entrySet().stream()
                .map(entry -> entry.getKey() + " --> " + entry.getValue())
                .collect(Collectors.joining("\n")) + "\n";
    }
}
