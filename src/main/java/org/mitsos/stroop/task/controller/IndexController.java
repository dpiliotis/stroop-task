package org.mitsos.stroop.task.controller;

import org.mitsos.stroop.task.model.ColorWord;
import org.mitsos.stroop.task.model.FiveLetterWord;
import org.mitsos.stroop.task.model.NavigationForm;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class IndexController {

    @GetMapping("/index")
    public String index(Model model) {
        model.addAttribute("navigationForm", new NavigationForm());
        return "index";
    }

    @PostMapping("/route-choice")
    public String routeChoice(NavigationForm form, RedirectAttributes redirectAttributes) {

        if ("flanker".equals(form.getDestination())) {
            FiveLetterWord fiveLetterWord = new FiveLetterWord();
            fiveLetterWord.setNumOfQuestions(form.getNumOfQuestions());
            redirectAttributes.addFlashAttribute("fiveLetterWord", fiveLetterWord);
            return "redirect:/challenge";
        }

        ColorWord colorWord = new ColorWord();
        colorWord.setNumOfQuestions(form.getNumOfQuestions());
        redirectAttributes.addFlashAttribute("colorWord", colorWord);

        return "redirect:/question";

    }

}
