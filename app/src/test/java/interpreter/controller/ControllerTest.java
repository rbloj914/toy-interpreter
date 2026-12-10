package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.stmt.AssignStmt;
import interpreter.model.stmt.CompStmt;
import interpreter.model.stmt.IStmt;
import interpreter.model.stmt.PrintStmt;
import interpreter.model.stmt.VarDeclStmt;
import interpreter.model.type.BoolType;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import interpreter.repository.IRepository;
import interpreter.repository.Repository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ControllerTest {
    @TempDir
    Path tempDir;

    @Test
    void allStepExecutesFullProgramAndPopulatesOut() throws MyException, InterruptedException {
        IStmt ex1 = new CompStmt(new VarDeclStmt("v", new IntType()),
                new CompStmt(new AssignStmt("v", new ValueExp(new IntValue(2))),
                        new PrintStmt(new VarExp("v"))));

        PrgState state = PrgState.of(ex1);
        IRepository repo = new Repository(tempDir.resolve("log1.txt").toString());
        repo.addPrg(state);
        Controller ctrl = new Controller(repo);
        ctrl.setDisplayFlag(false);

        ctrl.allStep();
        assertEquals(List.of(new IntValue(2)), state.getOut().getAll());
    }

    @Test
    void allStepThrowsOnTypeMismatch() {
        IStmt prg = new CompStmt(new VarDeclStmt("a", new BoolType()),
                new AssignStmt("a", new ValueExp(new IntValue(2))));

        PrgState state = PrgState.of(prg);
        IRepository repo = new Repository(tempDir.resolve("log2.txt").toString());
        repo.addPrg(state);
        Controller ctrl = new Controller(repo);
        ctrl.setDisplayFlag(false);

        assertThrows(StatementException.class, ctrl::allStep);
    }

    @Test
    void oneStepOnEmptyStackThrows() {
        PrgState state = PrgState.of(null);
        assertThrows(StatementException.class, state::oneStep);
    }
}
