package interpreter.model.stmt;

import interpreter.exceptions.ADTException;
import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.*;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HeapAndWhileTest {
    private PrgState state;

    @BeforeEach
    void setup() throws MyException {
        state = PrgState.of(new NopStmt());
        new VarDeclStmt("v", new RefType(new IntType())).execute(state);
    }

    @Test
    void refTypeDefaultValueAndEquality() {
        assertEquals(new RefValue(0, new IntType()), new RefType(new IntType()).defaultValue());
        assertEquals(new RefType(new RefType(new IntType())), new RefType(new RefType(new IntType())));
        assertNotEquals(new RefType(new IntType()), new RefType(new RefType(new IntType())));
    }

    @Test
    void heapAllocateGetAndUpdateWork() throws MyException {
        new NewStmt("v", new ValueExp(new IntValue(20))).execute(state);
        assertEquals(new RefValue(1, new IntType()), state.getSymTable().lookup("v"));
        assertEquals(new IntValue(20), state.getHeap().get(1));

        new WriteHeapStmt("v", new ValueExp(new IntValue(30))).execute(state);
        assertEquals(new IntValue(30), state.getHeap().get(1));
        assertEquals(new IntValue(30), new ReadHeapExp(new VarExp("v")).eval(state.getSymTable(), state.getHeap()));

        assertThrows(ADTException.class, () -> state.getHeap().get(99));
        assertThrows(ADTException.class, () -> state.getHeap().update(99, new IntValue(1)));
    }

    @Test
    void heapErrorsThrowCorrectExceptions() {
        assertThrows(StatementException.class, () -> new NewStmt("undeclared", new ValueExp(new IntValue(1))).execute(state));
        assertThrows(StatementException.class, () -> new NewStmt("v", new ValueExp(new BoolValue(true))).execute(state));
        assertThrows(ExpressionException.class, () -> new ReadHeapExp(new ValueExp(new IntValue(5))).eval(state.getSymTable(), state.getHeap()));
        assertThrows(ExpressionException.class, () -> new ReadHeapExp(new VarExp("v")).eval(state.getSymTable(), state.getHeap()));
        assertThrows(StatementException.class, () -> new WriteHeapStmt("v", new ValueExp(new IntValue(10))).execute(state));
    }

    @Test
    void whileRunsAndThrowsOnNonBoolean() throws MyException {
        new VarDeclStmt("i", new IntType()).execute(state);
        new AssignStmt("i", new ValueExp(new IntValue(3))).execute(state);

        IStmt loop = new WhileStmt(
                new RelationalExp(">", new VarExp("i"), new ValueExp(new IntValue(0))),
                new CompStmt(new PrintStmt(new VarExp("i")),
                        new AssignStmt("i", new ArithExp('-', new VarExp("i"), new ValueExp(new IntValue(1))))));

        state.getExeStack().push(loop);
        while (!state.getExeStack().isEmpty()) {
            state.getExeStack().pop().execute(state);
        }
        assertEquals("[3, 2, 1]", state.getOut().toString());

        var badLoop = new WhileStmt(new ValueExp(new IntValue(1)), new NopStmt());
        assertThrows(StatementException.class, () -> badLoop.execute(state));
    }
}
