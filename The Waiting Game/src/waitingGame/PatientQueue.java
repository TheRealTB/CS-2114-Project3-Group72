
package waitingGame;

public class PatientQueue
{
    private Node<Patient> firstNode;
    private Node<Patient> lastNode;
    private int size;

    public PatientQueue()
    {
        firstNode = null;
        lastNode = null;
        size = 0;
    }

    /**
     * Adds a patient to the back of the queue.
     */
    public void enqueue(Patient patient)
    {
        if (patient == null)
        {
            return;
        }

        Node<Patient> newNode = new Node<Patient>(patient);

        if (isEmpty())
        {
            firstNode = newNode;
            lastNode = newNode;
        }
        else
        {
            newNode.previous = lastNode;
            lastNode.next = newNode;
            lastNode = newNode;
        }

        size++;
    }

    /**
     * Adds a patient to the front of the queue.
     */
    public void priorityEnqueue(Patient patient)
    {
        if (patient == null)
        {
            return;
        }

        Node<Patient> newNode = new Node<Patient>(patient);

        if (isEmpty())
        {
            firstNode = newNode;
            lastNode = newNode;
        }
        else
        {
            newNode.next = firstNode;
            firstNode.previous = newNode;
            firstNode = newNode;
        }

        size++;
    }

    /**
     * Removes and returns the patient at the front.
     */
    public Patient patientDequeue()
    {
        if (isEmpty())
        {
            return null;
        }

        Node<Patient> removedNode = firstNode;

        firstNode = firstNode.next;

        if (firstNode != null)
        {
            firstNode.previous = null;
        }
        else
        {
            lastNode = null;
        }

        size--;

        removedNode.next = null;
        removedNode.previous = null;

        return removedNode.data;
    }

    /**
     * Removes a specific patient from the queue.
     */
    public boolean patientDequeue(Patient patient)
    {
        if (patient == null)
        {
            return false;
        }

        Node<Patient> current = firstNode;

        while (current != null)
        {
            if (current.data == patient)
            {
                if (current.previous != null)
                {
                    current.previous.next = current.next;
                }
                else
                {
                    firstNode = current.next;
                }

                if (current.next != null)
                {
                    current.next.previous = current.previous;
                }
                else
                {
                    lastNode = current.previous;
                }

                current.next = null;
                current.previous = null;

                size--;
                return true;
            }

            current = current.next;
        }

        return false;
    }
    
    /**
     * Returns an array of patients in service order,
     * from the front to the back of the queue.
     */
    public Patient[] getPatientsInServiceOrder()
    {
        Patient[] patients = new Patient[size];

        Node<Patient> current = firstNode;
        int index = 0;

        while (current != null)
        {
            patients[index] = current.data;
            current = current.next;
            index++;
        }

        return patients;
    }

    public Patient patientPeek()
    {
        return isEmpty() ? null : firstNode.data;
    }

    public boolean isEmpty()
    {
        return size == 0;
    }

    public int getSize()
    {
        return size;
    }
}
