import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.InputMismatchException;
import java.util.Scanner;

enum Opcode {
    ADD, SUB, MUL, DIV
}

public class Main {
    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    private int value;

    public Main() {
        this(0);
    }

    public Main(int initialValue) {
        this.value = initialValue;
    }

    public int getValue() {
        return this.value;
    }

    public boolean run(Opcode op, int x) {
        if (op == Opcode.ADD) {
            this.value += x;
        } else if (op == Opcode.SUB) {
            this.value -= x;
        } else if (op == Opcode.MUL) {
            this.value *= x;
        } else if (op == Opcode.DIV) {
            if (x == 0) {
                logger.error("Fehler: Eine Division durch Null ist nicht erlaubt!");
                return false;
            }
            this.value /= x;
        }
        return true;
    }

    public void repeat(Opcode op, int n, int m) {
        for (int i = 0; i < n; i++) {
            this.run(op, m);
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        logger.info("=== Taschenrechner gestartet ===");
        logger.info("Das Programm nimmt nun Ihre Eingaben entgegen.");

        try {
            logger.info("Bitte geben Sie die erste Zahl ein: ");
            int ersteZahl = scanner.nextInt();
            Main calc = new Main(ersteZahl);

            logger.info("Bitte geben Sie die zweite Zahl ein: ");
            int zweiteZahl = scanner.nextInt();

            logger.info("Wählen Sie die Operation (+, -, *, /): ");
            String eingabeOp = scanner.next();

            Opcode op = null;
            switch (eingabeOp) {
                case "+":
                    op = Opcode.ADD;
                    break;
                case "-":
                    op = Opcode.SUB;
                    break;
                case "*":
                    op = Opcode.MUL;
                    break;
                case "/":
                    op = Opcode.DIV;
                    break;
                default:
                    logger.warn("Fehler: Unbekannte Operation! Bitte +, -, * oder / verwenden.");
            }

            if (op != null) {
                boolean erfolg = calc.run(op, zweiteZahl);

                if (erfolg) {
                    logger.info("Das Ergebnis der Berechnung lautet: {}", calc.getValue());
                }
            }

        } catch (InputMismatchException e) {
            logger.error("Fehler: Ungültige Eingabe! Bitte geben Sie nur ganze Zahlen (int) ein.");
        } finally {
            scanner.close();
            logger.info("Programm beendet.");
        }
    }
}
