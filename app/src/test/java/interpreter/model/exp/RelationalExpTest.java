package interpreter.model.exp;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyHeap;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RelationalExpTest {
    @Test
    void relationalOperatorsWorkCorrectly() throws MyException {
        IDictionary<String, IValue> tbl = new MyDictionary<>();
        IExp five = new ValueExp(new IntValue(5));
        IExp ten = new ValueExp(new IntValue(10));

        assertEquals(new BoolValue(true), new RelationalExp("<", five, ten).eval(tbl, new MyHeap()));
        assertEquals(new BoolValue(false), new RelationalExp("<", ten, five).eval(tbl, new MyHeap()));
        assertEquals(new BoolValue(true), new RelationalExp("<=", five, five).eval(tbl, new MyHeap()));
        assertEquals(new BoolValue(true), new RelationalExp("==", five, five).eval(tbl, new MyHeap()));
        assertEquals(new BoolValue(true), new RelationalExp("!=", five, ten).eval(tbl, new MyHeap()));
        assertEquals(new BoolValue(true), new RelationalExp(">", ten, five).eval(tbl, new MyHeap()));
        assertEquals(new BoolValue(true), new RelationalExp(">=", ten, ten).eval(tbl, new MyHeap()));
    }

    @Test
    void nonIntegerOperandThrows() {
        IDictionary<String, IValue> tbl = new MyDictionary<>();
        IExp str = new ValueExp(new StringValue("abc"));
        IExp num = new ValueExp(new IntValue(5));

        assertThrows(ExpressionException.class, () -> new RelationalExp("==", str, num).eval(tbl, new MyHeap()));
        assertThrows(ExpressionException.class, () -> new RelationalExp("<", num, str).eval(tbl, new MyHeap()));
    }
}
