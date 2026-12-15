
// FILE:      HospitalEquipmentAssistant.java
// AUTHOR:    Nur Majid 
// USERNAME:  23811816
// UNIT:      COMP1007 Programming Design and Implementation
// PURPOSE:   Loads the equipment CSV into an array of Equipment objects, reads and checks user input, runs the three menu options and writes the log file.
// COMMENTS:  All methods are static; the equipment array is passed in as a parameter. Bad CSV rows are skipped and logged, not loaded. SimpleDateFormat and java.util.Date are only used for the log timestamp.
// REQUIRES:  Equipment.java, Date.java, hospital_equipment.csv in the same folder. Creates or appends to equipment_log.txt.
// Last Mod:  15/10/2026

import java.io.*;
import java.util.*;
import java.text.SimpleDateFormat;

public class HospitalEquipmentAssistant {

    /*=========================CONSTANTS==========================*/
    // Files
    public static final String LOG_FILE = "equipment_log.txt";
    public static final String TIMESTAMP_FORMAT = "dd/MM/yyyy HH:mm:ss";

    //Assuming CSV file will continue to have same format
    public static final int HEADER_LINES = 1;
    public static final int NUM_FIELDS = 8;
    public static final int ID_FIELD = 0;
    public static final int TYPE_FIELD = 1;
    public static final int DEPT_FIELD = 2;
    public static final int STATUS_FIELD = 3;
    public static final int PRIORITY_FIELD = 4;
    public static final int COST_FIELD = 5;
    public static final int LAST_DATE_FIELD = 6;
    public static final int NEXT_DATE_FIELD = 7;

    

    //day/month/year text
    public static final int DATE_PARTS = 3;
    public static final int DAY_PART = 0;
    public static final int MONTH_PART = 1;
    public static final int YEAR_PART = 2;

    //Other values
    public static final int NOT_FOUND = -1;
    public static final int FILE_ERROR = -1;
    public static final double PERCENT = 100.0;
    //Format for the maintenance report
    public static final String REPORT_ROW = "%-8s%-20s%-12s%-10s%s";

    //create scanner obj for the user inputs
    private static Scanner scanner = new Scanner(System.in);




    /*=======================MENU========================================*/
    public static void displayMenu() {
        System.out.println();
        System.out.println("============================================");
        System.out.println(" Hospital Equipment Maintenance Assistant");
        System.out.println("============================================");
        System.out.println();
        System.out.println("1. View Equipment Statistics");
        System.out.println("2. Search Equipment");
        System.out.println("3. Maintenance Report");
        System.out.println("4. Exit");
    }



    /*=======================FILE LOADING========================================*/
    /*
      NAME: loadEquipment
      PURPOSE: Loads the CSV into an array of Equipment objects.
      IMPORTS: fileName (String)
      EXPORTS: equipmentList (Equipment array)
     */ 
    public static Equipment[] loadEquipment(String fileName) {
            Equipment[] equipmentList = new Equipment[0];
            int totalLines;

            totalLines = countLines(fileName);

            if (totalLines != FILE_ERROR) {
                if (totalLines <= HEADER_LINES){
                    System.out.println("Error: " + fileName + " contains no equipment records.");
                    System.out.println("Please check the file and try again.");
                    log("Load failed: " + fileName + " has no records");
                }
                else {
                    equipmentList = readRecords(fileName, totalLines - HEADER_LINES);
                }
            }

            return equipmentList;
        }


