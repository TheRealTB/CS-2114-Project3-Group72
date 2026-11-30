
# The Waiting Game

**CS 2114 — Project 3: Deliverable 5 — Final Build & Lightning Demo**  
**Group 72**  
**Team Members:** Tyler Berry, Caroline Collier, Megha Dabbeeru, Essan Salem

## Project Overview

The Waiting Game is a Java Swing emergency-room triage simulation where players act as an emergency-room clerk. Players review arriving patients' symptoms and illnesses, then decide whether to deny admission, admit them normally, or admit them as priority patients.

Players earn or lose points depending on their decisions. Admitted patients enter a waiting queue and can be selected for treatment. Each patient also has a time limit, so players must make decisions before patients leave the waiting room.

Our project follows the Model-View-Controller (MVC) architecture:

- **Model:** `Patient`, `PatientQueue`, `Node`, and `ScoreManager` handle patient information, classification, treatment validation, queue operations, and scoring. `Save` contains saving and loading methods.
- **View:** `GameView` displays the graphical interface, incoming patients, waiting queue, treatment options, messages, and current score.
- **Controller:** `MainMenu` connects the GUI to the model and manages game state, patient admission, treatment, and timers.

## How to Compile and Run

### Running the Game

1. Clone or download the project repository.
2. Open the project in **Eclipse**.
3. Make sure the `Patient Generator` data file is located in the project's working directory.
4. Ensure the Java files are inside the `waitingGame` package.
5. Open `GameView.java`.
6. Right-click and select **Run As → Java Application**.
7. The graphical interface will open, allowing the player to begin making patient admission decisions.

### How to Play

1. Review the information displayed for the incoming patient.
2. Choose **Deny Patient**, **Admit Patient**, or **Admit Priority Patient**.
3. Earn or lose points depending on whether the admission decision was appropriate.
4. Admitted patients enter the waiting queue.
5. Select **Treat Next Patient** to begin treating a waiting patient.
6. Choose one of the three available treatments.
7. Continue admitting and treating patients while monitoring their remaining time.
8. The game ends when the player's score reaches the game-over threshold.

### Running the JUnit Tests

1. Open the project in **Eclipse**.
2. Make sure the required JUnit libraries are included in the build path.
3. Navigate to the `waitingGame` package.
4. Right-click a test class and select **Run As → JUnit Test**.
5. Review the results in Eclipse's JUnit window.

The project includes the following test files:

- `PatientTest.java`
- `PatientQueueTest.java`
- `MainMenuTest.java`
- `SaveTest.java`
- `ChoiceValidatorTest.java` (from the original validation implementation)

Most of our tests use JUnit 5, while `MainMenuTest.java` uses JUnit 4 in the version reviewed.

These tests allow us to examine different parts of our model independently from the graphical interface.

## What We Built

Our program includes the following features:

- Patient generation using information from the `Patient Generator` data file.
- Patient classification based on criticality.
- Three admission decisions: Deny, Admit, and Priority Admit.
- A linked waiting queue with normal and priority admission.
- Scoring based on admission decisions.
- Patient treatment selection and scoring.
- A timer that tracks how long patients have been waiting.
- Automatic removal of patients whose time has expired.
- Game-over functionality based on the player's score.
- A graphical interface built using Java Swing.
- Saving and loading methods in `Save.java`.

### Model-View-Controller Design

Our program separates the responsibilities of the model, view, and controller.

**Model:**

- `Patient` stores patient information and handles classification, admission scoring, and treatment validation.
- `PatientQueue` manages the waiting queue through linked nodes.
- `Node` provides the structure used by the queue.
- `ScoreManager` tracks and updates the player's score.
- `Save` provides methods for saving and loading game information.

**View:**

- `GameView` displays the user interface.
- It contains buttons for admission decisions, treatment choices, and starting a new game.
- It refreshes the displayed waiting queue, patient details, and score.
- It uses a Swing timer to request patient expiration checks.

**Controller:**

