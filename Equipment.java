
// FILE:      Equipment.java
// AUTHOR:    Nur Majid
// USERNAME:  23811816
// UNIT:      COMP1007 Programming Design and Implementation
// PURPOSE:   Stores one hospital equipment item. Every value is checked before it is stored and the item can say if it needs  maintenance, is operational or is high priority.
// COMMENTS:  Each Equipment owns two Date objects. The dates are copied in and out, so they cannot be changed from outside.
// REQUIRES:  Date.java
// Last Mod:  05/10/2026

public class Equipment {

    /*=========================CONSTANTS==========================*/
    // Valid values
    public static final String OPERATIONAL = "Operational";
    public static final String UNAVAILABLE = "Unavailable";
    public static final String HIGH = "High";
    public static final String MEDIUM = "Medium";
    public static final String LOW = "Low";
    private static final String[] VALID_DEPARTMENTS = {"Emergency", "ICU", "Imaging", "Surgery"};
    private static final String[] VALID_STATI = {OPERATIONAL, UNAVAILABLE};
    private static final String[] VALID_PRIORITIES = {HIGH, MEDIUM, LOW};

    //Rules and defaults
    public static final String ID_PREFIX = "EQ";
    public static final int ID_LENGTH = 6;
    public static final double MIN_COST = 0.0;
    public static final double TOLERANCE = 0.0001;
    public static final String DEFAULT_ID = "EQ0000";
    public static final String DEFAULT_TYPE = "Unknown";


    /*=========================CLASS FIELDS============================*/
    private String equipmentID;
    private String equipmentType;
    private String department;
    private String status;
    private String priority;
    private double maintenanceCost;
    private Date lastMaintenanceDate;
    private Date nextMaintenanceDate;



    /*=========================CONSTRUCTORS============================*/
    //--------------Default---------------------
    /* NAME: Equipment (default constructor)
        PURPOSE: Creates an Equipment object holding valid placeholder values.
        IMPORTS: none
        EXPORTS: address of the new Equipment object
    */
    public Equipment(){
        equipmentID = DEFAULT_ID;
        equipmentType = DEFAULT_TYPE;
        department = VALID_DEPARTMENTS[0]; 
        status = OPERATIONAL;
        priority = LOW;
        maintenanceCost = MIN_COST;
        //create Date objs
        lastMaintenanceDate = new Date();
        nextMaintenanceDate = new Date();
    }

    //-------------------With Parameters-------------------
    /*  NAME: Equipment
        PURPOSE: Creates a validated Equipment object.
        IMPORTS: inID, inType, inDept, inStatus, inPriority (String), inCost (double), inLast, inNext (Date)
        EXPORTS: address of the new Equipment object
        REMARKS: throws IllegalArgumentException when any of the values are invalid
    */
    public Equipment(String inID, String inType, String inDept, String inStatus, String inPriority,double inCost, Date inLast, Date inNext) {
        setEquipmentID(inID);
        setEquipmentType(inType); 
        setDepartment(inDept); 
        setStatus(inStatus);
        setPriority(inPriority);
        setMaintenanceCost(inCost);
        setLastMaintenanceDate(inLast); 
        setNextMaintenanceDate(inNext);
    }

    //-------------------Copy of with Params-------------------
    /*  NAME:      Equipment
        PURPOSE:   Creates an independent Equipment with the same values.
        IMPORTS:   inEquipment (Equipment)
        EXPORTS:   address of the new Equipment object
    */
    public Equipment(Equipment inEquipment) {
        equipmentID = inEquipment.getEquipmentID();
        equipmentType = inEquipment.getEquipmentType();
        department = inEquipment.getDepartment();
        status = inEquipment.getStatus();
        priority = inEquipment.getPriority();
        maintenanceCost = inEquipment.getMaintenanceCost();
        lastMaintenanceDate =inEquipment.getLastMaintenanceDate();
        nextMaintenanceDate = inEquipment.getNextMaintenanceDate();
    }


    /*=========================ACCESSORS============================*/