    /*=======================Count tuples of records========================================*/
    /*  NAME: countLines 
        PURPOSE: Count the nuumber of lines in the file to determine array size for the equipmentList.
        IMPORTS: fileName (String)
        EXPORTS: lineCount (int)
        REMARKS: throws IOException if the file cannot be opened or read
    */
    private static int countLines(String fileName){
        int lineCount = 0;
        FileInputStream fileStrm;
        InputStreamReader rdr;
        BufferedReader bufRdr;
        String line;

        try {
            fileStrm = new FileInputStream(fileName);
            rdr = new InputStreamReader(fileStrm);
            bufRdr = new BufferedReader(rdr);

            line = bufRdr.readLine();
            while (line != null) {
                lineCount++;
                line = bufRdr.readLine();
            }
            bufRdr.close();
        }
        catch (IOException errorDetails) {
            System.out.println("Could not read the file: " + errorDetails.getMessage());
            log("Load failed: " + errorDetails.getMessage());
            lineCount = FILE_ERROR;
        }

        return lineCount;
    }


    /*=======================Read records========================================*/
    /* NAME: readRecords (private)
        PURPOSE: Loop through the records and add valid ones to the list.
        IMPORTS: fileName (String), maxRecords (int)
        EXPORTS: equipmentList (Equipment array)
        REMARKS: Displays an error message if the file cannot be read.
    */  
    private static Equipment[] readRecords(String fileName, int maxRecords) {
        Equipment[] equipmentList = new Equipment[0];
        Equipment[] tempList = new Equipment[maxRecords];
        FileInputStream fileStrm;
        InputStreamReader rdr;
        BufferedReader bufRdr;
        String line;
        String skipReason;
        int validCount = 0;
        int skippedCount = 0;
        int lineNumber = HEADER_LINES;

        try {
            fileStrm = new FileInputStream(fileName);
            rdr = new InputStreamReader(fileStrm);
            bufRdr = new BufferedReader(rdr);

            line = bufRdr.readLine();
            line = bufRdr.readLine();
            while (line != null) {
                lineNumber++;
                if (!line.trim().isEmpty()) {
                    skipReason = addRecord(line, tempList, validCount);
                    if (skipReason.isEmpty()) {
                        validCount++;
                    }
                    else {
                        System.out.println("Skipping line " + lineNumber + ": " + skipReason);

                        log("Skipped line " + lineNumber + ": " + skipReason);

                        skippedCount++;
                    }
                }
                line = bufRdr.readLine();
            }
            bufRdr.close();

            equipmentList = new Equipment[validCount];
            for (int i = 0; i < validCount; i++) {
                equipmentList[i] = tempList[i];
            }

            log("Loaded " + validCount + " records, skipped " + skippedCount);
        }
        catch (IOException errorDetails) {
            System.out.println("Error reading file: "+ errorDetails.getMessage());

            log("Error reading file: " + errorDetails.getMessage());

            equipmentList = new Equipment[0];
        }

        return equipmentList;
    }


    /*=======================Add record========================================*/
    /* NAME: addRecord
        PURPOSE: Attempt to add a record to the list.
        IMPORTS: line (String), list (Equipment array), count (int)
        EXPORTS: skipReason (String)
    */
    private static String addRecord(String line, Equipment[] list, int count) {
        String skipReason = "";
        Equipment newItem;

        try {
            newItem = createEquipment(line);
            if (findIDInList(list, count, newItem.getEquipmentID()) == NOT_FOUND) {
                list[count] = newItem;
            }
            else {
                skipReason = "duplicate equipment ID " + newItem.getEquipmentID();
            }
        }
        catch (IllegalArgumentException errorDetails) {
            skipReason = errorDetails.getMessage();
        }

        return skipReason;
    }

