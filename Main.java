
// FILE:      Main.java
// AUTHOR:    Nur Majid
// USERNAME:  23811816
// UNIT:      COMP1007 Programming Design and Implementation
// PURPOSE:   Starts the program. Loads the equipment data, then shows the menu until the user picks Exit.
// COMMENTS:  The menu options are constants, so the switch uses no literal numbers.
// REQUIRES:  HospitalEquipmentAssistant.java, Equipment.java, Date.java
// Last Mod:  18/10/2026

public class Main {
    public static final String CSV_FILE = "hospital_equipment.csv";

    //Menu options
    public static final int STATISTICS = 1;
    public static final int SEARCH = 2;
    public static final int REPORT = 3;
    public static final int EXIT = 4;


    public static void main(String[] args) {
        Equipment[] equipmentList;
        int choice;

        HospitalEquipmentAssistant.log("Program started");
        equipmentList =HospitalEquipmentAssistant.loadEquipment(CSV_FILE);

        if (equipmentList.length == 0) {
            System.out.println("No equipment records were loaded. " + "The program will now exit.");

            HospitalEquipmentAssistant.log("Program exited: no records loaded");
        }
        else {
            System.out.println("Loaded " + equipmentList.length + " equipment records.");
            do {
                HospitalEquipmentAssistant.displayMenu();
                choice = HospitalEquipmentAssistant.inputInteger("Please select an option: ", STATISTICS, EXIT);

                HospitalEquipmentAssistant.log("Menu option " + choice + " selected");

                switch (choice){
                    case STATISTICS:
                        HospitalEquipmentAssistant.runStatistics(equipmentList);
                        break;
                    case SEARCH:
                        HospitalEquipmentAssistant.runSearch(equipmentList);
                        break;
                    case REPORT:
                        HospitalEquipmentAssistant.runMaintenanceReport(equipmentList);
                        break;
                    case EXIT:
                        System.out.println("Goodbye.");
                        break;
                    default:
                        System.out.println("Invalid choice.");
                        break;
                }
            } while (choice != EXIT);

            HospitalEquipmentAssistant.log("Program exited...");
        }

        HospitalEquipmentAssistant.closeInput();
    }
}
