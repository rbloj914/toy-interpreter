package interpreter.repository;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

public class Repository implements IRepository {
    private List<PrgState> prgStates;
    private final String logFilePath;
    private boolean firstLog = true;

    public Repository() {
        this("log.txt");
    }

    public Repository(String logFilePath) {
        this.prgStates = new ArrayList<>();
        this.logFilePath = logFilePath;
    }

    @Override
    public void addPrg(PrgState state) {
        prgStates.add(state);
    }

    @Override
    public List<PrgState> getPrgList() {
        return new ArrayList<>(prgStates);
    }

    @Override
    public void setPrgList(List<PrgState> prgList) {
        this.prgStates = new ArrayList<>(prgList);
    }

    @Override
    public void logPrgStateExec(PrgState state) throws MyException {
        try (PrintWriter logFile = new PrintWriter(new BufferedWriter(new FileWriter(logFilePath, !firstLog)))) {
            firstLog = false;
            logFile.println(state.toString());
        } catch (IOException e) {
            throw new MyException("Could not write to log file: " + e.getMessage());
        }
    }
}