- `MainMenu` connects the graphical interface to the model.
- It coordinates patient generation, admission, treatment, and scoring.
- It tracks patient admission times and removes expired patients.
- It manages the game's current state and game-over conditions.

This separation allows the model to operate without relying on the graphical interface.

## Changes From Our Original Specification

Throughout development, our group made several changes from the original specification.

### Changes to Patient Validation

Originally, we planned to use a separate `ChoiceValidator` class to check patient priority values and admission decisions.

As development continued, we moved admission scoring and validation responsibilities into the `Patient` class. The final implementation uses `Patient.classifyPatient()` and `Patient.validateScore()` to determine how a patient's criticality relates to the player's decision.

This change made it easier for the controller to work directly with patient information when calculating scores.

### Changes to Patient Priority

Our original specification represented priority using integers.

In the final implementation, the graphical interface uses choices such as `"Deny"`, `"Admit"`, and `"PriorityAdmit"`.

The controller then determines whether the patient should be placed into the regular queue or the priority queue.

This required changes to how the GUI, controller, and model communicated with each other.

### Changes to the GUI

Our graphical interface changed significantly from the original design.

We expanded the interface to display three main areas:

- Incoming patient information and admission decisions.
- The waiting list and information about selected patients.
- The patient currently receiving treatment and available treatment options.

We also added event listeners, score updates, and automatic patient expiration checks.

These changes made the interface easier to use and supported additional gameplay features.

## D4 Change Feature: Patient Expiration Timer

Our Deliverable 4 change feature is the **Patient Expiration Timer**.

This feature introduces a time limit for patients who have been admitted into the waiting queue.

### How It Works

1. Each patient has a time limit determined by their criticality.
2. When a patient enters the waiting queue, `MainMenu` records their admission time.
3. `MainMenu.checkTimeExpired()` checks how long each patient has been waiting.
4. When a patient's time expires, the patient is removed from the queue.
5. `GameView` uses a Swing timer to check for expired patients every second.
6. When a patient expires, the waiting list refreshes and a message appears in the interface.

### Why We Chose This Feature

Our original Deliverable 3 proposal identified **Skip and Requeue a Patient** as our planned change feature.

However, we decided to implement the patient expiration timer instead because we felt it would make the emergency-room simulation more realistic and challenging.

The timer introduces urgency by requiring players to admit and treat patients before their time expires.

### How the Feature Affected Our Design

Adding the patient expiration timer required changes across multiple classes:

| Class | Changes |
|---|---|
| `Patient.java` | Stores each patient's time limit and provides `getTime()`. |
| `MainMenu.java` | Records admission times, checks for expired patients, and removes them from the queue. |
| `PatientQueue.java` | Supports removing a specific patient when their time expires. |
| `GameView.java` | Uses a Swing timer to check for expired patients and refresh the interface. |

This feature helped us understand why separation of concerns is important.

Instead of placing all the timer functionality inside the GUI, we kept the main expiration logic in the controller and used the view to display the results.

If we redesigned the program, we would consider separating time tracking into its own class to make the functionality easier to test and modify.

## MVP and Stretch Goals

### MVP Features

Our planned MVP includes:

- Patient generation and classification.
- Patient admission decisions.
- Regular and priority waiting queues.
- Admission scoring.
- Patient treatment selection.
- Treatment scoring.
- Saving and loading game information.
- Graphical interface integration.

The `Save` class includes saving and loading methods. However, saving and loading through the graphical interface has not been verified in the provided final code.

### Stretch Goals

**Unfinished stretch goals:**

- Skip and requeue a patient.
- Additional department queues.

We decided to focus on completing the main gameplay features and implementing the patient expiration timer rather than adding these additional features.

The patient expiration timer is classified as our D4 change feature rather than a separate stretch goal.

## Testing and Error Handling

Throughout development, we created JUnit tests to check individual classes and their behavior.

Our tests cover several areas of the program:

- Patient generation and classification.
- Patient admission and scoring logic.
- Queue operations and priority ordering.
- Validation of normal, boundary, and invalid inputs.
- Controller behavior.
- Saving and loading methods.