    ///get equipmentID
    public String getEquipmentID(){
        return equipmentID;
    }
    //get equipmentType
    public String getEquipmentType(){
        return equipmentType;
    }
    //get department
    public String getDepartment(){
        return department;
    }
    //get status
    public String getStatus(){
        return status;
    }
    //get priority
    public String getPriority(){
        return priority;
    }
    //get maintenanceCost
    public double getMaintenanceCost(){
        return maintenanceCost;
    }

    //get a copy of the last maintenance date
    public Date getLastMaintenanceDate() {
        Date dateCopy = new Date(lastMaintenanceDate);
        return dateCopy; 
    }
    //get a copy of the next maintenance date 
    public Date getNextMaintenanceDate(){
        Date dateCopy = new Date(nextMaintenanceDate);
        return dateCopy;
    }




    /*=========================MUTATORS============================*/
    /* NAME: setEquipmentID
        PURPOSE: Stores the ID if it is "EQ" followed by four digits.
        IMPORTS: inID (String)
        EXPORTS: none
        REMARKS: throws IllegalArgumentException if the ID is invalid.
    */ 
    public void setEquipmentID(String inID){
        if (isValidID(inID)){
            equipmentID = inID;
        }
        else {
            throw new IllegalArgumentException( "Equipment ID must be EQ followed by four digits, " + "e.g. EQ2001");
        }
    }

    /* NAME: setEquipmentType
        PURPOSE: Stores the type if it is not empty or just spaces.
        IMPORTS: inType (String)
        EXPORTS: none
        REMARKS: throws IllegalArgumentException if the type is blank
    */
    public void setEquipmentType(String inType){
        if (inType != null && !inType.trim().isEmpty()) {
            equipmentType = inType;
        }
        else {
            throw new IllegalArgumentException( "Equipment type must not be blank");
        }
    }

    /*  NAME: setDepartment
        PURPOSE:Stores the department if it is a valid department.
        IMPORTS: inDept (String)
        EXPORTS: none
        REMARKS: throw IllegalArgumentException if it is not valid.
    */
    public void setDepartment(String inDept) {
        if (isInList(inDept, VALID_DEPARTMENTS)) {
            department = inDept;
        }
        else{
            throw new IllegalArgumentException("Department must be Emergency, ICU, Imaging or Surgery");
        }
    }

    /*  NAME: setStatus 
        PURPOSE: Stores the status if it is Operational or Unavailable.
        IMPORTS: inStatus (String)
        EXPORTS: none
        REMARKS: throws IllegalArgumentException if it is not valid.
    */
    public void setStatus(String inStatus){
        if (isInList(inStatus, VALID_STATI)) {
            status = inStatus;
        }
        else {
            throw new IllegalArgumentException("Status must be Operational or Unavailable");
        }
    }

    /*  NAME: setPriority (mutator)
        PURPOSE: Stores the priority if it is High, Medium or Low.
        IMPORTS: inPriority (String)
        EXPORTS: none
        REMARKS: throws IllegalArgumentException if it is not valid
    */
    public void setPriority(String inPriority) {
        if (isInList(inPriority, VALID_PRIORITIES)){
            priority = inPriority;
        }
        else {
            throw new IllegalArgumentException("Priority must be High, Medium or Low");
        }
    }

    /* NAME: setMaintenanceCost (mutator)
        PURPOSE: Stores the cost if it is zero or positive.
        IMPORTS: inCost (double)
        EXPORTS:none
        REMARKS: Throws IllegalArgumentException if the cost is negative.
    */
    public void setMaintenanceCost(double inCost){
        if (inCost >= MIN_COST) {
            maintenanceCost = inCost;
        }
        else {
            throw new IllegalArgumentException( "Maintenance cost cannot be negative");
        }
    }

    /*  NAME: setLastMaintenanceDate (mutator)
        PURPOSE: Stores a copy of the supplied date.
        IMPORTS: inDate (Date)
        EXPORTS: none
        REMARKS: throw IllegalArgumentException if inDate is null
    */
    public void setLastMaintenanceDate(Date inDate){
        if (inDate != null){
            lastMaintenanceDate = new Date(inDate);
        }
        else {
            throw new IllegalArgumentException("Last maintenance date must be supplied");
        }
    }

