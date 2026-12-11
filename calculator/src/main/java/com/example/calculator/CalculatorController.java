package com.example.calculator;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class CalculatorController {

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("display", "0");
        model.addAttribute("mode", "basic");
        return "index";
    }

    @PostMapping("/calculate")
    public String calculate(
            @RequestParam(name = "firstNumber", required = false) String firstInput,
            @RequestParam(name = "secondNumber", required = false) String secondInput,
            @RequestParam(name = "operator", defaultValue = "add") String operator,
            @RequestParam(name = "mode", defaultValue = "basic") String mode,
            Model model) {

        model.addAttribute("mode", mode);

        try {
            BigDecimal a = new BigDecimal(firstInput == null || firstInput.isBlank() ? "0" : firstInput.trim());
            BigDecimal b = new BigDecimal(secondInput == null || secondInput.isBlank() ? "0" : secondInput.trim());
            BigDecimal output;

            switch (operator) {
                case "add":
                    output = a.add(b, MathContext.DECIMAL64);
                    break;
                case "sub":
                    output = a.subtract(b, MathContext.DECIMAL64);
                    break;
                case "mul":
                    output = a.multiply(b, MathContext.DECIMAL64);
                    break;
                case "div":
                    if (b.compareTo(BigDecimal.ZERO) == 0) {
                        model.addAttribute("display", "Error");
                        return "index";
                    }
                    output = a.divide(b, 10, RoundingMode.HALF_UP);
                    break;
                default:
                    output = a;
                    break;
            }

            if (output.compareTo(BigDecimal.ZERO) != 0) {
                output = output.stripTrailingZeros();
            }
            model.addAttribute("display", output.toPlainString());
        } catch (NumberFormatException ex) {
            model.addAttribute("display", "Error");
        }

        return "index";
    }
}