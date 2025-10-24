
## 1. Team

| Name | Email |
|------|------------|
| Eylül Ates | a2025114252@isec.pt |
| Eduardo Jesus | a2023112187@isec.pt |
| José Tôco | a2023141186@isec.pt |
| David Santos | a2022135712@isec.pt |
| Duarte Góis | a2022136610@isec.pt |

## 2. Vision & Scope

### 2.1 Problem Statement

### Project Background
The goal of the application is to allow users to manage their workout routine in a convenient way, as well as keep track of training routine progress.

### Stakeholders    
Product Owner: Responsible for defining product vision and prioritizing features based on user needs
Development Team: Five computer science students from ISEC responsible for designing, developing, and testing the application
End Users: Fitness enthusiasts ranging from beginners to advanced athletes who want to track and optimize their training
Fitness Professionals: Potential future stakeholders who may use the platform to create and share workout programs

### Users
Beginner Athletes: New to fitness who need guidance and structured workout plans with detailed exercise instructions
Intermediate Athletes: Regular gym-goers who want to track their progress and ensure consistent improvement
Advanced Athletes: Experienced fitness enthusiasts who require detailed metrics, custom workout designs, and performance analytics
Casual Users: Individuals looking to maintain general fitness with simple workout logging and basic progress tracking

### 2.2 Vision & Scope of the solution

### Vision Statement

The user should be able to create their own workout sessions, specifying which exercises they will do for each session. The application should also incorporate the latest generative AI for personalized training routine suggestions, giving the user full control of their own training regimen.

Additionally, the application should feature informative graphs to help the user keep track of their progress and adjust their routine as needed. In the future, nutritional plans and recommendations, as well as features like calorie tracking, may also be implemented.


#### List of Features

- **Training Routine Customization** - User should have full control of how they want to train, from scheduling to training workout design
- **Exercise Library** - User can create their own routines using a built-in exercise library or add a new exercise to the existing exercise collection
- **Data-driven Progress Tracking** - Monitor progress using metrics like volume, intensity and training frequency over a period of time, complete with graphs for visual representation
- **AI-Assisted Workout Plan** - User has the option to request a personalized workout plan from an external AI bot, given their personal goals and needs

### Features that will not be developed
 - **Nutrition & Meal Planning** – personalized diet recommendations and calorie tracking
 - **Wearable Integration** – sync data from smartwatches or fitness trackers
 - **Personal Trainer Interaction** – direct communication or plan sharing with PTs
 - **Nutritionist Interaction** – consultations and nutrition feedback through the app

### Assumptions
 - Users have basic smartphone or computer literacy
 - Users have access to a stable internet connection for AI features and data synchronization
 - Users are physically capable of performing exercises (no medical restrictions)
 - Exercise library data will be initially populated from a reliable fitness database
 - Users are motivated to track their workouts consistently
 - Users will provide accurate personal information for personalized recommendations

## 3. Requirements

### 3.1 Use Cases
![Use Case Diagram](img/usecase.jpg)

### 3.2 Mockups
![Mockup 1](img/mockup.jpeg)
![Mockup 2](img/mockup1.jpeg)
![Mockup 3](img/mockup2.jpeg)
![Mockup 4](img/mockup3.jpeg)
![Mockup 5](img/mockup4.jpeg)

## 4. Definition of done
The following are a list of criteria to consider a User Story as 'done':
 - All subtasks must be completed and tested
 - Merge request to QA - ready for acceptance test
 - Accepted by the QA
 - Code merged to main


## 5. Architecture and Design

### 5.1 Domain Model
![Domain Model](img/domainDiagram.jpg)

### 5.2 Sequence Diagram

An example sequence diagram for one of the use cases mentioned in the use case diagram.

![Create Workout](img/sequenceDiagram.png)

# 7. Pre-Game
## Sprint 0 Plan
**Goal**: Setup the project foundation to start delivering value from Sprint 1
**Dates**: from 07/Oct to 22/Oct, 2 weeks
**Sprint 0 Backlog**:
    - Task1 - Define SCRUM roles for sprint 0/1
    - Task2 - Consolidate Architecture and Design
    - Task3 - Write a couple of working prototypes for the intended app
    - Task4 - Write User Stories
    - Task5 - Write DoD
    - Task6 - Plan Sprint 1


# 9. Increments
## 9.1 Sprint 1
**Sprint Plan**
    - **Goal**: Write and test data model
    - **Dates**: from 20/Oct to 03/Nov, 2 weeks
    - **Team capacity**: 40h
    - **Roles**:
        - Product Owner: José Toco
        - Scrum Master: Eduardo Jesus
        - QA Engineer: Eylul Ates
        - Developers: David Santos, Duarte Góis
    - **To do**:
        - Task2 - Consolidate Architecture and Design
        - Task8 - Implement data model
        - Task9 - Implement LLM Training Plan Request
        - Task10 - Test data model
        - Task11 - Plan Sprint 2
    - **Story Points**: No User Stories will be finalized
