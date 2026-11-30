
package waitingGame;

import javax.swing.DefaultListModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JTextArea;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.StringJoiner;

public class GameView
{
    // Fields
    private MainMenu game;
    private JFrame window;

    private JList<Patient> patientList;
    private DefaultListModel<Patient> patientListModel;

    private JTextArea patientDetails;
    private JLabel scoreLabel;
    private JLabel messageLabel;

    private JButton treatNextButton;
    private JButton newGameButton;
    private JButton denyPatientButton;
    private JButton admitPatientNButton;
    private JButton admitPatientPButton;

    private JButton treatment1Button;
    private JButton treatment2Button;
    private JButton treatment3Button;

    // Constructor
    public GameView(MainMenu game)
    {
        this.game = game;

        buildLayout();
        registerListeners();
        refreshView();

        displayPatientDetails(game.getCurrentPatient());

        startPatientTimer();
    }

    // Builds the GUI layout.
    public void buildLayout()
    {
        window = new JFrame("Patient triage game");

        patientListModel = new DefaultListModel<>();
        patientList = new JList<>(patientListModel);

        // Custom display for patients in the queue.
        patientList.setCellRenderer(
            new DefaultListCellRenderer()
            {
                @Override
                public Component getListCellRendererComponent(
                    JList<?> list,
                    Object value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus)
                {
                    if (value instanceof Patient)
                    {
                        Patient patient = (Patient) value;

                        String displayText =
                            (index + 1) + ". "
                            + patient.getFirstName() + " "
                            + patient.getLastName()
                            + " — Age: " + patient.getAge();

                        return super.getListCellRendererComponent(
                            list,
                            displayText,
                            index,
                            isSelected,
                            cellHasFocus
                        );
                    }

                    return super.getListCellRendererComponent(
                        list,
                        value,
                        index,
                        isSelected,
                        cellHasFocus
                    );
                }
            }
        );

        patientDetails =
            new JTextArea("Select A Patient To See Their Details");

        patientDetails.setEditable(false);

        messageLabel = new JLabel("");
        messageLabel.setPreferredSize(new Dimension(180, 24));

        scoreLabel = new JLabel("Score = 0");

        treatNextButton =
            new JButton("Click To Treat Next Patient");

        newGameButton =
            new JButton("Click to start a new game");

        denyPatientButton =
            new JButton("Click to Deny Patient Admission");

        admitPatientNButton =
            new JButton("Click to admit non priority patient");

        admitPatientPButton =
            new JButton("Click to admit Priority Patient");

        treatment1Button = new JButton("Treatment 1");
        treatment2Button = new JButton("Treatment 2");
        treatment3Button = new JButton("Treatment 3");

        JPanel mainPanel = new JPanel(new GridLayout(1, 2));

        mainPanel.add(new JScrollPane(patientList));
        mainPanel.add(new JScrollPane(patientDetails));

        JPanel bottomPanel = new JPanel(new GridLayout(2, 0, 5, 5));

        bottomPanel.add(scoreLabel);
        bottomPanel.add(messageLabel);
        bottomPanel.add(treatNextButton);
        bottomPanel.add(newGameButton);
        bottomPanel.add(denyPatientButton);
        bottomPanel.add(admitPatientNButton);
        bottomPanel.add(admitPatientPButton);
        bottomPanel.add(treatment1Button);
        bottomPanel.add(treatment2Button);
        bottomPanel.add(treatment3Button);

        window.add(mainPanel, BorderLayout.CENTER);
        window.add(bottomPanel, BorderLayout.SOUTH);

        window.pack();
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    // Displays the window.
    public void showWindow()
    {
        window.setVisible(true);
    }

    // Displays the selected patient's details.
    public void displayPatientDetails(Patient patient)
    {
        if (patient == null)
        {
            patientDetails.setText(
                "Select a patient to see their details.");
            return;
        }

        String patientName = patient.getFirstName();
        int patientAge = patient.getAge();
        String patientOccupation = patient.getOccupation();
        String patientIllness = patient.getIllness();
        String patientSymptoms = patient.getSymptoms();

        patientDetails.setText(
            "Name: " + patientName + " "
                + patient.getLastName() + "\n"
                + "Age: " + patientAge + "\n"
                + "Occupation: " + patientOccupation + "\n"
                + "Symptoms: " + patientSymptoms + "\n"
                + "Probable Illness: " + patientIllness
        );
    }

    // Handles selecting a patient from the list.
    private void handlePatientSelected()
    {
        displayPatientDetails(patientList.getSelectedValue());
    }

    // Refreshes the patient list and score.
    public void refreshView()
    {
        scoreLabel.setText("Score = " + game.getScore());

        patientList.clearSelection();
        patientListModel.clear();

        for (Patient patient :
            game.getPatients().getPatientsInServiceOrder())
        {
            patientListModel.addElement(patient);
        }

        updateGameOverDisplay();
    }

    // Selects the next patient without removing them.
    public void handleTreatNextPatient()
    {
        if (game.isGameOver())
        {
            return;
        }

        Patient patientToTreat = game.treatNextPatient();

        if (patientToTreat == null)
        {
            displayMessage(
                "No patients are waiting, or a patient is already being treated.");
            return;
        }

        // Patient remains in the queue until a treatment is selected.
        displayPatientDetails(patientToTreat);

        // Updates the treatment button names.
        updateGameOverDisplay();

        displayMessage(
            "Choose a treatment for "
                + patientToTreat.getFirstName()
                + " "
                + patientToTreat.getLastName()
        );
    }

    // Registers button and list listeners.
    private void registerListeners()
    {
        patientList.addListSelectionListener(
            new ListSelectionListener()
            {
                @Override
                public void valueChanged(ListSelectionEvent event)
                {
                    if (!event.getValueIsAdjusting())
                    {
                        handlePatientSelected();
                    }
                }
            }
        );

        treatNextButton.addActionListener(
            new ActionListener()
            {
                @Override
                public void actionPerformed(ActionEvent event)
                {
                    handleTreatNextPatient();
                }
            }
        );

        newGameButton.addActionListener(
            new ActionListener()
            {
                @Override
                public void actionPerformed(ActionEvent event)
                {
                    handleNewGame();
                }
            }
        );

        denyPatientButton.addActionListener(
            new ActionListener()
            {
                @Override
                public void actionPerformed(ActionEvent event)
                {
                    handleChoice("Deny");
                }
            }
        );

        admitPatientNButton.addActionListener(
            new ActionListener()
            {
                @Override
                public void actionPerformed(ActionEvent event)
                {
                    handleChoice("Admit");
                }
            }
        );

        admitPatientPButton.addActionListener(
            new ActionListener()
            {
                @Override
                public void actionPerformed(ActionEvent event)
                {
                    handleChoice("PriorityAdmit");
                }
            }
        );

        treatment1Button.addActionListener(
            new ActionListener()
            {
                @Override
                public void actionPerformed(ActionEvent event)
                {
                    handleTreatmentChoice("treatment1");
                }
            }
        );

        treatment2Button.addActionListener(
            new ActionListener()
            {
                @Override
                public void actionPerformed(ActionEvent event)
                {
                    handleTreatmentChoice("treatment2");
                }
            }
        );

        treatment3Button.addActionListener(
            new ActionListener()
            {
                @Override
                public void actionPerformed(ActionEvent event)
                {
                    handleTreatmentChoice("treatment3");
                }
            }
        );
    }

    // Displays a message in the GUI.
    public void displayMessage(String message)
    {
        messageLabel.setText(message);
    }

    // Displays the score.
    public void displayScore(int score)
    {
        scoreLabel.setText("Score = " + score);
    }

    // Starts a new game.
    public void handleNewGame()
    {
        game.startGame();

        refreshView();

        displayPatientDetails(game.getCurrentPatient());

        displayMessage("New Game Has Started");

        updateGameOverDisplay();
    }

    // Generates the next patient arrival.
    private void handleNextArrival()
    {
        if (game.isGameOver())
        {
            return;
        }

        Patient nextPatient = game.generatePatient();

        displayPatientDetails(nextPatient);
        displayMessage("New patient arrived.");
    }

    // Handles admission and denial choices.
    private void handleChoice(String choice)
    {
        if (game.isGameOver())
        {
            return;
        }

        // Remember the score before the action.
        int oldScore = game.getScore();

        // Apply the player's decision.
        game.updateScore(game.getCurrentPatient(), choice);

        // Calculate points gained or lost.
        int scoreChange = game.getScore() - oldScore;

        scoreLabel.setText("Score = " + game.getScore());

        if (game.isGameOver())
        {
            updateGameOverDisplay();
            return;
        }

        boolean addedPatient = false;

        if (choice.equals("Admit"))
        {
            game.addPatient(game.getCurrentPatient(), false);
            addedPatient = true;
        }

        if (choice.equals("PriorityAdmit"))
        {
            game.addPatient(game.getCurrentPatient(), true);
            addedPatient = true;
        }

        refreshView();

        handleNextArrival();

        // Build the feedback message.
        String resultMessage;

        if (scoreChange > 0)
        {
            resultMessage =
                "Correct! +" + scoreChange + " points. ";
        }
        else if (scoreChange < 0)
        {
            resultMessage =
                "Incorrect! " + scoreChange + " points. ";
        }
        else
        {
            resultMessage =
                "No points gained or lost. ";
        }

        if (addedPatient)
        {
            displayMessage(
                resultMessage + "Patient added to waitlist."
            );
        }
        else
        {
            displayMessage(
                resultMessage + "Patient admission rejected."
            );
        }
    }

    // Handles treatment choices.
    private void handleTreatmentChoice(String choice)
    {
        if (game.isGameOver())
        {
            return;
        }

        Patient patient = game.getPatientBeingTreated();

        if (patient == null)
        {
            displayMessage("Click Treat Next Patient first.");
            return;
        }

        // Remember the score before treatment.
        int oldScore = game.getScore();

        // Check whether the treatment is correct.
        boolean correct = game.validateTreatment(choice);

        // Apply points and remove the patient.
        game.updateTreatmentScore(choice);

        // Calculate actual points gained or lost.
        int scoreChange = game.getScore() - oldScore;

        scoreLabel.setText("Score = " + game.getScore());

        // Refresh the list after the patient is removed.
        refreshView();

        if (game.isGameOver())
        {
            updateGameOverDisplay();
            return;
        }

        if (correct)
        {
            displayMessage(
                "Correct treatment! +" + scoreChange + " points!"
            );
        }
        else
        {
            displayMessage(
                "Incorrect treatment! " + scoreChange + " points!"
            );
        }

        updateGameOverDisplay();
    }

    /**
     * Updates the treatment button labels to show the actual
     * shuffled treatment options for the patient being treated.
     */
    private void updateTreatmentButtonLabels()
    {
        Patient patient = game.getPatientBeingTreated();

        if (patient == null)
        {
            treatment1Button.setText("Treatment 1");
            treatment2Button.setText("Treatment 2");
            treatment3Button.setText("Treatment 3");
            return;
        }

        treatment1Button.setText(patient.getTreatment1());
        treatment2Button.setText(patient.getTreatment2());
        treatment3Button.setText(patient.getTreatment3());
    }

    // Updates the GUI when the game ends or treatment state changes.
    private void updateGameOverDisplay()
    {
        boolean playing = !game.isGameOver();

        boolean treatingPatient =
            game.getPatientBeingTreated() != null;

        // Display the current patient's shuffled treatment options.
        updateTreatmentButtonLabels();

        treatNextButton.setEnabled(
            playing && !treatingPatient
        );

        denyPatientButton.setEnabled(playing);
        admitPatientNButton.setEnabled(playing);
        admitPatientPButton.setEnabled(playing);

        treatment1Button.setEnabled(
            playing && treatingPatient
        );

        treatment2Button.setEnabled(
            playing && treatingPatient
        );

        treatment3Button.setEnabled(
            playing && treatingPatient
        );

        newGameButton.setEnabled(true);

        if (!playing)
        {
            displayMessage(
                "GAME OVER! Final Score: " + game.getScore()
            );
        }
    }

    // Starts the timer that checks patient time limits.
    private void startPatientTimer()
    {
        javax.swing.Timer patientTimer =
            new javax.swing.Timer(1000, event ->
            {
                if (game.isGameOver())
                {
                    updateGameOverDisplay();
                    return;
                }

                StringJoiner names = new StringJoiner(", ");

                for (Patient patient : game.checkTimeExpired())
                {
                    names.add(
                        patient.getFirstName() + " "
                            + patient.getLastName()
                    );
                }

                if (names.length() > 0)
                {
                    refreshView();

                    displayMessage(
                        "Time ran out for " + names + "."
                    );
                }
            });

        patientTimer.start();
    }

    // Main method.
    public static void main(String[] args)
    {
        javax.swing.SwingUtilities.invokeLater(
            new Runnable()
            {
                @Override
                public void run()
                {
                    MainMenu game = new MainMenu();
                    GameView view = new GameView(game);

                    view.showWindow();
                }
            }
        );
    }
}
