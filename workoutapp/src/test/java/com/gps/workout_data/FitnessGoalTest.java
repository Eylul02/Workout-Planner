package com.gps.workout_data;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes para a classe FitnessGoal.
 * Acceptance Criteria:
 * 1. O progresso deve ser atualizado corretamente.
 * 2. O objetivo deve ser marcado como completo automaticamente ao atingir 100%.
 * 3. Deve detetar corretamente se está atrasado (overdue).
 */
class FitnessGoalTest {

    private FitnessGoal goal;

    @BeforeEach
    void setUp() {
        // Objetivo: Correr 100km em 30 dias
        goal = new FitnessGoal(
                "Correr 100km",
                GoalType.TOTAL_DISTANCE,
                100.0,
                GoalTimeframe.SHORT_TERM,
                LocalDate.now().plusDays(30)
        );
    }

    @Test
    @DisplayName("Deve calcular a percentagem de conclusão")
    void testCompletionPercentage() {
        goal.setCurrentProgress(50.0); // 50km de 100km
        assertEquals(50.0, goal.getCompletionPercentage(), 0.01);

        goal.setCurrentProgress(25.0);
        assertEquals(25.0, goal.getCompletionPercentage(), 0.01);
    }

    @Test
    @DisplayName("Deve completar automaticamente quando o alvo é atingido")
    void testAutoCompletion() {
        assertFalse(goal.isCompleted());

        // Atualizar para 100%
        goal.updateProgress(100.0);

        assertTrue(goal.isCompleted(), "O objetivo deve ficar completo ao atingir o valor alvo");
        assertNotNull(goal.getCompletedAt(), "A data de conclusão deve ser registada");
    }

    @Test
    @DisplayName("Deve identificar objetivos atrasados (overdue)")
    void testOverdue() {
        // Objetivo para o passado
        FitnessGoal expiredGoal = new FitnessGoal(
                "Velho", GoalType.WORKOUT_COUNT, 10, GoalTimeframe.SHORT_TERM, LocalDate.now().minusDays(1)
        );

        assertTrue(expiredGoal.isOverdue(), "Deve ser overdue se a data alvo já passou e não está completo");

        // Completar o objetivo atrasado
        expiredGoal.setCompleted(true);
        assertFalse(expiredGoal.isOverdue(), "Não deve ser overdue se já estiver completo, mesmo que a data tenha passado");
    }
}