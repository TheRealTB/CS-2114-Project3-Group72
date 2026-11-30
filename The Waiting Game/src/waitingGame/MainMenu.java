package waitingGame;


import java.util.*;


//-------------------------------------------------------------------------
/**
* Controller of the game that communicates between view and model
* 
* @author carol
* @version Nov 8, 2026
*/
public class MainMenu
{
 private ScoreManager scoreManager;
 private PatientQueue queue;
 private ChoiceValidator validator;
 private Patient currentPatient;
 private Patient patientBeingTreated;
 private HashMap<Patient, Long> admissionTimes = new HashMap<>();

 // ----------------------------------------------------------
 /**
  * Create a new MainMenu object which sets all the initial parameters.
  */
 public MainMenu()
 {
     scoreManager = new ScoreManager();
     queue = new PatientQueue();
     validator = new ChoiceValidator();

     generatePatient();

 }


 public void startGame()
 {
     queue = new PatientQueue();
     scoreManager.resetScore();
     patientBeingTreated = null;
     admissionTimes.clear();
     generatePatient();
 }


 public Patient generatePatient()
 {
     currentPatient = new Patient();
     return currentPatient;

 }


 public boolean addPatient(Patient patient, int priorityLevel)
 {
     if (!validator.validateChoice(patient, priorityLevel))
     {
         return false;
     }

     boolean admitted =  queue.enqueue(patient);
     if (admitted)
     {
         admissionTimes.put(patient, System.currentTimeMillis());
     }
     return admitted;
 }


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

  public void updateTreatmentScore(String selectedTreatment) {
     if (patientBeingTreated == null) {
         return;
     }
     
     if (validateTreatment(selectedTreatment)) {
         scoreManager.addPoints(200);
     }
     
     else {
         scoreManager.subtractPoints(100);
     }
 }
 
 public boolean validateChoice(Patient patient, int priorityLevel)
 {
     return validator.validateChoice(patient, priorityLevel);
 }

  public boolean validateTreatment(String selectedTreatment) {
     if (patientBeingTreated == null) {
         return false;
     }
     return patientBeingTreated.validateTreatment(selectedTreatment);
  }


 public int getScore()
 {
     return scoreManager.getScore();
 }


 public PatientQueue getPatients()
 {
     return queue;
 }

  public Patient getPatientBeingTreated() {
     return patientBeingTreated;
 }


 public void endGame()
 {
     System.out.println("Final Score: " + scoreManager.getScore());
 }
 
 public Patient treatNextPatient()
 {
     Patient patient = queue.patientDequeue();
     admissionTimes.remove(patient);
     return patient;
 }
 public Patient getCurrentPatient()
 {
     return currentPatient;
 }

 public ArrayList<Patient> checkTimeExpired()
 {
     ArrayList<Patient> toReturn = new ArrayList<>();
     long currentTime = System.currentTimeMillis();

     Iterator<Map.Entry<Patient, Long>> iterator =
         admissionTimes.entrySet().iterator();

     while (iterator.hasNext())
     {
         Map.Entry<Patient, Long> entry = iterator.next();
         Patient p = entry.getKey();

         long elapsedMillis = currentTime - entry.getValue();
         long timeLimitMillis = p.getTime() * 1000L;
         System.out.printf("%s %s has %.1f seconds left%n",
             p.getFirstName(),
             p.getLastName(),
             Math.max(0L, timeLimitMillis - elapsedMillis) / 1000.0);
         if (elapsedMillis >= timeLimitMillis)
         {
             toReturn.add(p);
             System.out.println("Time expired for " + p.getFirstName()
             + " " + p.getLastName());
             iterator.remove();
         }
     }

     return toReturn;
 }
}
