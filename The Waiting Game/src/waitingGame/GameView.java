package waitingGame;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.StringJoiner;

public class GameView
{
    // ~ Fields ................................................................
    private MainMenu game;
    private JFrame window;
    private JList<String> patientList;
    private DefaultListModel<String> patientListModel;
    private Patient[] waitingPatients = new Patient[0];
    private JTextArea patientDetails; //incoming patient
    private JTextArea selectedDetails; //clicked waiting patient
    private JTextArea treatmentDetails; //patient being treated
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

    // ~ Constructors ..........................................................
    public GameView(MainMenu game)
    {
        this.game = game;
        buildLayout();
        registerListeners();
        displayPatientDetails(game.getCurrentPatient(), patientDetails);
        refreshView();
        startPatientTimer();
    }


    // ~Public Methods ........................................................
    public void buildLayout()
    {
        window = new JFrame("Patient triage game");
        //closing window will end the game 
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        patientListModel = new DefaultListModel<>();
        patientList = new JList<>(patientListModel);
        
        //three boxes to help break up the details of each type of patient
        patientDetails = new JTextArea();
        selectedDetails = new JTextArea();
        treatmentDetails = new JTextArea();
        patientDetails.setEditable(false);
        selectedDetails.setEditable(false);
        treatmentDetails.setEditable(false);
        
        //wraps text so that the buttons will show up 
        treatmentDetails.setLineWrap(true);
        treatmentDetails.setWrapStyleWord(true);
        
        messageLabel = new JLabel("");
        //messageLabel.setPreferredSize(new Dimension(180, 24));
        scoreLabel = new JLabel("Score = 0");
        
        treatNextButton = new JButton("Treat Next Patient");
        newGameButton = new JButton("Start New Game");
        denyPatientButton = new JButton("Deny Patient");
        admitPatientNButton =
            new JButton("Admit Patient");
        admitPatientPButton = new JButton("Admit Priority Patient");
        treatment1Button = new JButton("Treatment 1");
        treatment2Button = new JButton("Treatment 2");
        treatment3Button = new JButton("Treatment 3");
        
        //top bar: score, message, new game
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(scoreLabel, BorderLayout.WEST);
        topPanel.add(messageLabel, BorderLayout.CENTER);
        topPanel.add(newGameButton, BorderLayout.EAST);
        
        //left column: incoming patient and admit/deny patient 
        JPanel triageButtons = new JPanel(new GridLayout(3, 1));
        triageButtons.add(admitPatientPButton);
        triageButtons.add(admitPatientNButton);
        triageButtons.add(denyPatientButton);
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.add(new JLabel("INCOMING PATIENT"), BorderLayout.NORTH);
        leftPanel.add(new JScrollPane(patientDetails), BorderLayout.CENTER);
        leftPanel.add(triageButtons, BorderLayout.SOUTH);
        
        //middle: waiting list, detials, and treat
        JPanel listAndDetails = new JPanel(new GridLayout(2, 1));
        listAndDetails.add(new JScrollPane(patientList));
        listAndDetails.add(new JScrollPane(selectedDetails));
        JPanel middlePanel = new JPanel(new BorderLayout());
        middlePanel.add(new JLabel("WAITING LIST"), BorderLayout.NORTH);
        middlePanel.add(listAndDetails, BorderLayout.CENTER);
        middlePanel.add(treatNextButton, BorderLayout.SOUTH);
        
        //right: treatment buttons 
        JPanel treatmentButtons = new JPanel(new GridLayout(3, 1));
        treatmentButtons.add(treatment1Button);
        treatmentButtons.add(treatment2Button);
        treatmentButtons.add(treatment3Button);
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.add(new JLabel("PATIENT BEING TREATED"), BorderLayout.NORTH);
        rightPanel.add(new JScrollPane(treatmentDetails), BorderLayout.CENTER);
        rightPanel.add(treatmentButtons, BorderLayout.SOUTH);
        
        JPanel mainPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        
        mainPanel.add(leftPanel);
        mainPanel.add(middlePanel);
        mainPanel.add(rightPanel);
        mainPanel.setPreferredSize(new Dimension(1000, 400));


        window.add(topPanel, BorderLayout.NORTH);
        window.add(mainPanel, BorderLayout.CENTER);
        window.pack();
    }


    public void showWindow()
    {
        window.setVisible(true);
    }

    //makes method unviersal so can be used multiple times 
    public void displayPatientDetails(Patient patient, JTextArea box)
    {
        if (patient == null)
        {
            box.setText("");
            return;
        }
        box.setText("Name: " + patient.getFirstName() + " "
            + patient.getLastName() + "\n"
            + "Age: " + patient.getAge() + "\n"
            + "Occupation: " + patient.getOccupation() + "\n"
            + "Symptoms: " + patient.getSymptoms() + "\n"
            + "Probable Illness: " + patient.getIllness());
    }
    
    //uses index to find patient 
    private void handlePatientSelected()
    {
        int index = patientList.getSelectedIndex();
        if (index >= 0 && index < waitingPatients.length)
        {
            displayPatientDetails(waitingPatients[index], selectedDetails);
        }
        else
        {
            selectedDetails.setText("Click a waiting patient to see details.");
        }
    }


