package interpreter.controller;

import interpreter.model.type.IType;
import interpreter.model.value.IValue;
import interpreter.model.value.RefValue;

import java.util.*;
import java.util.stream.Collectors;

public class GarbageCollector {
    public static Set<Integer> getAddrFromSymTable(Collection<IValue> symTableValues) {
        return symTableValues.stream()
                .filter(v -> v instanceof RefValue)
                .map(v -> ((RefValue) v).address())
                .collect(Collectors.toSet());
    }


    public static Map<Integer, IValue> unsafeGarbageCollector(List<Integer> symTableAddr, Map<Integer, IValue> heap) {
        return heap.entrySet().stream()
                .filter(e -> symTableAddr.contains(e.getKey()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    public static Map<Integer, IValue> safeGarbageCollector(Collection<Integer> symTableAddr, Map<Integer, IValue> heap) {
        Set<Integer> reachable = new HashSet<>(symTableAddr);
        boolean changed;
        do {
            changed = false;
            for (Integer addr : new HashSet<>(reachable)) {
                IValue val = heap.get(addr);
                if (val instanceof RefValue(int nextAddr, IType t) && reachable.add(nextAddr)) {
                    changed = true;
                }
            }
        } while (changed);

        return heap.entrySet().stream()
                .filter(e -> reachable.contains(e.getKey()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }
}
