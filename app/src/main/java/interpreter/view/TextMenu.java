package interpreter.view;

import interpreter.controller.Controller;
import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.exp.*;
import interpreter.model.stmt.*;
import interpreter.model.type.*;
import interpreter.model.value.*;
import interpreter.repository.IRepository;
import interpreter.repository.Repository;

import java.util.Scanner;

public class TextMenu {
    public static void main(String[] args) {
        // Ex1: int v; v=2; Print(v)
        IStmt ex1 = new CompStmt(new VarDeclStmt("v", new IntType()),
                new CompStmt(new AssignStmt("v", new ValueExp(new IntValue(2))),
                        new PrintStmt(new VarExp("v"))));

        // Ex2: int a; int b; a=2+3*5; b=a+1; Print(b)
        IStmt ex2 = new CompStmt(new VarDeclStmt("a", new IntType()),
                new CompStmt(new VarDeclStmt("b", new IntType()),
                        new CompStmt(new AssignStmt("a", new ArithExp('+', new ValueExp(new IntValue(2)),
                                new ArithExp('*', new ValueExp(new IntValue(3)), new ValueExp(new IntValue(5))))),
                                new CompStmt(new AssignStmt("b", new ArithExp('+', new VarExp("a"), new ValueExp(new IntValue(1)))),
                                        new PrintStmt(new VarExp("b"))))));

        // Ex3: bool a; int v; a=true; (If a Then v=2 Else v=3); Print(v)
        IStmt ex3 = new CompStmt(new VarDeclStmt("a", new BoolType()),
                new CompStmt(new VarDeclStmt("v", new IntType()),
                        new CompStmt(new AssignStmt("a", new ValueExp(new BoolValue(true))),
                                new CompStmt(new IfStmt(new VarExp("a"),
                                        new AssignStmt("v", new ValueExp(new IntValue(2))),
                                        new AssignStmt("v", new ValueExp(new IntValue(3)))),
                                        new PrintStmt(new VarExp("v"))))));

        // Ex4: bool a; a=2; print(a) (eroare de tip)
        IStmt ex4 = new CompStmt(new VarDeclStmt("a", new BoolType()),
                new CompStmt(new AssignStmt("a", new ValueExp(new IntValue(2))),
                        new PrintStmt(new VarExp("a"))));

        // Ex5: int a; int b; bool c; a=1; b=2; c=(a != b); print(c)
        IStmt ex5 = new CompStmt(new VarDeclStmt("a", new IntType()),
                new CompStmt(new VarDeclStmt("b", new IntType()),
                        new CompStmt(new VarDeclStmt("c", new BoolType()),
                                new CompStmt(new AssignStmt("a", new ValueExp(new IntValue(1))),
                                        new CompStmt(new AssignStmt("b", new ValueExp(new IntValue(2))),
                                                new CompStmt(new AssignStmt("c", new RelationalExp("!=", new VarExp("a"), new VarExp("b"))),
                                                        new PrintStmt(new VarExp("c"))))))));

        // Ex6 (A3 - Fisiere)
        IStmt ex6 = new CompStmt(new VarDeclStmt("varf", new StringType()),
                new CompStmt(new AssignStmt("varf", new ValueExp(new StringValue("test.in"))),
                        new CompStmt(new OpenRFileStmt(new VarExp("varf")),
                                new CompStmt(new VarDeclStmt("varc", new IntType()),
                                        new CompStmt(new ReadFileStmt(new VarExp("varf"), "varc"),
                                                new CompStmt(new PrintStmt(new VarExp("varc")),
                                                        new CompStmt(new ReadFileStmt(new VarExp("varf"), "varc"),
                                                                new CompStmt(new PrintStmt(new VarExp("varc")),
                                                                        new CloseRFileStmt(new VarExp("varf"))))))))));

        // Ex7 (A3 - Relational)
        IStmt ex7 = new CompStmt(new VarDeclStmt("a", new IntType()),
                new CompStmt(new VarDeclStmt("b", new IntType()),
                        new CompStmt(new AssignStmt("a", new ValueExp(new IntValue(5))),
                                new CompStmt(new AssignStmt("b", new ValueExp(new IntValue(7))),
                                        new IfStmt(new RelationalExp("<", new VarExp("a"), new VarExp("b")),
                                                new PrintStmt(new VarExp("a")),
                                                new PrintStmt(new VarExp("b")))))));

        // Ex8 (A4 - Heap allocation & rH)
        IStmt ex8 = new CompStmt(new VarDeclStmt("v", new RefType(new IntType())),
                new CompStmt(new NewStmt("v", new ValueExp(new IntValue(20))),
                        new CompStmt(new VarDeclStmt("a", new RefType(new RefType(new IntType()))),
                                new CompStmt(new NewStmt("a", new VarExp("v")),
                                        new CompStmt(new PrintStmt(new VarExp("v")),
                                                new CompStmt(new PrintStmt(new VarExp("a")),
                                                        new CompStmt(new PrintStmt(new ReadHeapExp(new VarExp("v"))),
                                                                new PrintStmt(new ArithExp('+',
                                                                        new ReadHeapExp(new ReadHeapExp(new VarExp("a"))),
                                                                        new ValueExp(new IntValue(5)))))))))));

        // Ex9 (A4 - Write Heap wH)
        IStmt ex9 = new CompStmt(new VarDeclStmt("v", new RefType(new IntType())),
                new CompStmt(new NewStmt("v", new ValueExp(new IntValue(20))),
                        new CompStmt(new PrintStmt(new ReadHeapExp(new VarExp("v"))),
                                new CompStmt(new WriteHeapStmt("v", new ValueExp(new IntValue(30))),
                                        new PrintStmt(new ArithExp('+',
                                                new ReadHeapExp(new VarExp("v")),
                                                new ValueExp(new IntValue(5))))))));

        // Ex10 (A4 - Garbage Collector)
        IStmt ex10 = new CompStmt(new VarDeclStmt("v", new RefType(new IntType())),
                new CompStmt(new NewStmt("v", new ValueExp(new IntValue(20))),
                        new CompStmt(new VarDeclStmt("a", new RefType(new RefType(new IntType()))),
                                new CompStmt(new NewStmt("a", new VarExp("v")),
                                        new CompStmt(new NewStmt("v", new ValueExp(new IntValue(30))),
                                                new PrintStmt(new ReadHeapExp(new ReadHeapExp(new VarExp("a")))))))));

        // Ex11 (A4 - While)
        IStmt ex11 = new CompStmt(new VarDeclStmt("v", new IntType()),
                new CompStmt(new AssignStmt("v", new ValueExp(new IntValue(4))),
                        new CompStmt(new WhileStmt(
                                new RelationalExp(">", new VarExp("v"), new ValueExp(new IntValue(0))),
                                new CompStmt(new PrintStmt(new VarExp("v")),
                                        new AssignStmt("v", new ArithExp('-', new VarExp("v"), new ValueExp(new IntValue(1)))))),
                                new PrintStmt(new VarExp("v")))));

        // Ex12 (A4 - Eroare new pe non-RefType)
        IStmt ex12 = new CompStmt(new VarDeclStmt("a", new IntType()),
                new CompStmt(new NewStmt("a", new ValueExp(new IntValue(2))),
                        new PrintStmt(new VarExp("a"))));

        // Ex13 (A5 - Fork concurent): int v; Ref int a; v=10; new(a,22); fork(wH(a,30); v=32; print(v); print(rH(a))); print(v); print(rH(a))
        IStmt ex13 = new CompStmt(new VarDeclStmt("v", new IntType()),
                new CompStmt(new VarDeclStmt("a", new RefType(new IntType())),
                        new CompStmt(new AssignStmt("v", new ValueExp(new IntValue(10))),
                                new CompStmt(new NewStmt("a", new ValueExp(new IntValue(22))),
                                        new CompStmt(new ForkStmt(
                                                new CompStmt(new WriteHeapStmt("a", new ValueExp(new IntValue(30))),
                                                        new CompStmt(new AssignStmt("v", new ValueExp(new IntValue(32))),
                                                                new CompStmt(new PrintStmt(new VarExp("v")),
                                                                        new PrintStmt(new ReadHeapExp(new VarExp("a"))))))),
                                                new CompStmt(new PrintStmt(new VarExp("v")),
                                                        new PrintStmt(new ReadHeapExp(new VarExp("a")))))))));

        IStmt[] examples = {ex1, ex2, ex3, ex4, ex5, ex6, ex7, ex8, ex9, ex10, ex11, ex12, ex13};
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\nMENIU INTERPRETOR");
            System.out.println("0. Ieșire");
            for (int i = 0; i < examples.length; i++) {
                System.out.println((i + 1) + ". Execută: " + examples[i]);
            }
            System.out.print("Selectează opțiunea: ");

            int option;
            try {
                option = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Opțiune invalidă! Introdu un număr.");
                continue;
            }

            if (option == 0) {
                System.out.println("La revedere!");
                break;
            }

            if (option >= 1 && option <= examples.length) {
                try {
                    IStmt selectedPrg = examples[option - 1];
                    PrgState state = PrgState.of(selectedPrg);
                    String logFile = "log" + option + ".txt";
                    IRepository repo = new Repository(logFile);
                    repo.addPrg(state);
                    Controller controller = new Controller(repo);

                    System.out.println("\nÎNCEPE EXECUȚIA (log -> " + logFile + ")");
                    controller.allStep();
                    System.out.println("EXECUȚIE TERMINATĂ");
                    System.out.println("Output:\n" + state.getOut());
                } catch (MyException | InterruptedException e) {
                    System.out.println("EROARE LA EXECUȚIE: " + e.getMessage());
                }
            } else {
                System.out.println("Opțiune inexistentă!");
            }
        }
        scanner.close();
    }
}