    /* NAME: setNextMaintenanceDate (mutator)
        PURPOSE: Stores a copy of the supplied date.
        IMPORTS:inDate (Date)
        EXPORTS: none
        REMARKS: Throws IllegalArgumentException if inDate is null.
    */
    public void setNextMaintenanceDate(Date inDate){
        if (inDate != null){
            nextMaintenanceDate = new Date(inDate);
        }
        else{
            throw new IllegalArgumentException( "Next maintenance date must be supplied");
        }
    }



    /*======================METHODS============================*/

    //-----------Check for maintenance needs---------------
    /*  NAME: needMaintenance
        PURPOSE: Checks if the next maintenance date is before or equal to the report date.
        IMPORTS: reportDate (Date)
        EXPORTS: isDue (boolean)
        REMARKS: reportDate CANNOT be null.
    */
    public boolean needMaintenance(Date reportDate){
        boolean isDue = (nextMaintenanceDate.compareDate(reportDate) != Date.AFTER);

        return isDue;
    }



    //-----------Check for equipment status ---------------
    /*  NAME: isOperational
        PURPOSE: Checks if the status is Operational.
        IMPORTS: none
        EXPORTS: isOp (boolean)
    */
    public boolean isOperational() {
        boolean isOp = status.equals(OPERATIONAL); 

        return isOp;
    }



    //------------------check for priority---------------------
    /* NAME: isHighPriority
     PURPOSE: See if the priority is High.
     IMPORTS: none
     EXPORTS: isHigh (boolean)
    */
    public boolean isHighPriority() {
        boolean isHigh = priority.equals(HIGH);

        return isHigh;
    }


    //---------------Convert to readable format-------------------
    /* NAME: toString
        PURPOSE: Returns a readable format summary of the item.
        IMPORTS: none
        EXPORTS: equipmentString (String)
    */
    public String toString() {
        String equipmentString = equipmentID + " | " + equipmentType + " | " + department + " | " + status + " | " + priority + " | $" + String.format("%.2f", maintenanceCost) + " | last: " + lastMaintenanceDate.toString() + " | next: " + nextMaintenanceDate.toString();

        return equipmentString;
    }



    //-------------Make comparison between Equipment objects-------------------
    /* NAME: equals
        PURPOSE: Check if inObject is an Equipment with the same values for all fields.
        IMPORTS: inObject (Object)
        EXPORTS: isSame (boolean)
    */
    public boolean equals(Object inObject){
        boolean isSame = false;

        Equipment other;
        if (inObject instanceof Equipment) {

            other = (Equipment)inObject;

            isSame = equipmentID.equals(other.getEquipmentID()) &&
                     equipmentType.equals(other.getEquipmentType()) &&
                     department.equals(other.getDepartment()) &&
                     status.equals(other.getStatus()) &&
                     priority.equals(other.getPriority()) &&
                     Math.abs(maintenanceCost - other.getMaintenanceCost()) < TOLERANCE &&
                     lastMaintenanceDate.equals(other.getLastMaintenanceDate()) &&
                     nextMaintenanceDate.equals(other.getNextMaintenanceDate());
        }

        return isSame;
    }



    //---------------ID Validation------------------------------------------
    /* NAME: isValidID
        PURPOSE: Check if the ID is "EQ" followed by four digits.
        IMPORTS: inID (String)
        EXPORTS: isValid (boolean)
    */
    public static boolean isValidID(String inID) {
        boolean isValid = false;
        int i;

        if (inID.length() == ID_LENGTH && inID.startsWith(ID_PREFIX)){

            isValid = true;

            i = ID_PREFIX.length();
            while (isValid && i < ID_LENGTH) {
                if (!Character.isDigit(inID.charAt(i))) {
                    isValid = false;
                }
                i++;
            }
        }

        return isValid;
    }




    /*=========================HELPER METHODS============================*/


    /*  NAME: isInList
        PURPOSE: Check if a value in a list is valid.
        IMPORTS: value (String), list (String array)
        EXPORTS: found (boolean)
    */
    private boolean isInList(String value, String[] list) {
        boolean found = false;
        int i = 0;

        while (!found && i < list.length) {
            if (value.equals(list[i])) {
                found = true;
            }
            i++;
        }

        return found;
    }
}
