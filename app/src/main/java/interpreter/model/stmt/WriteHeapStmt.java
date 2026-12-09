package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.type.IType;
import interpreter.model.value.IValue;
import interpreter.model.value.RefValue;

import java.util.Optional;

public record WriteHeapStmt(String varName, IExp exp) implements IStmt {
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        var symTable = state.getSymTable();
        var heap = state.getHeap();

        if (!symTable.isDefined(varName)) {
            throw new StatementException("wH: variable " + varName + " is not defined!");
        }
        IValue varVal = symTable.lookup(varName);
        if (!(varVal instanceof RefValue(int address, IType locationType))) {
            throw new StatementException("wH: variable " + varName + " is not a RefValue!");
        }
        if (!heap.isDefined(address)) {
            throw new StatementException("wH: address " + address + " is not in heap!");
        }

        IValue evalVal = exp.eval(symTable, heap);
        if (!evalVal.getType().equals(locationType)) {
            throw new StatementException("wH: type mismatch!");
        }

        heap.update(address, evalVal);
        return Optional.empty();
    }

    @Override
    public String toString() {
        return "wH(" + varName + ", " + exp + ")";
    }
}
