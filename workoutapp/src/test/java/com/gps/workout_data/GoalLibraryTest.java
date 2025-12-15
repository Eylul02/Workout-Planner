package com.gps.workout_data;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes de Integração para GoalLibrary.
 * Nota: Isto cria ficheiros reais no disco.
 */
class GoalLibraryTest {

    private GoalLibrary library;
    private final String TEST_USER_ID = "junit_test_user";
    private final String EXPECTED_FILENAME = "goals_" + TEST_USER_ID + ".json";

    @BeforeEach
    void setUp() {
        // Garante que começamos sem ficheiro antigo
        File file = new File(EXPECTED_FILENAME);
        if (file.exists()) {
            file.delete();
        }
        // Cria uma biblioteca isolada para este utilizador de teste
        library = new GoalLibrary(TEST_USER_ID);
    }

    @AfterEach
    void tearDown() {
        // Limpeza: Apagar o ficheiro criado pelo teste
        File file = new File(EXPECTED_FILENAME);
        if (file.exists()) {
            file.delete();
        }
    }

    @Test
    void testSaveAndLoadGoals() {
        // 1. Criar e adicionar um objetivo
        FitnessGoal goal = new FitnessGoal(
                "Objetivo de Teste",
                GoalType.WORKOUT_COUNT,
                5.0,
                GoalTimeframe.SHORT_TERM,
                LocalDate.now().plusDays(7)
        );

        library.addGoal(goal);

        // Verifica se está na memória
        assertEquals(1, library.getGoalCount());

        // 2. Simular reiniciar a aplicação (criar nova biblioteca com mesmo ID)
        GoalLibrary newLibraryInstance = new GoalLibrary(TEST_USER_ID);

        // Verifica se carregou do ficheiro
        assertEquals(1, newLibraryInstance.getGoalCount(), "Deve carregar 1 objetivo do ficheiro");

        FitnessGoal loadedGoal = newLibraryInstance.getGoalById(goal.getId());
        assertNotNull(loadedGoal);
        assertEquals("Objetivo de Teste", loadedGoal.getTitle());
    }
}