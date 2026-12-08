package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.type.IType;
import interpreter.model.type.RefType;
import interpreter.model.value.IValue;
import interpreter.model.value.RefValue;

import java.util.Optional;

public record NewStmt(String varName, IExp exp) implements IStmt {
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        var symTable = state.getSymTable();
        var heap = state.getHeap();

        if (!symTable.isDefined(varName)) {
            throw new StatementException("new: variable " + varName + " is not defined!");
        }
        IValue varVal = symTable.lookup(varName);
        if (!(varVal.getType() instanceof RefType(IType locationType))) {
            throw new StatementException("new: variable " + varName + " must be of RefType!");
        }

        IValue evalVal = exp.eval(symTable, heap);
        if (!evalVal.getType().equals(locationType)) {
            throw new StatementException("new: type mismatch between " + evalVal.getType() + " and " + locationType);
        }

        int newAddr = heap.allocate(evalVal);
        symTable.update(varName, new RefValue(newAddr, locationType));
        return Optional.empty();
    }

    @Override
    public String toString() {
        return "new(" + varName + ", " + exp + ")";
    }
}
