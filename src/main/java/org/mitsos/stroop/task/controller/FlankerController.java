package org.mitsos.stroop.task.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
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
public class FlankerController {

    private final Utils utils;

    private final Map<String, List<FiveLetterWord>> tasks = new ConcurrentHashMap<>();

    @GetMapping("/flanker-question")
    public String question(Model model) {
        Optional<FiveLetterWord> optionalWord = Optional.ofNullable(model.getAttribute("fiveLetterWord"))
                .map(o -> (FiveLetterWord) o);

        String id = optionalWord.map(FiveLetterWord::getId).orElseGet(() -> UUID.randomUUID().toString());
        String language = optionalWord.map(FiveLetterWord::getLanguage).orElse(DEFAULT_LANGUAGE);
        Integer numOfQuestions = optionalWord.map(FiveLetterWord::getNumOfQuestions).orElseGet(utils::getNumOfQuestions);

        FiveLetterWord fiveLetterWord = new FiveLetterWord();
        fiveLetterWord.setId(id);
        fiveLetterWord.setNumOfQuestions(numOfQuestions);

        fiveLetterWord.setWord(Utils.randomWord());
        fiveLetterWord.setLanguage(language);
        fiveLetterWord.setLanguageLabels(utils.getLanguage(language));
        fiveLetterWord.setGeneratedAt(Instant.now());
        model.addAttribute("fiveLetterWord", fiveLetterWord);

        return "flanker-question";
    }

    @PostMapping("/flanker-question")
    public String response(FiveLetterWord fiveLetterWord, RedirectAttributes redirectAttributes) {
        fiveLetterWord.setRespondedAt(Instant.now());
        String provided = Utils.getMiddleLetter(fiveLetterWord.getWord());
        String responded = fiveLetterWord.getResponse();
        log.info("Response after {}ms for word {}, response {} and the result is: {}",
                getDelta(fiveLetterWord),
                provided,
                responded,
                responded.contains(provided) ? "CORRECT" : "WRONG");

        String id = fiveLetterWord.getId();
        tasks.computeIfAbsent(id, k -> new ArrayList<>()).add(fiveLetterWord);

        redirectAttributes.addFlashAttribute("fiveLetterWord", fiveLetterWord);

        Integer numOfQuestions = Optional.ofNullable(fiveLetterWord.getNumOfQuestions())
                .orElseGet(utils::getNumOfQuestions);
        if (tasks.get(id).size() < numOfQuestions) {
            return "redirect:/flanker-question";
        }
        return "redirect:/outcome";
    }

    @GetMapping("/outcome")
    public String outcome(Model model) {

        Optional<FiveLetterWord> optionalFiveLetterWord = Optional.ofNullable(model.getAttribute("fiveLetterWord"))
                .map(o -> (FiveLetterWord) o);

        List<FiveLetterWord> fiveLetterWords = optionalFiveLetterWord
                .map(FiveLetterWord::getId)
                .map(tasks::get)
                .orElse(List.of());

        optionalFiveLetterWord.map(FiveLetterWord::getId).ifPresent(tasks::remove);

        Integer numOfQuestions = optionalFiveLetterWord.map(FiveLetterWord::getNumOfQuestions)
                .orElseGet(utils::getNumOfQuestions);

        long correctResponses = fiveLetterWords.stream().filter(this::isCorrectResponse).count();
        String result = correctResponses + "/" + numOfQuestions;
        long totalTime = fiveLetterWords.stream().map(this::getDelta).reduce(Long::sum).orElse(0L);
        long averageResponseTime = totalTime / numOfQuestions;
        String language = optionalFiveLetterWord.map(FiveLetterWord::getLanguage).orElse(DEFAULT_LANGUAGE);

        log.info("Result is: {} and average response time: {}", result, averageResponseTime);

        model.addAttribute("result", result);
        model.addAttribute("averageResponseTime", averageResponseTime);
        model.addAttribute("languageLabels", utils.getLanguage(language));

        return "result";
    }

    private boolean isCorrectResponse(FiveLetterWord fiveLetterWord) {
        String provided = Utils.getMiddleLetter(fiveLetterWord.getWord());
        String responded = fiveLetterWord.getResponse();
        return responded.contains(provided);
    }

    private long getDelta(FiveLetterWord fiveLetterWord) {
        return Duration.between(fiveLetterWord.getGeneratedAt(), fiveLetterWord.getRespondedAt()).toMillis();
    }

}
