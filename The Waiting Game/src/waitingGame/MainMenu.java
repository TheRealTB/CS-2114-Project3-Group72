package waitingGame;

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
     generatePatient();
 }


 public Patient generatePatient()
 {
     currentPatient = new Patient();
     return currentPatient;

 }


 public void addPatient(Patient patient, int priorityLevel)
 {
     if (priorityLevel > 66) {
         queue.priorityEnqueue(patient);
     }
     else if(priorityLevel>33) {
         queue.enqueue(patient);
     }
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
     patientBeingTreated = queue.patientDequeue();
     return patientBeingTreated;
 }
 public Patient getCurrentPatient()
 {
     return currentPatient;
 }

}