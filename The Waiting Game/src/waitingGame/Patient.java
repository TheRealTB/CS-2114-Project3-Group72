
package waitingGame;

import java.io.*;

 /**
  * An emergency room patient who is waiting in line.
  *
  * @author Tyler
  * @version Oct 26, 2026
  */
public class Patient
{
    private String firstName, lastName, occupation, illness, symptoms;
    private int age, criticality, time;

    private String[][] data;

    private String treatment1;
    private String treatment2;
    private String treatment3;
    private String correctTreatment;

    // Creates a new patient from Patient Generator.
    public Patient()
    {
        try (BufferedReader reader =
            new BufferedReader(new FileReader("Patient Generator")))
        {
            data = new String[1000][11];

            String line;
            int row = 0;

            while ((line = reader.readLine()) != null && row < 1000)
            {
                String[] values = line.split(",", -1);

                for (int col = 0; col < values.length && col < 11; col++)
                {
                    data[row][col] = values[col].trim();
                }

                row++;
            }
        }
        catch (FileNotFoundException e)
        {
            System.out.println("Cannot find patient data file"
                + "\nPatient variables are defaulted\n");

            data = null;
            setDefaults();
        }
        catch (IOException e)
        {
            System.out.println("Unhandled IO Exception"
                + "\nPatient variables are defaulted\n");

            data = null;
            setDefaults();
        }

        if (data != null)
        {
            generatePatient();
        }
    }

    // Sets default patient information.
    private void setDefaults()
    {
        firstName = "Tyler";
        lastName = "Berry";
        age = 18;
        occupation = "Student";
        illness = "No Illness";
        symptoms = "Asymptomatic";
        criticality = 1;

        treatment1 = "Rest";
        treatment2 = "Medicine";
        treatment3 = "Surgery";

        correctTreatment = "Rest";

        time = 60;
    }

    // Patient classification by criticality.
    public String classifyPatient()
    {
        return (criticality > 66) ? "Priority Admit"
            : (criticality > 33) ? "Admit" : "Deny";
    }

    // Generates a score based on where the patient is placed in the queue.

 // Generates a score based on where the patient is placed in the queue.
 public int validateScore(String choice)
 {
     if (choice == null)
     {
         return -300;
     }

     // Normalize the player's choice.
     String normalizedChoice = choice.trim()
         .replace(" ", "")
         .toLowerCase();

     String classification = classifyPatient()
         .replace(" ", "")
         .toLowerCase();

     // Convert decisions into priority levels.
     int correctLevel;
     int chosenLevel;

     if (classification.equals("deny"))
     {
         correctLevel = 0;
     }
     else if (classification.equals("admit"))
     {
         correctLevel = 1;
     }
     else
     {
         correctLevel = 2;
     }

     if (normalizedChoice.equals("deny"))
     {
         chosenLevel = 0;
     }
     else if (normalizedChoice.equals("admit"))
     {
         chosenLevel = 1;
     }
     else if (normalizedChoice.equals("priorityadmit"))
     {
         chosenLevel = 2;
     }
     else
     {
         return -300;
     }

     // Correct decision.
     if (chosenLevel == correctLevel)
     {
         return 300;
     }

     // Over-prioritizing a patient.
     if (chosenLevel > correctLevel)
     {
         return -50 * (chosenLevel - correctLevel);
     }

     // Under-prioritizing a patient.
     return -150 * (correctLevel - chosenLevel);
 }


    /**
     * Randomly shuffles the three treatment options.
     *
     * correctTreatment is saved before the shuffle, so the correct
     * treatment remains the same even when its button position changes.
     */
    private void shuffleTreatments()
    {
        String[] treatments = {
            treatment1,
            treatment2,
            treatment3
        };

        // Fisher-Yates shuffle.
        for (int i = treatments.length - 1; i > 0; i--)
        {
            int randomIndex = (int)(Math.random() * (i + 1));

            String temp = treatments[i];
            treatments[i] = treatments[randomIndex];
            treatments[randomIndex] = temp;
        }

        // Assign shuffled treatments back to the instance variables.
        treatment1 = treatments[0];
        treatment2 = treatments[1];
        treatment3 = treatments[2];
    }

