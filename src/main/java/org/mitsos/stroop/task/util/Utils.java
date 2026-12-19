package org.mitsos.stroop.task.util;

import lombok.Getter;
import org.mitsos.stroop.task.property.LanguageProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Random;

@Component
public class Utils {

    public static final String DEFAULT_LANGUAGE = "gr";

    private static final List<String> VALID_LETTERS = List.of("X", "C", "V", "B");
    private static final Random RANDOM = new Random();

    @Getter
    private final int numOfQuestions;
    private final LanguageProperties languageProperties;

    public Utils(@Value("${numOfQuestions}") int numOfQuestions, LanguageProperties languageProperties) {
        this.numOfQuestions = numOfQuestions;
        this.languageProperties = languageProperties;
    }

    public Map<String, String> getLanguage(String languageCode) {
        return languageProperties.getLanguages().get(languageCode);
    }

    public static String randomWord()  {
        int outerIndex = RANDOM.nextInt(VALID_LETTERS.size());
        String outer = VALID_LETTERS.get(outerIndex);

        int middleIndex = RANDOM.nextInt(VALID_LETTERS.size());
        String middle = VALID_LETTERS.get(middleIndex);

        return outer + outer + middle + outer + outer;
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
