// -------------------------------------------------------------------------
/**
 *  An emergency room patient who is waiting in line
 * 
 *  @author Tyler
 *  @version Oct 26, 2026
 */
package waitingGame;

//import java.util.*;
import java.io.*;

//TODO: Make more interesting/unique illnesses & symptoms + multi-symptom
//TODO: Time implementation
public class Patient {
    private String firstName, lastName, occupation, illness, symptoms;
    private int age, criticality, time;
    private String[][] data;
    private String treatment1;
    private String treatment2;
    private String treatment3;
    private String correctTreatment;
    
    
    //Creates a new patient from Patient Generator using generatePatient
    public Patient() {
        try (BufferedReader reader = new BufferedReader
            (new FileReader("Patient Generator"))) {
            //Basic CSV traversal with values saved to 2D array
            //Set the # rows to the number of rows in Patient Generator
            data = new String[1000][11];

            String line;
            int row = 0;
            while ((line = reader.readLine()) != null) {
                String[] values = line.split(",");
                int col = 0;
                for (String value : values) {
                    data[row][col] = value;
                    col++;
                }
                //System.out.println(Arrays.toString(data[row]));
                row++;
            }
            reader.close();
        //Exception catching and default array assignment
        }catch(FileNotFoundException e) {
            System.out.println("Can not find patient data file"
                + "\nPatient variables are defaulted\n\n");
            this.firstName = "Tyler"; this.lastName = "Berry";
            this.age = 18; this.occupation = "Student";
            this.illness = "No Illness"; this.symptoms = "Aysymptomatic";
            this.criticality = 1;
            this.treatment1 = "Rest";
            this.treatment2 = "Medicine";
            this.treatment3 = "Surgery";
            this.correctTreatment = "Rest";
            this.time = 60;
        }catch(IOException e) {
            System.out.println("Unhadnled IO Exception"
                + "\nPatient variables are defaulted\n\n");
            this.firstName = "Tyler"; this.lastName = "Berry";
            this.age = 18; this.occupation = "Student";
            this.illness = "No Illness"; this.symptoms = "Aysymptomatic";
            this.criticality = 1;
            this.time = 60;
            this.treatment1 = "Rest";
            this.treatment2 = "Medicine";
            this.treatment3 = "Surgery";
            this.correctTreatment = "Rest";
        }
        this.generatePatient();
    }
    
    //Patient classification by criticality
    //These criticality values are subject to change
    public String classifyPatient() {
        return (criticality>66) ? "Priority Admit" : (criticality>33) ? "Admit" : "Deny";
    }
    
    //Generates a score based on where the patient is placed in the queue and their criticality
    public int validateScore(String choice) {
        //correct choice rewards 300 points
        if(choice.equals(classifyPatient())) {
            return 300;
        //off-by-one case rewards 100 points for going one above 
        }else if((choice.equals("Admit") && classifyPatient().equals("Deny"))
            || (choice.equals("PriorityAdmit") && classifyPatient().equals("Admit"))){
            return 100;
        //off-by-one case docks 100 points for going one below
        }else if((choice.equals("Admit") && classifyPatient().equals("Priority Admit")) 
            || (choice.equals("Deny") && classifyPatient().equals("Admit"))) {
            return -100;
        //incorrect choice docks 200 points
        }else {
            return -200;
        }
    }
    
    //checks if the treatment selected is correct
    public boolean validateTreatment(String selectedTreatment)
    {
        return correctTreatment.equals(
            selectedTreatment);
    }
    
    //Patient info (chart style)
    //Don't edit, needed for save
    @Override
    public String toString() {
        String s = "FirstName: " + this.firstName + "\nLastName: " 
            + this.lastName + "\nAge: " + this.age + "\nOccupation: " 
            + this.occupation + "\nSymptoms: " + this.symptoms 
            + "\nIllness: " + this.illness + "\nCriticality: " + this.criticality
            + "\nTreatment 1: " + this.treatment1
            + "\nTreatment 2: " + this.treatment2
            + "\nTreatment 3: " + this.treatment3
            + "\nCorrect Treatment: " + this.correctTreatment
            + "\nTime: " + this.time;
        return s;
    }
    
    //Create and edit patients below this line
    
    /*generates random number as a string,
     *takes the substring of the string and 
     *initializes variables with seed
     *unique name first, last
     * age and occupation go together and illness, symptoms, and 
     * criticality go together
     */
    public void generatePatient() {
        
        String randSeed = Math.random() + "";
        //System.out.println("\n\nRANDOM SEED: " + randSeed);
        randSeed = randSeed.substring(2, 10);
        //System.out.printf("\n\nRandom Seed %s", randSeed);
        for(int col = 0; col < 5; col++) {
            int row = Integer.parseInt(randSeed.substring(col, col+2));
            //System.out.printf("\n\nRow: %d, col: %d, Data: %s\n", 
            //row, col, data[row][col]);
            switch(col){
                case 0: this.firstName = data[row][col];
                    break;
                case 1: this.lastName = data[row][col];
                    break;
                case 2: this.age = Integer.parseInt(data[row][col]);
                    this.occupation = data[row][col+1];
                    break;
                case 4: this.illness = data[row][col];
                this.symptoms = data[row][5];
                this.criticality =
                    Integer.parseInt(data[row][6]);

                // treatment options
                this.treatment1 = data[row][7];
                this.treatment2 = data[row][8];
                this.treatment3 = data[row][9];

                // correct answer
                this.correctTreatment = data[row][10];
                this.time =
                    (int)(6000 / Math.sqrt(criticality));

                    break;
            }
        }
    }
        
    
    public String[][] getData(){
        return data;
    }
    public String getFirstName() {
        return firstName;
    }
    public String getLastName() {
        return lastName;
    }
    public int getAge() {
        return age;
    }
    public String getOccupation() {
        return occupation;
    }
    public String getIllness() {
        return illness;
    }
    public String getSymptoms() {
        return symptoms;
    }
    public int getCriticality() {
        return criticality;
    }
    public int getTime() {
        return time;
    }
    public String getTreatment1(){
        return treatment1;
    }
    public String getTreatment2(){
        return treatment2;
    }
    public String getTreatment3(){
        return treatment3;
    }
    public String getCorrectTreatment(){
        return correctTreatment;
    }

    
    public void setPatient(String[] params) {
        this.firstName = params[0];
        this.lastName = params[1];
        this.age = Integer.parseInt(params[2]);
        this.occupation = params[3];
        this.symptoms = params[4];
        this.illness = params[5];
        this.criticality = Integer.parseInt(params[6]);
        
        this.treatment1 = params[7];
        this.treatment2 = params[8];
        this.treatment3 = params[9];
        this.correctTreatment = params[10];
        this.time = Integer.parseInt(params[11]);

        
    }
    
    public String disp() {
        String s = "";
        s += "First Name " + firstName
            + ", Last Name " + lastName
            + ", age " + age
            + ", symptoms " + symptoms
            + " treatment options: " + treatment1 + ", "
            + treatment2 + ", " + treatment3 + ".";
        return s;
    }
}