    public void refreshView()
    {
        scoreLabel.setText("Score = " + game.getScore());

        patientList.clearSelection();
        patientListModel.clear();

        //names only for waiting list 
        waitingPatients = game.getPatients().getPatientsInServiceOrder();
        patientListModel.clear();
        for (Patient patient : waitingPatients)
        {
            patientListModel.addElement(
                patient.getFirstName() + " " + patient.getLastName());
        }
        
        //show or clear patient being treated 
        
        Patient treating = game.getPatientBeingTreated();
        if (treating == null)
        {
            treatmentDetails.setText("No patient is being treated.");
        }
        else
        {
            treatmentDetails.setText("Treating: " + treating.getFirstName()
                + " " + treating.getLastName() + "\n"
                + "Symptoms: " + treating.getSymptoms() + "\n\n"
                + "1. " + treating.getTreatment1() + "\n\n"
                + "2. " + treating.getTreatment2() + "\n\n"
                + "3. " + treating.getTreatment3());
        }
        
        //you can only use a button when someone is going to be treated 
        boolean treating2 = (treating != null);
        treatment1Button.setEnabled(treating2);
        treatment2Button.setEnabled(treating2);
        treatment3Button.setEnabled(treating2);
        treatNextButton.setEnabled(!treating2);
    }


    public void handleTreatNextPatient()
    {
        Patient patientToTreat = game.treatNextPatient();
        if (patientToTreat == null)
        {
            displayMessage("No patients are waiting. ");
            return;
        }
        refreshView();
        //changed so that it only is called when button is pressed 
        displayMessage("Now treating " + patientToTreat.getFirstName() + " "
            + patientToTreat.getLastName() + ". Pick a treatment.");
    }


    private void registerListeners()
    {
        patientList.addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent event)
            {
                if (!event.getValueIsAdjusting())
                {
                    handlePatientSelected();
                }
            }
        });

        treatNextButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event)
            {
                handleTreatNextPatient();
            }
        });
        newGameButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event)
            {
                handleNewGame();
            }
        });

        denyPatientButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event)
            {
                System.out.println("entered action listener");
                handleChoice("Deny");
            }
        });
        admitPatientNButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event)
            {
                handleChoice("Admit");
            }
        });

        admitPatientPButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event)
            {
                handleChoice("PriorityAdmit");
            }
        });
        
        //assign a button number 
        treatment1Button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event)
            {
                handleTreatmentChoice(1);
            }
        });
        treatment2Button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event)
            {
                handleTreatmentChoice(2);
            }
        });
        treatment3Button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event)
            {
                handleTreatmentChoice(3);
            }
        });

    }


    public void displayMessage(String message)
    {
        messageLabel.setText(message);
    }


    public void displayScore(int score)
    {
        scoreLabel.setText("Score = " + score);
    }


    public void handleNewGame()
    {
        game.startGame();
        displayPatientDetails(game.getCurrentPatient(), patientDetails);
        refreshView();
        displayMessage("New Game Has Started");
    }



    private void handleChoice(String choice)
    {
        Patient patient = game.getCurrentPatient();

        int scoreBefore = game.getScore();
        game.updateScore(patient, choice);
        int change = game.getScore() - scoreBefore;

        if (choice.equals("Admit"))
        {
            game.addPatient(patient, false);
        }
        if (choice.equals("PriorityAdmit"))
        {
            game.addPatient(patient, true);
        }

        displayPatientDetails(game.generatePatient(), patientDetails);
        refreshView();
        displayMessage("Score change: " + change);
    }


    //finds button for each treatment, scores it, and finishes the treatment 
    private void handleTreatmentChoice(int number)
    {
        Patient treating = game.getPatientBeingTreated();
        if (treating == null)
        {
            return;
        }

        String choice = treating.getTreatment3();
        if (number == 1)
        {
            choice = treating.getTreatment1();
        }
        else if (number == 2)
        {
            choice = treating.getTreatment2();
        }

        boolean correct = game.validateTreatment(choice);
        game.updateTreatmentScore(choice);
        game.finishTreatment();
        refreshView();

        if (correct)
        {
            displayMessage("Correct treatment! +200");
        }
        else
        {
            displayMessage("Wrong treatment. -100");
        }
    }


    public static void main(String[] args)
    {
        javax.swing.SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run()
            {
                MainMenu game = new MainMenu();
                GameView view = new GameView(game);
                view.showWindow();
            }
        });
    }


    private void startPatientTimer()
    {
        javax.swing.Timer patientTimer = new javax.swing.Timer(1000, event -> {
            StringJoiner names = new StringJoiner(", ");

            for (Patient patient : game.checkTimeExpired())
            {
                names.add(patient.getFirstName() + " " + patient.getLastName());
            }

            if (names.length() > 0)
            {
                refreshView();
                displayMessage("Time ran out for " + names + ".");
            }
        });

        patientTimer.start();
    }

}
