// AssetLinkedList.java
// This class is the SINGLY LINKED LIST itself.
// It only remembers the first node ("head"). Every other node is reached by
// following the "next" pointers.

import java.io.*;

class AssetLinkedList {

    private Asset head;      // first node of the list (null means list is empty)
    private int size;        // how many assets are stored

    AssetLinkedList() {
        head = null;
        size = 0;
    }

    // Lets the GUI start walking the list from the first node
    Asset getHead() {
        return head;
    }

    int getSize() {
        return size;
    }

    // ---------------------------------------------------------------
    // 1. ADD (insert at the END of the list)
    // Returns false if the ID already exists (duplicates are rejected)
    // ---------------------------------------------------------------
    boolean addAsset(String id, String name, String ip, String type, String status) {
        if (search(id) != null) {
            return false;                       // duplicate ID -> reject
        }

        Asset newNode = new Asset(id, name, ip, type, status);

        if (head == null) {                     // list is empty -> new node becomes the head
            head = newNode;
        } else {
            Asset current = head;
            while (current.next != null) {      // walk to the LAST node
                current = current.next;
            }
            current.next = newNode;             // attach new node at the end
        }
        size++;
        return true;
    }

    // ---------------------------------------------------------------
    // 2. DISPLAY ALL (traversal from first node to last node)
    // ---------------------------------------------------------------
    void displayAll() {
        if (head == null) {
            System.out.println("No assets in the system yet.");
            return;
        }
        Asset current = head;
        while (current != null) {
            current.display();
            current = current.next;             // move to the next node
        }
        System.out.println("------------------------------------");
        System.out.println("Total assets: " + size);
    }

    // ---------------------------------------------------------------
    // 3. SEARCH BY ID (returns the node, or null if not found)
    // ---------------------------------------------------------------
    Asset search(String id) {
        Asset current = head;
        while (current != null) {
            if (current.id.equalsIgnoreCase(id)) {
                return current;
            }
            current = current.next;
        }
        return null;
    }

    // ---------------------------------------------------------------
    // 5. DELETE BY ID (re-link the nodes so the target is skipped)
    // ---------------------------------------------------------------
    boolean deleteAsset(String id) {
        if (head == null) {
            return false;
        }

        // Case 1: the node to delete is the HEAD
        if (head.id.equalsIgnoreCase(id)) {
            head = head.next;                   // head moves to the second node
            size--;
            return true;
        }

        // Case 2: the node is somewhere after the head
        Asset previous = head;
        Asset current = head.next;
        while (current != null) {
            if (current.id.equalsIgnoreCase(id)) {
                previous.next = current.next;   // skip over the node = deleted
                size--;
                return true;
            }
            previous = current;
            current = current.next;
        }
        return false;                           // ID not found
    }

    // ---------------------------------------------------------------
    // 6. DISPLAY ONLY "At Risk" ASSETS
    // ---------------------------------------------------------------
    void displayAtRisk() {
        boolean found = false;
        Asset current = head;
        while (current != null) {
            if (current.securityStatus.equalsIgnoreCase("At Risk")) {
                current.display();
                found = true;
            }
            current = current.next;
        }
        if (!found) {
            System.out.println("No assets are marked as At Risk.");
        } else {
            System.out.println("------------------------------------");
        }
    }

    // ---------------------------------------------------------------
    // OPTIONAL: FILE HANDLING (so data is not lost when program closes)
    // Each asset is saved as one line:  id|name|ip|type|status
    // ---------------------------------------------------------------
    void saveToFile(String fileName) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {
            Asset current = head;
            while (current != null) {
                writer.println(current.id + "|" + current.name + "|" + current.ipAddress
                        + "|" + current.deviceType + "|" + current.securityStatus);
                current = current.next;
            }
        } catch (IOException e) {
            System.out.println("Could not save to file: " + e.getMessage());
        }
    }

    void loadFromFile(String fileName) {
        File file = new File(fileName);
        if (!file.exists()) {
            return;                             // first run: nothing to load
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 5) {
                    addAsset(parts[0], parts[1], parts[2], parts[3], parts[4]);
                }
            }
        } catch (IOException e) {
            System.out.println("Could not load file: " + e.getMessage());
        }
    }
}
