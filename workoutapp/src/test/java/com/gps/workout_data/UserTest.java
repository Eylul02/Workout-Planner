package com.gps.workout_data;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes para a classe User.
 * Acceptance Criteria:
 * 1. Deve validar passwords corretamente.
 * 2. Deve gerir a lista de objetivos de fitness.
 */
class UserTest {

    private User user;

    @BeforeEach
    void setUp() {
        // Setup: Criar um utilizador limpo antes de cada teste
        user = new User(
                "123",
                "TestUser",
                "password123",
                LocalDate.of(1995, 5, 20),
                75.0,
                180.0,
                new ArrayList<>()
        );
    }

    @Test
    @DisplayName("Deve validar a password corretamente")
    void verifyPassword() {
        assertTrue(user.verifyPassword("password123"), "A password correta deve retornar true");
        assertFalse(user.verifyPassword("errada"), "Uma password incorreta deve retornar false");
        assertFalse(user.verifyPassword(null), "Password nula deve ser tratada com segurança");
    }

    @Test
    @DisplayName("Deve atualizar o peso corretamente")
    void updateWeight() {
        double novoPeso = 72.5;
        user.updateWeight(novoPeso);
        assertEquals(novoPeso, user.getWeight(), "O peso deve ser atualizado para o novo valor");
    }

    @Test
    @DisplayName("Deve adicionar e remover objetivos de fitness")
    void manageFitnessGoals() {
        String goal = "Ganhar Massa Muscular";

        // Teste Adicionar
        user.addFitnessGoal(goal);
        assertTrue(user.getFitnessGoals().contains(goal), "O objetivo deve estar na lista");
        assertEquals(1, user.getFitnessGoals().size());

        // Teste Validação (Não adicionar vazios)
        user.addFitnessGoal("");
        assertEquals(1, user.getFitnessGoals().size(), "Não deve adicionar strings vazias");

        // Teste Remover
        user.removeFitnessGoal(goal);
        assertFalse(user.getFitnessGoals().contains(goal), "O objetivo deve ser removido");
        assertTrue(user.getFitnessGoals().isEmpty());
    }
}