package com.ardia.agent;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import com.ardia.tools.ResearchTools;

class ResearchToolsTest {

    private final ResearchTools tools = new ResearchTools();

    @Test
    void testAddition() {
        assertEquals("RESULT: 10 + 20 = 30",
                tools.calculate("10 + 20"));
    }

    @Test
    void testDivision() {
        assertEquals("RESULT: 100 / 4 = 25",
                tools.calculate("100 / 4"));
    }

    @Test
    void testParentheses() {
        assertEquals("RESULT: (10 + 5) * 2 = 30",
                tools.calculate("(10 + 5) * 2"));
    }

    @Test
    void testOperatorPrecedence() {
        assertEquals("RESULT: 50 - 10 * 2 = 30",
                tools.calculate("50 - 10 * 2"));
    }

    @Test
    void testDivisionByZero() {
        assertTrue(tools.calculate("10 / 0")
                .startsWith("CALCULATION_ERROR:"));
    }
    @Test
    void testCalculationExpressionExtraction() {

        String objective = "Calculate 10 + 20";

        java.util.regex.Pattern pattern =
                java.util.regex.Pattern.compile(
                        "(?<![\\w.])\\d+(?:\\.\\d+)?"
                        + "(?:\\s*[+*/%()-]\\s*\\d+(?:\\.\\d+)?)+"
                        + "(?![\\w.])"
                );

        java.util.regex.Matcher matcher =
                pattern.matcher(objective);

        assertTrue(matcher.find());

        assertEquals("10 + 20", matcher.group().trim());
    }
}