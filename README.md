# FitTrack

## Contents

- [Team](#team)
- [Vision and Scope](#vision-and-scope)
    - [Problem Statement](#problem-statement)
        - [Project Background](#project-background)
        - [Stakeholders](#stakeholders)
        - [Users](#users)
    - [Vision and Scope of the solution](#vision-and-scope-of-the-solution)
        - [Vision Statement](#vision-statement)
        - [List of Features](#list-of-features)
        - [Features that will not be developed](#features-that-will-not-be-developed)
        - [Assumptions](#assumptions)
- [Requirements](#requirements)
    - [Use Cases](#use-cases)
    - [Mockups](#mockups)
- [Definition of Done](#dod)
- [Architecture and Design](#architecture-and-design)
    - [Domain Model](#domain-model)
    - [Sequence Diagram](#sequence-diagram)
- [Risk Plan](#risk-plan)
- [Pre-Game](#pre-game)
    - [Sprint 0](#sprint-0)
- [Release Plan](#release-plan)
  - [Release 1](#release-1)
  - [Release 2](#release-2)
- [Increments](#increments)
  - [Sprint 1](#sprint-1)
  - [Sprint 2](#sprint-2)
  - [Sprint 3](#sprint-3)
  - [Sprint 4](#sprint-4)

## Team

| Name | Email |
|------|------------|
| Eylül Ateş | a2025114252@isec.pt |
| José Tôco | a2023141186@isec.pt |
| David Santos | a2022135712@isec.pt |
| Duarte Góis | a2022136610@isec.pt |

***

## Vision and Scope

### Problem Statement

#### Project Background
The goal of the application is to allow users to manage their workout routine in a convenient way, as well as keep track of training routine progress.

#### Stakeholders    
Product Owner: Responsible for defining product vision and prioritizing features based on user needs
Development Team: Five computer science students from ISEC responsible for designing, developing, and testing the application
End Users: Fitness enthusiasts ranging from beginners to advanced athletes who want to track and optimize their training
Fitness Professionals: Potential future stakeholders who may use the platform to create and share workout programs

#### Users
In order of target audience:
Intermediate Athletes: Regular gym-goers who want to track their progress and ensure consistent improvement
Advanced Athletes: Experienced fitness enthusiasts who require detailed metrics, custom workout designs, and performance analytics
Beginner Athletes: New to fitness who need guidance and structured workout plans with detailed exercise instructions
Casual Users: Individuals looking to maintain general fitness with simple workout logging and basic progress tracking

### Vision and Scope of the solution

#### Vision Statement

The user should be able to create their own workout sessions, specifying which exercises they will do for each session. The application should also incorporate the latest generative AI for personalized training routine suggestions, giving the user full control of their own training regimen.

Additionally, the application should feature informative graphs to help the user keep track of their progress and adjust their routine as needed.

#### List of Features

- **Training Routine Customization** - User should have full control of how they want to train, from scheduling to training workout design
- **Exercise Library** - User can create their own routines using a built-in exercise library or add a new exercise to the existing exercise collection
- **Data-driven Progress Tracking** - Monitor progress using metrics like volume, intensity and training frequency over a period of time, complete with graphs for visual representation
- **AI-Assisted Workout Plan** - User has the option to request a personalized workout plan from an external AI bot, given their personal goals and needs

#### Features that will not be developed
 - **Nutrition & Meal Planning** – personalized diet recommendations and calorie tracking
 - **Wearable Integration** – sync data from smartwatches or fitness trackers
 - **Personal Trainer Interaction** – direct communication or plan sharing with PTs
 - **Nutritionist Interaction** – consultations and nutrition feedback through the app

#### Assumptions
 - Users have basic desktop and computer literacy
 - Users have access to a stable internet connection for AI features and data synchronization
 - Users are physically capable of performing exercises (no medical restrictions)
 - Exercise library data will be initially populated from a reliable fitness database
 - Users are motivated to track their workouts consistently
 - Users will provide accurate personal information for personalized recommendations

***

## Requirements

### Use Cases
![Use Case Diagram](img/usecase.jpg)

***

## Definition of done

In order to complete a User Story:
1. All tasks done:
  - CI – built, tested (Junit)
  - Push to DEV - ready for review
2. Approved by team
  - Merge request to QA - ready for acceptance test
3. Accepted by the QA
4. Code merged to main

### Mockups

#### Dashboard
![Mockup 1](img/mockup.jpeg)

***

#### Workout Library
![Mockup 2](img/mockup1.jpeg)

***

#### Workout History
![Mockup 3](img/mockup2.jpeg)

***

#### Progress/Goals
![Mockup 4](img/mockup3.jpeg)

***

#### Profile
![Mockup 5](img/mockup4.jpeg)

***

## Architecture and Design

### Domain Model
![Domain Model](img/domainDiagram.jpg)

### Sequence Diagram

An example sequence diagram for one of the use cases mentioned in the use case diagram.

![Create Workout](img/sequenceDiagram.png)

***

## Risk Plan

### Success Threshold

The project will be considered a failure if:

- The essential functionalities (e.g., User Login, Exercise Library, Workout Logging) classified as “Must” features are not completed or crash during the final presentation.
- The data persistence system (JSON files) fails, causing loss of user data or application state during the demo.
- The application cannot be built or run on the evaluation machine due to dependency or environment issues.

The project will be considered a success if:

- By the final delivery date, all "Must" and most "Should" features (like Statistics and Goals) are fully implemented and integrated.
- The application runs smoothly without critical bugs (e.g., UI freezes, crashes) during the demonstration.
- The "AI" Training Plan generator produces logical and valid workout routines.
- The team manages to merge all individual branches into dev/main successfully without losing code.


### Risk List

- RSK1 – PxI: 5x5 = 25
  - Risk: Merge conflicts and version control issues might lead to code loss and integration delays Since the team is working on separate features (Login, Goals, Statistics) simultaneously and modifying common files (like App.java or User.java), there is a very high risk of complex merge conflicts. This can lead to lost work, broken builds, and significant time spent fixing Git issues instead of developing features.
  - Impact: 5
  - Probability: 5
  - Risk Score: 25

- RSK2 - PxI: 3x5 = 15
  - Risk: Data persistence via local JSON files might result in data corruption or inconsistencies The application relies on local JSON files (users.json, workouts.json) instead of a database. If the application crashes while writing, or if concurrent controllers try to access the files, the data might become corrupted or unreadable, rendering the app unusable.
  - Impact: 5
  - Probability: 3
  - Risk Score: 15

- RSK3 - PxI: 3x4 = 12
  - Risk: JavaFX UI complexity might cause delays in delivering a responsive interface The team might face difficulties with JavaFX specificities, such as updating the UI dynamically (e.g., refreshing the Goal list after a workout) or managing Scene transitions. This could result in a "stale" interface that requires restarting to show updates, negatively affecting the user experience.
  - Impact: 4
  - Probability: 3
  - Risk Score: 12

- RSK4 – PxI: 2x4 = 8
  - Risk: The "AI" Training Plan logic might be too complex to implement within the timeframe Creating a truly intelligent training plan generator that considers all user parameters (fitness level, equipment, goals) might be algorithmically challenging. There is a risk of spending too much time on this feature and ending up with a basic randomizer that doesn't add value.
  - Impact: 4
  - Probability: 2
  - Risk Score: 8

### Mitigation Actions (For risks >= 15)

- RSK2 – Git Conflicts

    - Minimization Strategy – Strict Branching Policy: Implement a strict Git Flow where work is done in feature branches (feature/xxx). No direct commits to dev.

    - Contingency Plan – Manual Backup Routine: Before any major merge (like the one we just did), team members must create a physical backup (copy/paste) of their working directory. If a merge destroys the code, the team can revert to the backup and perform a manual integration file-by-file.

- RSK3 - Data Persistence

    - Minimization Strategy – Singleton Data Manager: Ensure that all file read/write operations go through a single synchronized Controller or Data Access Object (e.g., JacksonSingleton or a specific DataManager) to prevent concurrent access issues.

    - Contingency Plan – Load-On-Startup / Save-On-Change: Load all data into memory (Lists/Maps) at application startup and rewrite the full JSON file only when specific actions occur (like "Save" or "Finish Workout"), rather than keeping file streams open.

***

## Pre-Game

### Sprint 0 Plan
- **Goal:** Setup the project foundation to start delivering value from Sprint 1
- Dates: from 07/Oct to 20/Oct, 2 weeks
- Roles:
  - Product Owner: Eduardo Jesus
  - Scrum Master: Duarte Gois​
  - QA Engineer: José Tôco
  - Developers: David Santos / Eylül Ateş

- Sprint 0 Backlog:
  - [Task1 - Define SCRUM roles for sprint 0/1](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/3 "Define SCRUM roles for sprint 0/1")
  - [Task2 - Consolidate Architecture and Design](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/4 "Consolidate Architecture and Design")
  - [Task3 - Write a couple of working prototypes for the intended app](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/5 "Write a couple of working prototypes for the intended app")
  - [Task4 - Write User Stories](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/16 "Write User Stories")
  - [Task5 - Write DoD](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/9 "Write DoD")
  - [Task6 - Plan Sprint 1](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/10 "Plan Sprint 1")

***

## Release Plan

### Release 1
- **Goal**: MVP 
- Date: 03/Nov
- Release: V1.0


### Release 2
- **Goal**: Final Release
- Date: 22/Dec
- Release: V2.0

***

## Increments

### Sprint 1

##### Sprint Plan

- Goal: Implement data model
- Dates: from 20/Oct to 03/Nov, 2 weeks
- Team capacity = 40 hours (2 Weeks * 5 Team Elements * 4 Hours/Week)
- Roles:
  - Product Owner: José Tôco
  - Scrum Master: Eduardo Jesus
  - QA Engineer: David Santos
  - Developers: Eylül Ateş / Duarte Gois

- Sprint 1 Backlog:
  - [US02 - Add exercise to library](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/26 "Add exercise to library")
  - [Task 8 - Implement data model](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/37 "Implement data model")
  - [Task 12 - Fix Product Backlog](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/42 "Fix Product Backlog")
  - [Task 14 - View - Exercise Library](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/48 "View - Exercise Library")
  
- Story Points: 
- Analysis: 

### Sprint 2

##### Sprint Plan

- Goal: MVP Release
- Dates: from 03/nov to 17/nov, 2 weeks
- Team capacity = 40 hours (2 Weeks * 5 Team Elements * 4 Hours/Week)
- Roles:
  - Product Owner: David Santos
  - Scrum Master: José Tôco​
  - QA Engineer: Eduardo Jesus​
  - Developers: Eylül Ateş / Duarte Gois

- Sprint 2 Backlog: 
  - [US01 - Add new workout](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/24 "Add new workout")
  - [US03 - Mark workout as complete](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/27 "Mark workout as complete")
  - [US05 - View workout history/calendar](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/29 "View workout history/calendar")
  - [US06 - LLM API Request](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/30 "LLM API Request")
  - [US14 - View progress](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/25 "View progress")
  - [Task 13 - View - Workout Calendar](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/49 "View - Workout Calendar")
  - [Task 16 - View - Display Statistics](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/50 "TView - Display Statistics")
  - [Task 20 - AI Plan not added to Workout Calendar](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/52 "AI Plan not added to Workout Calendar")
  - [Task 21 - Remove multiple threads working at the same time](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/53 "Remove multiple threads working at the same time")
  - [Task 22 - View - navigation on the calendar](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/54 "View - navigation on the calendar")
  - [Task 23 - Get a better prompt, to avoid crashes](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/55 "Get a better prompt, to avoid crashes")
  - [Task 24 - Turn time exercises in seconds and not reps]( "Turn time exercises in seconds and not reps")
      
- Story Points: 
- Analysis: 

### Sprint 3

##### Sprint Plan

- Goal: Unit Testing, Risk Plan
- Dates: from 17/nov to 01/Dec, 2 weeks
- Team capacity = 40 hours (2 Weeks * 5 Team Elements * 4 Hours/Week)
- Roles:
  - Product Owner: Duarte Gois
  - Scrum Master: David Santos
  - QA Engineer: Eylül Ateş
  - Developers: José Tôco​ / Eduardo Jesus​

- Sprint 3 Backlog: 
  - [US08 - Set goals](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/32 "Set goals")
  - [US09 - Cancel a workout](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/33 "Cancel a workout")
  - [US10 - Notifications of upcoming workouts](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/34 "Notifications of upcoming workouts")
  - [US13 - Multiple User Support](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/58 "Multiple User Support")
  - [Task 25 - Create a user login/regitration](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/59 "Create a user login/regitration")
  - [Task 26 - Fix Calendar Date Picker Localization](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/60 "Fix Calendar Date Picker Localization")
  - [Task 27 - Fix Application UI Blocking Behavior](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/61 "Fix Application UI Blocking Behavior")
  - [Task 28 - Update Application Startup Flow, create "Home" Page](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/62 "Update Application Startup Flow, create Home page")
  - [Task 29 - Add Alphabetical Sorting to Exercise Library](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/63 "Add Alphabetical Sorting to Exercise Library")
  - [Task 30 - Implement Exercise Deletion with Confirmation](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/64 "Implement Exercise Deletion with Confirmation")
  - [Task 31 - Create Settings Page Skeleton](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/65 "Create Settings Page Skeleton")
  - [Task 33 - Unit Testing](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/67 "Unit Testing")
  - [Task 34 - Develop Risk Plan](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/68 "Develop Risk Plan")
  - [Task 37 - Update ReadMe](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/71 "Update ReadMe")
      
- Story Points: 
- Analysis: 

### Sprint 4

##### Sprint Plan

- Goal: Empower users to visualize their fitness evolution with advanced analytics and exercise charts, while granting full control over their personal profile, app settings, and data privacy.
- Dates: from 01/nov to 15/Dec, 2 weeks
- Team capacity = 32 hours (2 Weeks * 4 Team Elements * 4 Hours/Week)
- Roles:
  - Product Owner: José Tôco
  - Scrum Master: Eylül Ateş
  - QA Engineer: Duarte Gois
  - Developers: ​​David Santos

- Sprint 4 Backlog: 
  - [US07 - Edit previously logged workout](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/31 "Edit previously logged workout")
  - [US11 - Mark exercises as favorite](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/35 "Mark exercises as favorite")
  - [US12 - Add notes to completed workout](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/36 "Add notes to completed workout")
  - [US15 - Sophisticated Progress Tracking](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/57 "Sophisticated Progress Tracking")
  - [US16 - User Profile Management (Backend Integration)](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/72 "User Profile Management (Backend Integration)")
  - [US17 - Data Management & Privacy (Delete Account)](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/74 "Data Management & Privacy (Delete Account)")
  - [Task 32 - Improve Application Responsiveness and Calendar Layout](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/66 "Improve Application Responsiveness and Calendar Layout")
  - [Task 33 - Implement Settings Persistence](https://gitlab.com/gps2526_g15/gps-2526-assignment/-/issues/73 "Implement Settings Persistence")
      
- Story Points: 
- Analysis: 