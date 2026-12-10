package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class MyDictionary<K, V> implements IDictionary<K, V> {
    private final Map<K, V> map = new HashMap<>();

    @Override
    public synchronized void put(K key, V value) {
        map.put(key, value);
    }

    @Override
    public synchronized V lookup(K key) throws ADTException {
        if (!map.containsKey(key)) {
            throw new ADTException("Key " + key + " is not defined in dictionary!");
        }
        return map.get(key);
    }

    @Override
    public synchronized boolean isDefined(K key) {
        return map.containsKey(key);
    }

    @Override
    public synchronized void update(K key, V value) throws ADTException {
        if (!map.containsKey(key)) {
            throw new ADTException("Key " + key + " is not defined in dictionary!");
        }
        map.put(key, value);
    }

    @Override
    public synchronized void remove(K key) throws ADTException {
        if (!map.containsKey(key)) {
            throw new ADTException("Key " + key + " is not defined in dictionary!");
        }
        map.remove(key);
    }

    @Override
    public synchronized Map<K, V> toMap() {
        return new HashMap<>(map);
    }

    @Override
    public synchronized IDictionary<K, V> copy() {
        MyDictionary<K, V> cloned = new MyDictionary<>();
        cloned.map.putAll(this.map);
        return cloned;
    }

    @Override
    public synchronized String toString() {
        return map.entrySet().stream()
                .map(e -> e.getKey() + " --> " + e.getValue())
                .collect(Collectors.joining("\n"));
    }
}
