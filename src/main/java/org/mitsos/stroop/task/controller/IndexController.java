package org.mitsos.stroop.task.controller;

import org.mitsos.stroop.task.model.ColorWord;
import org.mitsos.stroop.task.model.FiveLetterWord;
import org.mitsos.stroop.task.model.NavigationForm;
import org.mitsos.stroop.task.property.LanguageProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class IndexController {

    private final Map<String, String> availableLanguages;

    @Value("${numOfQuestions}")
    private int numOfQuestions;

    public IndexController(LanguageProperties languageProperties) {
        Map<String, String> languageLabelPerCode = languageProperties.getLanguages().entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue().get("LABEL")));

        this.availableLanguages = new LinkedHashMap<>(languageLabelPerCode);
    }

    @GetMapping("/index")
    public String index(Model model) {

        NavigationForm navigationForm = new NavigationForm();
        navigationForm.setAvailableLanguages(availableLanguages);
        navigationForm.setNumOfQuestions(numOfQuestions);
        navigationForm.setLanguage("gr");

        model.addAttribute("navigationForm", navigationForm);
        return "index";
    }

    @PostMapping("/route-choice")
    public String routeChoice(NavigationForm form, RedirectAttributes redirectAttributes) {

        if ("flanker".equals(form.getDestination())) {
            FiveLetterWord fiveLetterWord = new FiveLetterWord();
            fiveLetterWord.setNumOfQuestions(form.getNumOfQuestions());
            fiveLetterWord.setLanguage(form.getLanguage());
            redirectAttributes.addFlashAttribute("fiveLetterWord", fiveLetterWord);
            return "redirect:/flanker-question";
        }

        ColorWord colorWord = new ColorWord();
        colorWord.setNumOfQuestions(form.getNumOfQuestions());
        colorWord.setLanguage(form.getLanguage());
        redirectAttributes.addFlashAttribute("colorWord", colorWord);

        return "redirect:/stroop-question";

    }

}
