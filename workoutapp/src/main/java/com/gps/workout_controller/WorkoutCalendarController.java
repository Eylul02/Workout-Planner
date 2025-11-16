package com.gps.workout_controller;

import com.gps.workout_data.Workout;
import com.gps.workout_data.WorkoutCalendar;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.time.DayOfWeek;
import com.gps.workout_view.WorkoutCalendarPanel;
import java.time.LocalTime; // <-- ADICIONA ESTA LINHA


public class WorkoutCalendarController {
    private final WorkoutCalendar workoutCalendar;
    private WorkoutCalendarPanel view; // Referência à View

    public WorkoutCalendarController(WorkoutCalendar workoutCalendar) {
        this.workoutCalendar = workoutCalendar;

        // --- CÓDIGO DE TESTE TEMPORÁRIO (AGORA CORRETO) ---

        // 1. Cria um workout usando o NOVO construtor
//        Workout testWorkout = new Workout(
//                "Treino de Teste",    // name
//                LocalDate.now(),      // scheduledDate
//                LocalTime.of(10, 0)   // scheduledTime (10:00)
//        );

        // 2. Adiciona ao calendário e salva
//        workoutCalendar.addWorkout(testWorkout);
//        System.out.println(">>> WORKOUT DE TESTE ADICIONADO <<<");
        // --- Fim do DEBUG ---
    }

    /**
     * Obtém todos os workouts para uma semana específica.
     * A semana é definida de Segunda a Domingo.
     * @param dateInWeek Qualquer data dentro da semana que queres consultar.
     * @return Uma lista de workouts agendados para essa semana.
     */
    public List<Workout> getWorkoutsForWeek(LocalDate dateInWeek) {
        // Encontra a Segunda-feira (start) e o Domingo (end) dessa semana
        LocalDate startOfWeek = dateInWeek.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate endOfWeek = dateInWeek.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));

        return workoutCalendar.getWorkoutsInRange(startOfWeek, endOfWeek);
    }

//    public void addWorkout(Workout workout) {
//        workoutCalendar.addWorkout(workout);
//    }

    public void addWorkout(Workout workout) {
        // 1. Salva o workout no modelo
        workoutCalendar.addWorkout(workout);

        // 2. Notifica a View para se atualizar
        if (view != null) {
            view.refreshView();
        } else {
            System.err.println("Controller: View not defined, cannot update.");
        }
    }

    public void setView(WorkoutCalendarPanel view) {
        this.view = view;
    }

    public void notifyUpdate() {
        // 1. Save the updated calendar state
        // (Assumes the Workout object was modified by reference)
        workoutCalendar.saveToFile();

        // 2. Notifica a View para se atualizar
        if (view != null) {
            view.refreshView();
        } else {
            System.err.println("Controller: View not defined, cannot update.");
        }
    }
    // Podes adicionar mais métodos conforme necessário
    // public void addWorkoutToCalendar(Workout workout) {
    //    workoutCalendar.addWorkout(workout);
    // }
}
