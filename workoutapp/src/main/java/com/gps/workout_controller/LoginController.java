package com.gps.workout_controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.gps.workout_data.User;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors; // Added for saveUser method

public class LoginController {

    private static final String USERS_FILE = "users.json";
    private final ObjectMapper mapper;

    public LoginController() {
        // Inicializa o Mapper e regista o módulo de datas (para LocalDate funcionar bem)
        this.mapper = new ObjectMapper();
        this.mapper.registerModule(new JavaTimeModule());

        // Garante que o ficheiro existe (cria uma lista vazia se não existir)
        initFile();
    }

    private void initFile() {
        File file = new File(USERS_FILE);
        if (!file.exists()) {
            try {
                mapper.writeValue(file, new ArrayList<User>());
            } catch (IOException e) {
                System.err.println("Erro ao criar ficheiro users.json: " + e.getMessage());
            }
        }
    }

    /**
     * Carrega todos os utilizadores do ficheiro users.json
     */
    private List<User> loadUsers() throws IOException {
        File file = new File(USERS_FILE);
        if (!file.exists()) {
            return new ArrayList<>();
        }
        // Lê o JSON como uma Lista de objetos User
        return mapper.readValue(file, new TypeReference<List<User>>() {});
    }

    /**
     * Salva a lista completa de utilizadores no ficheiro users.json
     */
    private void saveUsers(List<User> users) throws IOException {
        mapper.writerWithDefaultPrettyPrinter().writeValue(new File(USERS_FILE), users);
    }

    /**
     * Updates an existing user's data in the users.json file.
     * Used for saving settings (US10).
     */
    public void saveUser(User userToSave) throws IOException {
        List<User> users = loadUsers();

        // Remove the old version of the user and add the new one
        users = users.stream()
                .filter(u -> !u.getId().equals(userToSave.getId()))
                .collect(Collectors.toList());

        users.add(userToSave);
        saveUsers(users);
    }

    /**
     * Tenta fazer login procurando o utilizador na lista.
     */
    public User login(String username, String password) throws IllegalArgumentException, IOException {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Username and password are required.");
        }

        List<User> users = loadUsers();

        // Procura o utilizador pelo username
        Optional<User> match = users.stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(username.trim()))
                .findFirst();

        if (match.isEmpty()) {
            throw new IllegalArgumentException("User not found.");
        }

        User user = match.get();
        if (!user.verifyPassword(password)) {
            throw new IllegalArgumentException("Invalid password.");
        }

        return user;
    }

    /**
     * Regista um novo utilizador e atualiza o ficheiro users.json.
     */
    public User register(String username, String password, LocalDate dateOfBirth,
                         double weight, double height, List<String> fitnessGoals) throws IllegalArgumentException, IOException {

        if (username == null || username.isBlank()) throw new IllegalArgumentException("Username required.");
        if (password == null || password.length() < 3) throw new IllegalArgumentException("Password too short.");

        List<User> users = loadUsers();

        // Verifica duplicados
        boolean exists = users.stream()
                .anyMatch(u -> u.getUsername().equalsIgnoreCase(username.trim()));

        if (exists) {
            throw new IllegalArgumentException("Username '" + username + "' is already taken.");
        }

        // Cria o novo utilizador com um ID único (UUID)
        // (Ou podes usar o username como ID se preferires, mas UUID é mais seguro para o futuro)
        String userId = UUID.randomUUID().toString();
        User newUser = new User(userId, username.trim(), password, dateOfBirth, weight, height, fitnessGoals);

        // Adiciona à lista e grava tudo
        users.add(newUser);
        saveUsers(users);

        return newUser;
    }
}