package interpreter.model.adt;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class MyList<T> implements IList<T> {
    private final List<T> list = new ArrayList<>();

    @Override
    public synchronized void add(T elem) {
        list.add(elem);
    }

    @Override
    public synchronized List<T> getAll() {
        return new ArrayList<>(list);
    }

    @Override
    public synchronized String toString() {
        return list.stream()
                .map(Object::toString)
                .collect(Collectors.joining("\n"));
    }
}
