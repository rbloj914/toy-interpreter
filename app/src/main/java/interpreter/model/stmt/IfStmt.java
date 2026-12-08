package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.type.BoolType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IValue;

import java.util.Optional;

public record IfStmt(IExp exp, IStmt thenS, IStmt elseS) implements IStmt {
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        IValue result = exp.eval(state.getSymTable(), state.getHeap());
        if (!(result.getType() instanceof BoolType)) {
            throw new StatementException("Conditional expression is not a boolean!");
        }
        BoolValue boolResult = (BoolValue) result;
        if (boolResult.val()) {
            state.getExeStack().push(thenS);
        } else {
            state.getExeStack().push(elseS);
        }
        return Optional.empty();
    }

    @Override
    public String toString() {
        return "(IF(" + exp + ") THEN(" + thenS + ") ELSE(" + elseS + "))";
    }
}
