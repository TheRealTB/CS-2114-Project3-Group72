
package waitingGame;

import java.util.*;

 /**
  * Controller of the game that communicates between view and model.
  *
  * @author carol
  * @version Nov 8, 2026
  */
public class MainMenu
{
    private ScoreManager scoreManager;
    private PatientQueue queue;
    private Patient currentPatient;
    private Patient patientBeingTreated;

    private HashMap<Patient, Long> admissionTimes =
        new HashMap<Patient, Long>();

    private boolean gameOver;

    /**
     * Creates a new MainMenu object.
     */
    public MainMenu()
    {
        scoreManager = new ScoreManager();
        queue = new PatientQueue();
        currentPatient = null;
        patientBeingTreated = null;
        gameOver = false;

        generatePatient();
    }

    /**
     * Starts or resets the game.
     */
    public void startGame()
    {
        gameOver = false;

        queue = new PatientQueue();
        scoreManager.resetScore();

        patientBeingTreated = null;
        currentPatient = null;

        admissionTimes.clear();

        generatePatient();
    }

    /**
     * Generates a new patient.
     */
    public Patient generatePatient()
    {
        if (gameOver)
        {
            return null;
        }

        currentPatient = new Patient();
        return currentPatient;
    }

    /**
     * Adds a patient to the queue.
     *
     * @param patient the patient being added
     * @param p whether the patient is critical
     */
    public void addPatient(Patient patient, boolean p)
    {
        if (gameOver || patient == null)
        {
            return;
        }

        if (p)
        {
            queue.priorityEnqueue(patient);
        }
        else
        {
            queue.enqueue(patient);
        }

        admissionTimes.put(
            patient,
            System.currentTimeMillis()
        );
    }

    /**
     * Updates the score based on a patient's answer.
     */
    public void updateScore(Patient patient, String choice)
    {
        if (gameOver || patient == null)
        {
            return;
        }

        int points = patient.validateScore(choice);

        if (points >= 0)
        {
            scoreManager.addPoints(points);
        }
        else
        {
            scoreManager.subtractPoints(Math.abs(points));
        }

        checkGameOver();
    }

    /**
     * Updates the score based on the selected treatment.
     *
     * Correct treatment: +500 points.
     * Incorrect treatment: -200 points.
     *
     * The patient finishes treatment either way.
     */
    public void updateTreatmentScore(String selectedTreatment)
    {
        if (gameOver || patientBeingTreated == null)
        {
            return;
        }

        Patient treatedPatient = patientBeingTreated;

        if (validateTreatment(selectedTreatment))
        {
            scoreManager.addPoints(500);
            System.out.println("Correct treatment! +500 points.");
        }
        else
        {
            scoreManager.subtractPoints(200);
            System.out.println("Incorrect treatment! -200 points.");
        }

        // Remove the patient ONLY after a treatment is selected.
        queue.patientDequeue(treatedPatient);
        admissionTimes.remove(treatedPatient);

        // Clear the patient being treated.
        finishTreatment();

        checkGameOver();
    }

    /**
     * Checks whether the selected treatment is correct.
     */
    public boolean validateTreatment(String selectedTreatment)
    {
        if (patientBeingTreated == null)
        {
            return false;
        }

        return patientBeingTreated.validateTreatment(
            selectedTreatment
        );
    }

    /**
     * Returns the current score.
     */
    public int getScore()
    {
        return scoreManager.getScore();
    }

    /**
     * Returns the patient queue.
     */
    public PatientQueue getPatients()
    {
        return queue;
    }

    /**
     * Returns the patient currently being treated.
     */
    public Patient getPatientBeingTreated()
    {
        return patientBeingTreated;
    }

    /**
     * Ends the current treatment.
     */
    public void finishTreatment()
    {
        patientBeingTreated = null;
    }

    /**
     * Checks whether the score has reached the game-over limit.
     */
    private void checkGameOver()
    {
        if (scoreManager.getScore() <= -1000)
        {
            endGame();
        }
    }

    /**
     * Returns whether the game has ended.
     */
    public boolean isGameOver()
    {
        return gameOver;
    }

    /**
     * Ends the game and prints the final score.
     */
    public void endGame()
    {
        if (!gameOver)
        {
            gameOver = true;

            System.out.println("GAME OVER!");

            System.out.println(
                "Final Score: " + scoreManager.getScore()
            );
        }
    }

    /**
     * Removes and returns the next patient to be treated.
     */
    public Patient treatNextPatient()
    {
        if (gameOver || patientBeingTreated != null)
        {
            return null;
        }

        // Peek at the first patient instead of removing them.
        patientBeingTreated = queue.patientPeek();

        return patientBeingTreated;
    }

    /**
     * Returns the currently generated patient.
     */
    public Patient getCurrentPatient()
    {
        return currentPatient;
    }

    /**
     * Checks whether any patients have run out of time.
     *
     * Expired patients are removed from both the queue
     * and the admission timer.
     */
    public ArrayList<Patient> checkTimeExpired()
    {
        ArrayList<Patient> toReturn =
            new ArrayList<Patient>();

        if (gameOver)
        {
            return toReturn;
        }

        long currentTime = System.currentTimeMillis();

        Iterator<Map.Entry<Patient, Long>> iterator =
            admissionTimes.entrySet().iterator();

        while (iterator.hasNext())
        {
            Map.Entry<Patient, Long> entry = iterator.next();

            Patient p = entry.getKey();

            long elapsedMillis =
                currentTime - entry.getValue();

            long timeLimitMillis =
                p.getTime() * 1000L;

            System.out.printf(
                "%s %s has %.1f seconds left%n",
                p.getFirstName(),
                p.getLastName(),
                Math.max(
                    0L,
                    timeLimitMillis - elapsedMillis
                ) / 1000.0
            );

            if (elapsedMillis >= timeLimitMillis)
            {
                toReturn.add(p);

                System.out.println(
                    "Time expired for "
                    + p.getFirstName()
                    + " "
                    + p.getLastName()
                );

                // Remove the expired patient from the queue.
                queue.patientDequeue(p);

                // Remove the patient from the admission timer.
                iterator.remove();
            }
        }

        return toReturn;
    }
}
