package interpreter.model.stmt;

import interpreter.model.PrgState;
import interpreter.model.adt.IStack;

import java.util.Optional;

public record CompStmt(IStmt first, IStmt snd) implements IStmt {
    @Override
    public Optional<PrgState> execute(PrgState state) {
        IStack<IStmt> stk = state.getExeStack();
        stk.push(snd);
        stk.push(first);
        return Optional.empty();
    }

    @Override
    public String toString() {
        return "(" + first + ";" + snd + ")";
    }
}
