import java.util.Arrays;

public class Main {

    public int findMaximum(int[] numbers) {
        return Arrays.stream(numbers).max().getAsInt();
    }

    public static void main(String[] args) {
        Main finder = new Main();
        System.out.println(finder.findMaximum(new int[]{3, 9, 2}));
    }
}

