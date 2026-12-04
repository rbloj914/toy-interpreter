package interpreter.model;

import interpreter.model.adt.*;
import interpreter.model.stmt.IStmt;
import interpreter.model.value.IValue;
import interpreter.model.value.StringValue;
import java.io.BufferedReader;

public class PrgState {
    private final IStack<IStmt> exeStack;
    private final IDictionary<String, IValue> symTable;
    private final IList<IValue> out;
    private final IDictionary<StringValue, BufferedReader> fileTable;
    private final IHeap heap;
    private final IStmt originalProgram;

    public PrgState(IStack<IStmt> stk, IDictionary<String, IValue> symtbl, IList<IValue> ot,
                    IDictionary<StringValue, BufferedReader> ftbl, IHeap heap, IStmt prg) {
        this.exeStack = stk;
        this.symTable = symtbl;
        this.out = ot;
        this.fileTable = ftbl;
        this.heap = heap;
        this.originalProgram = prg;
        if (prg != null) {
            stk.push(prg);
        }
    }

    public static PrgState of(IStmt program) {
        return new PrgState(new MyStack<>(), new MyDictionary<>(), new MyList<>(),
                new MyDictionary<>(), new MyHeap(), program);
    }

    public IStack<IStmt> getExeStack() { return exeStack; }
    public IDictionary<String, IValue> getSymTable() { return symTable; }
    public IList<IValue> getOut() { return out; }
    public IDictionary<StringValue, BufferedReader> getFileTable() { return fileTable; }
    public IHeap getHeap() { return heap; }

    @Override
    public String toString() {
        return "ExeStack:\n" + exeStack + "\n" +
                "SymTable:\n" + symTable + "\n" +
                "Out:\n" + out + "\n" +
                "FileTable:\n" + fileTable + "\n" +
                "Heap:\n" + heap + "\n";
    }
}
