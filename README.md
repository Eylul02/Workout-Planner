# FitTrack

## Contents

- [1. Team](#team)
- [2. Vision and Scope](#vision-and-scope)
    - [2.1 Problem Statement](#problem-statement)
        - [Project Background](#project-background)
        - [Stakeholders](#stakeholders)
        - [Users](#users)
    - [2.2 Vision and Scope of the solution](#vision-and-scope-of-the-solution)
        - [Vision Statement](#vision-statement)
        - [List of Features](#list-of-features)
        - [Features that will not be developed](#features-that-will-not-be-developed)
        - [Assumptions](#assumptions)
- [3. Requirements](#requirements)
    - [3.1 Use Cases](#use-cases)
    - [3.2 Mockups](#mockups)
- [4. Definition of Done](#dod)
- [5. Architecture and Design](#architecture-and-design)
    - [Domain Model](#domain-model)
    - [Sequence Diagram](#sequence-diagram)
- [7. Pre-Game](#pre-game)
    - [7.1 Sprint 0](#sprint-0)
- [8. Release Plan](#8-release-plan)
  - [8.1 Release 1](#81-release-1)
  - [8.2 Release 2](#82-release-2)
- [9. Increments](#9-increments)
  - [9.1 Sprint 1](#91-sprint-1)
  - [9.2 Sprint 2](#92-sprint-2)
  - [9.3 Sprint 3](#93-sprint-3)
  - [9.4 Sprint 4](#94-sprint-4)


## Team

| Name | Email |
|------|------------|
| Eylül Ates | a2025114252@isec.pt |
| Eduardo Jesus | a2023112187@isec.pt |
| José Tôco | a2023141186@isec.pt |
| David Santos | a2022135712@isec.pt |
| Duarte Góis | a2022136610@isec.pt |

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

## 3. Requirements

### 3.1 Use Cases
![Use Case Diagram](img/usecase.jpg)


## 4. Definition of done

In order to complete a User Story:
1. All tasks done:
  - CI – built, tested (Junit)
  - Push to DEV - ready for review
2. Approved by team
  - Merge request to QA - ready for acceptance test
3. Accepted by the QA
4. Code merged to main


### Mockups
![Mockup 1](img/mockup.jpeg)
![Mockup 2](img/mockup1.jpeg)
![Mockup 3](img/mockup2.jpeg)
![Mockup 4](img/mockup3.jpeg)
![Mockup 5](img/mockup4.jpeg)

## 5. Architecture and Design

### Domain Model
![Domain Model](img/domainDiagram.jpg)

### 4. Sequence Diagram

An example sequence diagram for one of the use cases mentioned in the use case diagram.

![Create Workout](img/sequenceDiagram.png)

## 7. Pre-Game

### Sprint 0 Plan
- **Goal:** Setup the project foundation to start delivering value from Sprint 1
- Dates: from 07/Oct to 22/Oct, 2 weeks
- Sprint 0 Backlog:
    - Task1 - Define SCRUM roles for sprint 0/1
    - Task2 - Consolidate Architecture and Design
    - Task3 - Write a couple of working prototypes for the intended app
    - Task4 - Write User Stories
    - Task5 - Write DoD
    - Task6 - Plan Sprint 1

## 8. Release Plan

### 8.1 Release 1
- **Goal**: MVP 
- Date: 03/Nov
- Release: V1.0


### 8.2 Release 2
- **Goal**: Final Release
- Date: 22/Dec
- Release: V2.0

## 9. Increments

    ### 9.1 Sprint 1
    ##### Sprint Plan

    - Goal: Implement data model
    - Dates: from 20/Oct to 03/Nov, 2 weeks
    - Team capacity = 40 hours (2 Weeks * 5 Team Elements * 4 Hours/Week)
    - Roles:
      - Product Owner: José Tôco
      - Scrum Master: Eduardo Jesus
      - QA Engineer: David Santos

    - To do: 
     
    - Story Points: 
    - Analysis: 
    - Sprint plan: 
    
    ### 9.2 Sprint 2
    ##### Sprint Plan

    - Goal: MVP Release
    - Dates: from 04/nov to 17/nov, 2 weeks
    - Team capacity = 40 hours (2 Weeks * 5 Team Elements * 4 Hours/Week)
    - Roles:
      - Product Owner: 
      - Scrum Master: 
      - QA Engineer: 

    - To do: 
         
    - Story Points: 
    - Analysis: 
    - Sprint plan: 
    
    ### 9.3 Sprint 3
    ##### Sprint Plan

    - Goal: Unit Testing, Risk Plan
    - Dates: from 17/nov to 01/Dec, 2 weeks
    - Team capacity = 40 hours (2 Weeks * 5 Team Elements * 4 Hours/Week)
    - Roles:
      - Product Owner: 
      - Scrum Master: 
      - QA Engineer: 

    - To do: 
         
    - Story Points: 
    - Analysis: 
    - Sprint plan: 
    
***