We also included error handling in the program.

For example:

- The queue handles empty dequeue and peek operations by returning `null`.
- Queue insertion methods ignore null patients.
- The controller checks for null patients before performing certain operations.
- The controller prevents certain actions after the game has ended.
- The `Patient` class provides default patient information if the data file cannot be opened.

The code includes patient expiration logic, but the tests reviewed do not include a dedicated test for `MainMenu.checkTimeExpired()`.

The final JUnit suite should be run against the submitted version of the project to confirm that all tests pass.

## What We Learned About Separation of Concerns

At the beginning of the project, our understanding of separation of concerns was mainly about dividing responsibilities between different classes.

As development continued, we learned that separating responsibilities also means carefully managing how classes communicate with each other.

For example, keeping patient information and queue operations separate from the GUI allowed us to develop and test those classes without needing the entire application to run.

However, MVC also created challenges when connecting the different classes together.

Changes to method signatures, priority representations, and patient information sometimes required updates in other classes.

The patient expiration timer showed us how a new feature can affect multiple parts of the program.

If we started over, we would establish clearer method signatures and class responsibilities earlier to make integration and future changes easier.

## Final Attribution

The following table lists the team members responsible for each class and test file and their contributions.

| Class / Test File | Contributor | Contribution |
|---|---|---|
| `Patient.java` | Tyler Berry | Implemented and revised patient generation, classification, treatment options, and patient information. |
| `PatientTest.java` | Tyler Berry | Created unit tests for patient generation, classification, and scoring behavior. |
| `PatientQueue.java` | Megha Dabbeeru | Implemented and revised the linked waiting queue and priority operations. |
| `PatientQueueTest.java` | Megha Dabbeeru | Created tests for queue behavior, ordering, and edge cases. |
| `Node.java` | Megha Dabbeeru | Implemented the linked-node structure used by the queue. |
| `ChoiceValidator.java` | Essan Salem | Logic moved to the Patient class. Developed the original validation logic for patient criticality and priority decisions. |
| `ChoiceValidatorTest.java` | Essan Salem | Logic moved to the PatientTest class. Created validation tests covering normal inputs, boundary values, and invalid inputs. |
| `MainMenu.java` | Caroline Collier | Implemented the controller, game-state management, admission handling, treatment coordination, and timer tracking. |
| `MainMenuTest.java` | Caroline Collier | Created unit tests for controller behavior and game operations. |
| `ScoreManager.java` | Megha Dabbeeru | Implemented score tracking and score updates. |
| `GameView.java` | Megha Dabbeeru | Developed the Swing graphical interface, event listeners, and display updates. |
| `Save.java` | Tyler Berry | Implemented methods for saving and loading game information. |
| `SaveTest.java` | Tyler Berry | Created preliminary tests for saving and loading functionality. |

## GenAI Usage Since Deliverable 4

Our group continued using GenAI throughout the final stage of development.

Since Deliverable 4, we used GenAI to:

- Review project requirements and identify areas that needed improvement.
- Compare our implementation against the deliverable rubrics.
- Help understand errors and compatibility issues between classes.
- Review test cases and identify additional edge cases.
- Assist with organizing and revising our final README and presentation.

Earlier in the semester, we primarily used GenAI to understand instructions and brainstorm implementation ideas.

As we progressed through the three projects, we became more specific with our prompts and used GenAI more for reviewing code, testing, and troubleshooting.

One important lesson was that GenAI suggestions do not always match our existing code. We learned that generated solutions need to be checked carefully before being implemented.

Overall, GenAI helped us improve our development process, especially when reviewing tests and understanding unfamiliar programming concepts.

## Individual Reflections

Individual writeups are stored in the repository's `writeups/` folder.

## Final Submission

Our final submission includes:

- Java source code.
- JUnit test files.
- Final `README.md`.
- Individual reflections in the `writeups/` folder.
- A presentation slide deck submitted to Canvas.
