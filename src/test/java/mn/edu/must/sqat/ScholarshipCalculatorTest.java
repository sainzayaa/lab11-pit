package mn.edu.must.sqat;

// B1: assertion-ууд яг утгатай (assertEquals).
// B2: зааг утгын тестүүд нэмсэн (letterGrade заагууд, scholarship заагууд, оролтын хязгаар, gpa-гийн бүх үсгэн дүн).

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class ScholarshipCalculatorTest {

    ScholarshipCalculator calc;

    @BeforeEach
    void setUp() { calc = new ScholarshipCalculator(); }

    // ---- letterGrade ----

    @Test
    void letterGrade_exactValuesForAllRanges() {
        assertEquals("A", calc.letterGrade(95));
        assertEquals("B", calc.letterGrade(85));
        assertEquals("C", calc.letterGrade(75));
        assertEquals("D", calc.letterGrade(65));
        assertEquals("F", calc.letterGrade(30));
    }

    @ParameterizedTest
    @CsvSource({
        "100,   A",
        "90,    A",
        "89.99, B",
        "80,    B",
        "79.99, C",
        "70,    C",
        "69.99, D",
        "60,    D",
        "59.99, F",
        "0,     F"
    })
    void letterGrade_boundaries(double score, String expected) {
        assertEquals(expected, calc.letterGrade(score));
    }

    @Test
    void letterGrade_invalidInputs_throw() {
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(-1));
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(-0.01));
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(100.01));
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(101));
    }

    // ---- gpa ----

    @Test
    void gpa_exactValues() {
        assertEquals(3.5, calc.gpa(new double[]{95, 85}), 1e-9);
        assertEquals(1.5, calc.gpa(new double[]{75, 65}), 1e-9);
        assertEquals(0.0, calc.gpa(new double[]{40}), 1e-9);
    }

    @Test
    void gpa_everyLetterGrade() {
        assertEquals(4.0, calc.gpa(new double[]{95}), 1e-9);
        assertEquals(3.0, calc.gpa(new double[]{85}), 1e-9);
        assertEquals(2.0, calc.gpa(new double[]{75}), 1e-9);
        assertEquals(1.0, calc.gpa(new double[]{65}), 1e-9);
        assertEquals(0.0, calc.gpa(new double[]{30}), 1e-9);
    }

    @Test
    void gpa_invalidInputs_throw() {
        assertThrows(IllegalArgumentException.class, () -> calc.gpa(null));
        assertThrows(IllegalArgumentException.class, () -> calc.gpa(new double[]{}));
    }

    // ---- scholarship ----

    @Test
    void scholarship_exactValues() {
        assertEquals(100, calc.scholarship(3.9, 16, false));
        assertEquals(70, calc.scholarship(3.5, 13, false));
        assertEquals(50, calc.scholarship(3.1, 5, false));
        assertEquals(0, calc.scholarship(2.0, 1, false));
        assertEquals(0, calc.scholarship(4.0, 20, true));
    }

    @ParameterizedTest
    @CsvSource({
        // gpa, credits, hasViolation, expected
        "3.8,  15, false, 100",
        "3.79, 15, false, 70",
        "3.8,  14, false, 70",
        "3.4,  12, false, 70",
        "3.39, 12, false, 50",
        "3.4,  11, false, 50",
        "3.0,  0,  false, 50",
        "2.99, 20, false, 0",
        "4.0,  15, false, 100",
        "0.0,  0,  false, 0",
        "3.8,  15, true,  0"
    })
    void scholarship_boundaries(double gpa, int credits, boolean violation, int expected) {
        assertEquals(expected, calc.scholarship(gpa, credits, violation));
    }

    @Test
    void scholarship_invalidInputs_throw() {
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(4.1, 10, false));
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(-0.1, 10, false));
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(3.0, -1, false));
    }
}
