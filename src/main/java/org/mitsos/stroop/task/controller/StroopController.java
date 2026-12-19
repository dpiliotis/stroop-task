package org.mitsos.stroop.task.controller;


import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.mitsos.stroop.task.model.Color;
import org.mitsos.stroop.task.model.ColorWord;
import org.mitsos.stroop.task.model.FiveLetterWord;
import org.mitsos.stroop.task.util.Utils;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import static org.mitsos.stroop.task.util.Utils.DEFAULT_LANGUAGE;

@Log4j2
@RequiredArgsConstructor
@Controller
public class StroopController {

    private final Utils utils;

    private final Map<String, List<ColorWord>> tasks = new ConcurrentHashMap<>();

    @GetMapping("/stroop-question")
    public String question(Model model) {

        Optional<ColorWord> optionalWord = Optional.ofNullable(model.getAttribute("colorWord"))
                .map(o -> (ColorWord) o);

        String id = optionalWord.map(ColorWord::getId).orElseGet(() -> UUID.randomUUID().toString());
        String language = optionalWord.map(ColorWord::getLanguage).orElse(DEFAULT_LANGUAGE);
        Integer numOfQuestions = optionalWord.map(ColorWord::getNumOfQuestions).orElseGet(utils::getNumOfQuestions);

        ColorWord colorWord = new ColorWord();
        colorWord.setId(id);
        colorWord.setNumOfQuestions(numOfQuestions);

        colorWord.setColor(Color.randomColor().getDescription());
        colorWord.setWord(Color.randomColor().name());
        colorWord.setLanguage(language);
        colorWord.setLanguageLabels(utils.getLanguage(language));
        colorWord.setGeneratedAt(Instant.now());
        model.addAttribute("colorWord", colorWord);

        // Randomize also the submit buttons.
        int index = 1;
        for (Color color : Color.allColorsWithRandomOrder()) {
            model.addAttribute("button" + index, color.getDescription());
            index++;
        }

        return "stroop-question";
    }

    @PostMapping("/stroop-question")
    public String response(ColorWord colorWord, RedirectAttributes redirectAttributes) {
        colorWord.setRespondedAt(Instant.now());
        Color provided = Color.fromDescription(colorWord.getColor());
        Color responded = Color.fromDescription(colorWord.getResponse());
        log.info("Response after {}ms for color {}, word {}, response {} and the result is: {}",
                getDelta(colorWord),
                provided.name(),
                colorWord.getWord(),
                responded.name(),
                isCorrectResponse(colorWord) ? "CORRECT" : "WRONG");

        String id = colorWord.getId();
        tasks.computeIfAbsent(colorWord.getId(), k -> new ArrayList<>()).add(colorWord);

        redirectAttributes.addFlashAttribute("colorWord", colorWord);

        Integer numOfQuestions = Optional.ofNullable(colorWord.getNumOfQuestions())
                .orElseGet(utils::getNumOfQuestions);
        if (tasks.get(id).size() < numOfQuestions) {
            return "redirect:/stroop-question";
        }
        return "redirect:/result";
    }

    @GetMapping("/result")
    public String result(Model model) {

        Optional<ColorWord> optionalColorWord = Optional.ofNullable(model.getAttribute("colorWord"))
                .map(o -> (ColorWord) o);

        List<ColorWord> colorWords = optionalColorWord
                .map(ColorWord::getId)
                .map(tasks::get)
                .orElse(List.of());

        optionalColorWord.map(ColorWord::getId).ifPresent(tasks::remove);

        Integer numOfQuestions = optionalColorWord.map(ColorWord::getNumOfQuestions)
                .orElseGet(utils::getNumOfQuestions);

        long correctResponses = colorWords.stream().filter(this::isCorrectResponse).count();
        String result = correctResponses + "/" + numOfQuestions;
        long totalTime = colorWords.stream().map(this::getDelta).reduce(Long::sum).orElse(0L);
        long averageResponseTime = totalTime / numOfQuestions;
        String language = optionalColorWord.map(ColorWord::getLanguage).orElse(DEFAULT_LANGUAGE);

        log.info("Result is: {} and average response time: {}", result, averageResponseTime);

        model.addAttribute("result", result);
        model.addAttribute("averageResponseTime", averageResponseTime);
        model.addAttribute("languageLabels", utils.getLanguage(language));

        return "result";
    }

    private boolean isCorrectResponse(ColorWord colorWord) {
        Color provided = Color.fromDescription(colorWord.getColor());
        Color responded = Color.fromDescription(colorWord.getResponse());
        return provided == responded;
    }

    private long getDelta(ColorWord colorWord) {
        return Duration.between(colorWord.getGeneratedAt(), colorWord.getRespondedAt()).toMillis();
    }
}
