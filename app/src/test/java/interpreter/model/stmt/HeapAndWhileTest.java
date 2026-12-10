package interpreter.model.stmt;

import interpreter.controller.Controller;
import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.*;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import interpreter.repository.IRepository;
import interpreter.repository.Repository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HeapAndWhileTest {
    @TempDir
    Path tempDir;

    @Test
    void heapAllocationReadAndWriteWorkCorrectly() throws MyException, InterruptedException {
        // Ref int v; new(v, 20); wH(v, 30); print(rH(v) + 5)
        IStmt prg = new CompStmt(new VarDeclStmt("v", new RefType(new IntType())),
                new CompStmt(new NewStmt("v", new ValueExp(new IntValue(20))),
                        new CompStmt(new WriteHeapStmt("v", new ValueExp(new IntValue(30))),
                                new PrintStmt(new ArithExp('+',
                                        new ReadHeapExp(new VarExp("v")),
                                        new ValueExp(new IntValue(5)))))));

        PrgState state = PrgState.of(prg);
        IRepository repo = new Repository(tempDir.resolve("log_heap.txt").toString());
        repo.addPrg(state);
        Controller ctrl = new Controller(repo);
        ctrl.setDisplayFlag(false);

        ctrl.allStep();

        assertEquals(new RefValue(1, new IntType()), state.getSymTable().lookup("v"));
        assertEquals(new IntValue(30), state.getHeap().get(1));
        assertEquals(List.of(new IntValue(35)), state.getOut().getAll());
    }

    @Test
    void whileRunsAndThrowsOnNonBoolean() throws MyException, InterruptedException {
        // int v; v=4; while(v>0) { print(v); v=v-1; } print(v)
        IStmt prg = new CompStmt(new VarDeclStmt("v", new IntType()),
                new CompStmt(new AssignStmt("v", new ValueExp(new IntValue(4))),
                        new CompStmt(new WhileStmt(
                                new RelationalExp(">", new VarExp("v"), new ValueExp(new IntValue(0))),
                                new CompStmt(new PrintStmt(new VarExp("v")),
                                        new AssignStmt("v", new ArithExp('-', new VarExp("v"), new ValueExp(new IntValue(1)))))),
                                new PrintStmt(new VarExp("v")))));

        PrgState state = PrgState.of(prg);
        IRepository repo = new Repository(tempDir.resolve("log_while.txt").toString());
        repo.addPrg(state);
        Controller ctrl = new Controller(repo);
        ctrl.setDisplayFlag(false);

        ctrl.allStep();

        assertEquals(
                List.of(new IntValue(4), new IntValue(3), new IntValue(2), new IntValue(1), new IntValue(0)),
                state.getOut().getAll()
        );

        // Testăm că o condiție non-booleană în while aruncă StatementException
        IStmt invalidWhile = new WhileStmt(new ValueExp(new IntValue(5)), new NopStmt());
        PrgState errState = PrgState.of(invalidWhile);
        IRepository errRepo = new Repository(tempDir.resolve("log_while_err.txt").toString());
        errRepo.addPrg(errState);
        Controller errCtrl = new Controller(errRepo);
        errCtrl.setDisplayFlag(false);

        assertThrows(StatementException.class, errCtrl::allStep);
    }
}