    /**
     * Gets the actual treatment associated with the selected button.
     */
    public String getTreatmentForChoice(String selectedTreatment)
    {
        if (selectedTreatment == null)
        {
            return null;
        }

        String choice = selectedTreatment.trim();

        if (choice.equalsIgnoreCase("treatment1"))
        {
            return treatment1;
        }
        else if (choice.equalsIgnoreCase("treatment2"))
        {
            return treatment2;
        }
        else if (choice.equalsIgnoreCase("treatment3"))
        {
            return treatment3;
        }

        return choice;
    }

    /**
     * Checks whether the selected button corresponds to the correct
     * treatment.
     */
    public boolean validateTreatment(String selectedTreatment)
    {
        if (selectedTreatment == null || correctTreatment == null)
        {
            return false;
        }

        String chosenTreatment =
            getTreatmentForChoice(selectedTreatment);

        return chosenTreatment != null
            && correctTreatment.trim().equalsIgnoreCase(
                chosenTreatment.trim());
    }

    // Patient info (chart style).
    // Do not edit, needed for save.
    @Override
    public String toString()
    {
        String s = "FirstName: " + this.firstName
            + "\nLastName: " + this.lastName
            + "\nAge: " + this.age
            + "\nOccupation: " + this.occupation
            + "\nSymptoms: " + this.symptoms
            + "\nIllness: " + this.illness
            + "\nCriticality: " + this.criticality
            + "\nTreatment 1: " + this.treatment1
            + "\nTreatment 2: " + this.treatment2
            + "\nTreatment 3: " + this.treatment3
            + "\nCorrect Treatment: " + this.correctTreatment
            + "\nTime: " + this.time;

        return s;
    }

    /**
     * Generates a random patient using the patient data.
     */
    public void generatePatient()
    {
        if (data == null)
        {
            return;
        }

        String randSeed = Math.random() + "";
        randSeed = randSeed.substring(2, 10);

        for (int col = 0; col < 5; col++)
        {
            int row = Integer.parseInt(
                randSeed.substring(col, col + 2));

            switch (col)
            {
                case 0:
                    this.firstName = data[row][col];
                    break;

                case 1:
                    this.lastName = data[row][col];
                    break;

                case 2:
                    this.age = Integer.parseInt(data[row][col]);
                    this.occupation = data[row][col + 1];
                    break;

                case 4:
                    this.illness = data[row][col];
                    this.symptoms = data[row][5];
                    this.criticality =
                        Integer.parseInt(data[row][6]);

                    // Load the original treatment options.
                    this.treatment1 = data[row][7];
                    this.treatment2 = data[row][8];
                    this.treatment3 = data[row][9];

                    // Treatment 1 is ALWAYS the correct treatment
                    // in the original patient data.
                    this.correctTreatment = this.treatment1;

                    // Shuffle the displayed treatment options.
                    shuffleTreatments();

                    this.time =
                        (int)(6000 / Math.sqrt(criticality));

                    break;
            }
        }
    }

    public String[][] getData()
    {
        return data;
    }

    public String getFirstName()
    {
        return firstName;
    }

    public String getLastName()
    {
        return lastName;
    }

    public int getAge()
    {
        return age;
    }

    public String getOccupation()
    {
        return occupation;
    }

    public String getIllness()
    {
        return illness;
    }

    public String getSymptoms()
    {
        return symptoms;
    }

    public int getCriticality()
    {
        return criticality;
    }

    public int getTime()
    {
        return time;
    }

    public String getTreatment1()
    {
        return treatment1;
    }

    public String getTreatment2()
    {
        return treatment2;
    }

    public String getTreatment3()
    {
        return treatment3;
    }

    public String getCorrectTreatment()
    {
        return correctTreatment;
    }

    public void setPatient(String[] params)
    {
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

        // Treatment 1 in the original data is always correct.
        this.correctTreatment = this.treatment1;

        this.time = Integer.parseInt(params[11]);

        // Shuffle the choices after saving the correct answer.
        shuffleTreatments();
    }

    public String disp()
    {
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
