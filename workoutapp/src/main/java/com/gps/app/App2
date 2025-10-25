
package com.gps.app;
import workout_data.Exercise;
import workout_data.ExerciseCategory;
import workout_data.ExerciseLibrary;

/*
Example of Gemini API call:
// import com.google.genai.Client;
// import com.google.genai.types.GenerateContentResponse;
//        Client client = new Client();
//        GenerateContentResponse response =
//        client.models.generateContent(
//            "gemini-2.5-flash",
//            "Hi what is a cat?",
//            null);
//        System.out.println(response.text());
//        client.close();
*/ 

public class App 
{
    public static void main( String[] args )
    {
		  // Load up all the exercises in exercise_library.json and print their names
	    ExerciseLibrary el = new ExerciseLibrary("exercise_library.json");
		  el.getAllExercises().stream().forEach(x -> System.out.println(x.getName()));
    }
}
