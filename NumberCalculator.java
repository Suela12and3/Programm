public class NumberCalculator {

    private int number1;
    private int number2;

    public NumberCalculator(int a, int b) {
        number1 = a;
        number2 = b; // Regel (2): Leerzeichen um '=' ergänzt
    }

    public static void main(String[] args) { // Regel (3): '{' in dieselbe Zeile wie Methodenkopf verschoben
        int a = 5;
        int b = 10; // Regel (1): 'B' zu small camelCase 'b' geändert
        int sumOfNumbers = a + b; // Regel (1) & (2): 'sumofNumbers' zu 'sumOfNumbers', 'B' zu 'b', Leerzeichen um '=' ergänzt
        System.out.println("Summe: " + sumOfNumbers); // Regel (1): 'sumofNumbers' zu 'sumOfNumbers' angepasst
        NumberCalculator calculator = new NumberCalculator(15, 20);
        calculator.calculateSum();
    }

    public void calculateSum() { // Regel (3): '{' in dieselbe Zeile wie Methodenkopf verschoben
        int result = number1 + number2; // Regel (2): Leerzeichen um '+' ergänzt
        System.out.println("Result: " + result);
    }
}
