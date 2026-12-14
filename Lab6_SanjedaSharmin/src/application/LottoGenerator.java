package application;

import java.security.SecureRandom;
import java.util.Hashtable;
import java.util.ArrayList;
import java.util.Collections;

public class LottoGenerator {

    public static String generateNumbers(
            int min, int max, int quantity) {

        if (min < 0 || max > 100 || min > max
                || quantity < 1
                || quantity > max - min + 1) {

            throw new IllegalArgumentException(
                    "Invalid lottery inputs.");
        }

        SecureRandom random = new SecureRandom();

        Hashtable<Integer, Integer> lottoTable =
                new Hashtable<>();

        while (lottoTable.size() < quantity) {

            int number =
                    random.nextInt(max - min + 1) + min;

            lottoTable.put(number, number);
        }

        ArrayList<Integer> numbers =
                new ArrayList<>(lottoTable.keySet());

        Collections.sort(numbers);

        return numbers.toString()
                .replace("[", "")
                .replace("]", "");
    }
}