    /*=======================Create equipment object========================================*/
    /* NAME: createEquipment
        PURPOSE: Builds one Equipment object from one CSV line.
        IMPORTS: line (String)
        EXPORTS: newItem (Equipment)
        REMARKS: throws IllegalArgumentException if wrong: no. fields, maintenance cost not a number or date not valid
    */
    private static Equipment createEquipment(String line) {

        String[] fields = line.split(",");

        double cost;
        Date lastDate;
        Date nextDate;
        Equipment newItem;

        if (fields.length != NUM_FIELDS) {
            throw new IllegalArgumentException("expected " + NUM_FIELDS + " fields but found " + fields.length);
        }

        for (int i = 0; i < NUM_FIELDS; i++) {
            fields[i] = fields[i].trim();
        }

        try {
            cost = Double.parseDouble(fields[COST_FIELD]);
        }
        catch (NumberFormatException errorDetails){
            throw new IllegalArgumentException("maintenance cost '" + fields[COST_FIELD] + "' is not a number");
        }

        lastDate = parseDate(fields[LAST_DATE_FIELD]);
        nextDate = parseDate(fields[NEXT_DATE_FIELD]);

        newItem = new Equipment(fields[ID_FIELD], fields[TYPE_FIELD], fields[DEPT_FIELD], fields[STATUS_FIELD], fields[PRIORITY_FIELD], cost, lastDate, nextDate);

        return newItem;
    }

    /*=======================Parse date========================================*/
    /* NAME:      parseDate (private)
        PURPOSE: Extracts the day, month and year from a text string and creates a Date object.
        IMPORTS: dateText (String)
        EXPORTS: newDate (Date)
        REMARKS: throws IllegalArgumentException if the text is not three whole numbers separated by "/" or is not a real date.
    */
    private static Date parseDate(String dateText) {

        String[] parts = dateText.split("/");

        int dayValue;
        int monthValue;
        int yearValue;
        Date newDate;

        if (parts.length != DATE_PARTS) {
            throw new IllegalArgumentException("date '" + dateText + "' is not in day/month/year format");
        }

        try {
            dayValue = Integer.parseInt(parts[DAY_PART]);
            monthValue = Integer.parseInt(parts[MONTH_PART]);
            yearValue = Integer.parseInt(parts[YEAR_PART]);
        }
        catch (NumberFormatException errorDetails){
            throw new IllegalArgumentException("date '" + dateText + "' contains non-numeric parts");
        }

        //create Date obj
        newDate = new Date(dayValue, monthValue, yearValue);

        return newDate;
    }


    /*=======================Find ID in list========================================*/
    /*
        NAME:      findIDInList (private)
        PURPOSE:   Search Linearly through the first count items for searchID.
        IMPORTS:   list (Equipment array), count (int), searchID (String)
        EXPORTS:   foundIndex (int)
    */
    private static int findIDInList(Equipment[] list, int count, String searchID) {

        int foundIndex = NOT_FOUND; 
        int i = 0;

        while (i < count && foundIndex == NOT_FOUND) {
            if (list[i].getEquipmentID().equals(searchID)) {
                foundIndex = i;
            }
            i++;
        }

        return foundIndex;
    }


    /*=========================USER INPUT================================*/
    /*  NAME: inputInteger
        PURPOSE: Validate user inputs.
        IMPORTS: prompt (String), min (int), max (int)
        EXPORTS: value (int)
    */
    public static int inputInteger(String prompt, int min, int max) {
        String errorMessage = "Error: enter a whole number from " + min + " to " + max + ".";
        String userText;
        boolean valid = false;
        int value = min;

        do {
            System.out.print(prompt);
            userText = scanner.nextLine();

            try {
                value = Integer.parseInt(userText.trim());
                if (value >= min && value <= max){
                    valid = true;
                }
                else {
                    System.out.println(errorMessage);
                }
            }
            catch (NumberFormatException errorDetails) {
                System.out.println(errorMessage);
            }
        } while (!valid);

        return value;
    }

    //------------------input equipment ID----------------------------------------
    /*  NAME: inputEquipmentID (private)
        PURPOSE: Reads an equipment ID in the correct format (EQ + four digits).
        IMPORTS: prompt (String)
        EXPORTS: validID (String)
        REMARKS: convert to uppercase if input is in lowercase.
    */
    private static String inputEquipmentID(String prompt) {
        String validID;
        boolean valid = false;

        do {
            System.out.print(prompt);
            validID = scanner.nextLine().trim().toUpperCase();
            if (Equipment.isValidID(validID)) {
                valid = true;
            }
            else {
                System.out.println("Error: an equipment ID is EQ followed "  + "by four digits, e.g. EQ2001");
            }
        } while (!valid);

        return validID;
    }

