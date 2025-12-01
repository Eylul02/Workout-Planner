package com.gps.workout_data;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes para a classe Workout.
 * Acceptance Criteria:
 * 1. Deve gerir o estado (Agendado -> Completado/Cancelado).
 * 2. Deve adicionar exercícios corretamente.
 */
class WorkoutTest {

    @Test
    @DisplayName("Deve transitar estados corretamente")
    void testWorkoutStatus() {
        Workout workout = new Workout("Treino de Peito", LocalDate.now());

        // Estado Inicial
        assertEquals(WorkoutStatus.SCHEDULED, workout.getStatus());
        assertNull(workout.getCompletedAt());

        // Completar
        workout.markAsComplete();
        assertEquals(WorkoutStatus.COMPLETED, workout.getStatus());
        assertNotNull(workout.getCompletedAt(), "Deve registar data/hora de conclusão");

        // Cancelar (reiniciando estado para teste)
        workout = new Workout("Treino Cancelado", LocalDate.now());
        workout.cancel();
        assertEquals(WorkoutStatus.CANCELLED, workout.getStatus());
        assertNotNull(workout.getCancelledAt());
    }

    @Test
    @DisplayName("Deve adicionar exercícios com índice correto")
    void testAddExercises() {
        Workout workout = new Workout("Full Body", LocalDate.now());

        WorkoutExercise ex1 = new WorkoutExercise("id-supino", 3, 10);
        WorkoutExercise ex2 = new WorkoutExercise("id-agachamento", 4, 8);

        workout.addExercise(ex1);
        workout.addExercise(ex2);

        assertEquals(2, workout.getExercises().size());
        assertEquals(0, ex1.getOrderIndex(), "O primeiro exercício deve ter índice 0");
        assertEquals(1, ex2.getOrderIndex(), "O segundo exercício deve ter índice 1");
    }
}