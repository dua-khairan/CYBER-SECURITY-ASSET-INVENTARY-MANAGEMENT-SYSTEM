// Asset.java
// This class is ONE NODE of the linked list.
// Each node stores the data of one asset + a pointer ("next") to the next node.

class Asset {
    // ----- Data of one asset -----
    String id;
    String name;
    String ipAddress;
    String deviceType;
    String securityStatus;   // "Secure", "At Risk" or "Under Review"

    // ----- The link to the next node in the list -----
    Asset next;

    // Constructor: runs when we create a new Asset
    Asset(String id, String name, String ipAddress, String deviceType, String securityStatus) {
        this.id = id;
        this.name = name;
        this.ipAddress = ipAddress;
        this.deviceType = deviceType;
        this.securityStatus = securityStatus;
        this.next = null;    // a brand-new node points to nothing yet
    }

    // Prints this one asset nicely
    void display() {
        System.out.println("------------------------------------");
        System.out.println("ID              : " + id);
        System.out.println("Name            : " + name);
        System.out.println("IP Address      : " + ipAddress);
        System.out.println("Device Type     : " + deviceType);
        System.out.println("Security Status : " + securityStatus);
    }
}
