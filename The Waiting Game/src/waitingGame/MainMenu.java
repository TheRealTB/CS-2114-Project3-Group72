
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

    /**
     * Creates a new MainMenu object.
     */
    public MainMenu()
    {
        scoreManager = new ScoreManager();
        queue = new PatientQueue();
        currentPatient = null;
        patientBeingTreated = null;

        generatePatient();
    }

    /**
     * Starts or resets the game.
     */
    public void startGame()
    {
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
        if (patient == null)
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

        admissionTimes.put(patient, System.currentTimeMillis());
    }

    /**
     * Updates the score based on a patient's answer.
     */
    public void updateScore(Patient patient, String choice)
    {
        System.out.println("entered updateScore");

        if (patient == null)
        {
            System.out.println("Patient is null!!");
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
    }

    /**
     * Updates the score based on the selected treatment.
     */
    public void updateTreatmentScore(String selectedTreatment)
    {
        if (patientBeingTreated == null)
        {
            return;
        }

        if (validateTreatment(selectedTreatment))
        {
            scoreManager.addPoints(200);
        }
        else
        {
            scoreManager.subtractPoints(100);
        }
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

        return patientBeingTreated.validateTreatment(selectedTreatment);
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
     * Ends the game and prints the final score.
     */
    public void endGame()
    {
        System.out.println(
            "Final Score: " + scoreManager.getScore());
    }

    /**
     * Removes and returns the next patient to be treated.
     */
    public Patient treatNextPatient()
    {
        patientBeingTreated = queue.patientDequeue();

        if (patientBeingTreated != null)
        {
            admissionTimes.remove(patientBeingTreated);
        }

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
        ArrayList<Patient> toReturn = new ArrayList<Patient>();

        long currentTime = System.currentTimeMillis();

        Iterator<Map.Entry<Patient, Long>> iterator =
            admissionTimes.entrySet().iterator();

        while (iterator.hasNext())
        {
            Map.Entry<Patient, Long> entry = iterator.next();

            Patient p = entry.getKey();

            long elapsedMillis = currentTime - entry.getValue();
            long timeLimitMillis = p.getTime() * 1000L;

            System.out.printf(
                "%s %s has %.1f seconds left%n",
                p.getFirstName(),
                p.getLastName(),
                Math.max(0L, timeLimitMillis - elapsedMillis)
                    / 1000.0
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