    //------------------input Date----------------------------------------
    /*  NAME: inputDate
        PURPOSE: Reads a date in the correct format (d/m/yyyy) and returns a Date object.
        IMPORTS: prompt (String)
        EXPORTS: enteredDate (Date)
    */
    private static Date inputDate(String prompt) {
        Date enteredDate = null;
        String userText;
        boolean valid = false;

        do {
            System.out.print(prompt);
            userText = scanner.nextLine();
            try {
                enteredDate = parseDate(userText.trim());
                valid = true;
            }
            catch (IllegalArgumentException errorDetails) {
                System.out.println("Error: " + errorDetails.getMessage());
            }
        } while (!valid);
        System.out.println();

        return enteredDate;
    }

    //------------------close input-------------------------------------
    public static void closeInput() {
        scanner.close();
    }



    /*=========================STATISTICS================================*/
    /*  NAME: runStatistics
        PURPOSE: Display the satistics of the equipment list for the given report date.
        IMPORTS: equipmentList (Equipment array)
        EXPORTS: none
        ASSERTION: equipmentList holds at least one item
    */
    public static void runStatistics(Equipment[] equipmentList) {

        Date reportDate = inputDate("Enter the date to assess maintenance against (d/m/yyyy): ");

        int total = equipmentList.length;
        int operational = countOperational(equipmentList);
        int unavailable = total - operational;
        int dueCount = countRequiringMaintenance(equipmentList, reportDate);
        double duePercent = dueCount * PERCENT / total;
        double averageCost;
        String averageText;

        if (dueCount == 0) {
            averageText = "not applicable (no items require maintenance)";
        }
        else {
            averageCost = sumCostRequiringMaintenance(equipmentList, reportDate) / dueCount;
            averageText = "$" + String.format("%.2f", averageCost);
        }

        //Display the statistics
        System.out.println();
        System.out.println("============================================");
        System.out.println(" Hospital Equipment Maintenance Statistics");
        System.out.println("============================================");
        System.out.println("Equipment statistics as at " + reportDate.toString());
        System.out.println("Total equipment items: " + total);
        System.out.println("Operational items: " + operational);
        System.out.println("Unavailable items: " + unavailable);
        System.out.println("Items requiring maintenance: " + dueCount);
        System.out.println("Percentage requiring maintenance: " + String.format("%.2f", duePercent) + "%");
        System.out.println("Average maintenance cost of items requiring " + "maintenance: " + averageText);

        //Log the statistics
        log("Statistics for " + reportDate.toString() + ": total " + total + ", operational " + operational + ", unavailable " + unavailable + ", due " + dueCount + ", average " + averageText);
    }



    /*=========================CALCULATION================================*/
    //-----------------------COUNT OPERATIONAL ITEMS-----------------------------
    /*  NAME: countOperational
        PURPOSE: Counts number of operational items.
        IMPORTS: equipmentList (Equipment array)
        EXPORTS: count (int)
    */
    private static int countOperational(Equipment[] equipmentList) {
        int count = 0;

        for (int i = 0; i < equipmentList.length; i++) {
            if (equipmentList[i].isOperational()){
                count++;
            }
        }

        return count;
    }

    //--------------COUNT ITEMS REQUIRING MAINTENANCE-----------------------------
    /* NAME: countRequiringMaintenance
        PURPOSE: Counts the items due on or before reportDate.
        IMPORTS: equipmentList (Equipment array), reportDate (Date)
        EXPORTS: count (int)
    */
    private static int countRequiringMaintenance(Equipment[] equipmentList, Date reportDate) {

        int count = 0;
        for (int i = 0; i < equipmentList.length; i++) {
            if (equipmentList[i].needMaintenance(reportDate)){
                count++;
            }
        }

        return count;
    }

