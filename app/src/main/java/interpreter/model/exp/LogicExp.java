package interpreter.model.exp;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.type.BoolType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IValue;

public record LogicExp(String op, IExp e1, IExp e2) implements IExp {
    @Override
    public IValue eval(IDictionary<String, IValue> symTable, IHeap heap) throws MyException {
        IValue v1 = e1.eval(symTable, heap);
        if (!v1.getType().equals(new BoolType())) {
            throw new ExpressionException("First operand is not a boolean!");
        }
        IValue v2 = e2.eval(symTable, heap);
        if (!v2.getType().equals(new BoolType())) {
            throw new ExpressionException("Second operand is not a boolean!");
        }
        boolean b1 = ((BoolValue) v1).val();
        boolean b2 = ((BoolValue) v2).val();
        return switch (op) {
            case "and", "&&" -> new BoolValue(b1 && b2);
            case "or", "||" -> new BoolValue(b1 || b2);
            default -> throw new ExpressionException("Invalid logic operator: " + op);
        };
    }

    @Override
    public String toString() {
        return "(" + e1 + " " + op + " " + e2 + ")";
    }
}
