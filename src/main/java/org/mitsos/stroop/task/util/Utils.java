package org.mitsos.stroop.task.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Random;

@Component
public class Utils {

    @Value("${numOfQuestions}")
    private int numOfQuestions;

    private static final List<String> VALID_LETTERS = List.of("X", "C", "V", "B");
    private static final Random RANDOM = new Random();

    public int getNumOfQuestions() {
        return numOfQuestions;
    }

    public static String randomWord()  {
        StringBuilder result = new StringBuilder();

        for (int i=0; i<5; i++) {
            int indexLetter = RANDOM.nextInt(VALID_LETTERS.size());
            result.append(VALID_LETTERS.get(indexLetter));
        }

        return result.toString();
    }

    public static String getMiddleLetter(String word) {
        if (word.length() % 2 == 0) {
            throw new RuntimeException("Invalide word provided");
        }

        int middleIndex = word.length() / 2;
        return  "" + word.charAt(middleIndex);
    }

    public static void main(String[] args) {
        String word = randomWord();
        System.out.println(word);
        System.out.println(getMiddleLetter(word));
    }

}