    //--------------Calcaulate the total maintenance cost------------------------
    /*  NAME: sumCostRequiringMaintenance
        PURPOSE: Adds up the maintenance cost of the items due on or before reportDate.
        IMPORTS: equipmentList (Equipment array), reportDate (Date)
        EXPORTS: totalCost (double)
    */
    private static double sumCostRequiringMaintenance(Equipment[] equipmentList, Date reportDate) {
        double totalCost = 0.0;

        for (int i = 0; i < equipmentList.length; i++) {
            if (equipmentList[i].needMaintenance(reportDate)) {
                totalCost = totalCost + equipmentList[i].getMaintenanceCost();
            }
        }

        return totalCost;
    }



    /*=========================SEARCH================================*/
    public static void runSearch(Equipment[] equipmentList) {

        String searchID = inputEquipmentID("Enter the equipment ID to search for: ");

        int foundIndex = findIDInList(equipmentList, equipmentList.length, searchID);
        Equipment found;

        if (foundIndex == NOT_FOUND) {
            System.out.println("No equipment item with ID " + searchID + " was found.");
            log("Search " + searchID + ": not found");
        }
        else {
            found = equipmentList[foundIndex];
            System.out.println("Equipment ID:   " + found.getEquipmentID());
            System.out.println("Equipment type: "+ found.getEquipmentType());
            System.out.println("Department: " + found.getDepartment());
            System.out.println("Status: " + found.getStatus());
            System.out.println("Priority:   " + found.getPriority());
            System.out.println("Maintenance cost: $" + String.format("%.2f", found.getMaintenanceCost()));

            log("Search " + searchID + ": found");
        }
    }


    /*=========================MAINTENANCE REPORT===============================*/
    /*  NAME: runMaintenanceReport
        PURPOSE: Display a report of all equipment items that require maintenance on or before the report date.
        IMPORTS: equipmentList (Equipment array)
        EXPORTS: none
    */
    public static void runMaintenanceReport(Equipment[] equipmentList) {

        Date reportDate = inputDate("Enter the report date (d/m/yyyy): ");

        int dueCount = 0;
        int highCount = 0;
        Equipment item;

        System.out.println("Maintenance report as at " + reportDate.toString());
        System.out.println(String.format(REPORT_ROW, "ID", "Type", "Department", "Priority", "Next due"));

        //Loop through the equipment list and print the items that require maintenance
        for (int i = 0; i < equipmentList.length; i++) {
            item = equipmentList[i];
            if (item.needMaintenance(reportDate)) {
                System.out.println(String.format(REPORT_ROW, item.getEquipmentID(), item.getEquipmentType(), item.getDepartment(), item.getPriority(), item.getNextMaintenanceDate().toString()));
                dueCount++;
                if (item.isHighPriority()) {
                    highCount++;
                }
            }
        }
        System.out.println();
        if (dueCount == 0) {
            System.out.println("No equipment requires maintenance on or " + "before this date.");
        }
        System.out.println("Total items requiring maintenance: " + dueCount);
        System.out.println("High priority items requiring maintenance: " + highCount);

        log("Maintenance report for " + reportDate.toString() + ": " + dueCount + " due, " + highCount + " high priority");
    }


    /*=========================LOGGING===============================*/
    public static void log(String message) {
        SimpleDateFormat formatter = new SimpleDateFormat(TIMESTAMP_FORMAT);
        String timeStamp = formatter.format(new java.util.Date());
        FileOutputStream fileStrm;
        PrintWriter pw;

        try {
            fileStrm = new FileOutputStream(LOG_FILE, true);
            pw = new PrintWriter(fileStrm);
            pw.println(timeStamp + " | " + message);

            pw.close();
        }
        catch (IOException errorDetails){
            System.out.println("Warning: could not write to the log file.");
        }
    }
}
