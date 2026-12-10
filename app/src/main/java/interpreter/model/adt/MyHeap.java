package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import interpreter.model.value.IValue;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class MyHeap implements IHeap {
    private Map<Integer, IValue> map;
    private int nextFreeAddress;

    public MyHeap() {
        this.map = new HashMap<>();
        this.nextFreeAddress = 1;
    }

    @Override
    public synchronized int allocate(IValue value) {
        int addr = nextFreeAddress++;
        map.put(addr, value);
        return addr;
    }

    @Override
    public synchronized IValue get(int address) throws ADTException {
        if (!map.containsKey(address)) {
            throw new ADTException("Address " + address + " is not in the heap!");
        }
        return map.get(address);
    }

    @Override
    public synchronized void update(int address, IValue value) throws ADTException {
        if (!map.containsKey(address)) {
            throw new ADTException("Address " + address + " is not in the heap!");
        }
        map.put(address, value);
    }


    @Override
    public synchronized boolean isDefined(int address) {
        return map.containsKey(address);
    }

    @Override
    public synchronized void setContent(Map<Integer, IValue> newContent) {
        this.map = new HashMap<>(newContent);
    }

    @Override
    public synchronized Map<Integer, IValue> getContent() {
        return Map.copyOf(map);
    }

    @Override
    public synchronized String toString() {
        return new TreeMap<>(map).entrySet().stream()
                .map(e -> e.getKey() + " --> " + e.getValue())
                .collect(Collectors.joining("\n"));
    }
}
