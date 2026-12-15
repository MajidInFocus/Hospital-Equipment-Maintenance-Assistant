
// FILE:      Date.java
// AUTHOR:    Nur Majid Nor Kalam
// USERNAME:  23811816
// UNIT:      COMP1007 Programming Design and Implementation
// PURPOSE:   Stores one calendar date, checks that it is a real date and compares it with another date.
// REFERENCE: 
// COMMENTS:  Years are limited to 1901 - 2100. Leap years use the 4/100/400 rule.
// REQUIRES:  None.
// Last Mod:  20/10/2026


public class Date {

    /*=============================CONSTANTS============================*/

    //For compare Date
    public static final int BEFORE = -1;
    public static final int SAME = 0;
    public static final int AFTER = 1;

    //valide date range
    public static final int MIN_YEAR = 1901;
    public static final int MAX_YEAR = 2100;

    // Default date values (1/1/2000)
    public static final int DEFAULT_DAY = 1;
    public static final int DEFAULT_MONTH = 1;
    public static final int DEFAULT_YEAR = 2000;

    //calender rules
    public static final int MIN_DAY = 1;
    public static final int MIN_MONTH = 1;
    public static final int MAX_MONTH = 12;

    public static final int DAYS_LONGER_MONTH = 31;
    public static final int DAYS_SHORTER_MONTH = 30;
    public static final int DAYS_FEBRUARY = 28;
    public static final int DAYS_LEAP_FEBRUARY = 29;

    public static final int NO_DAYS = 0;
    public static final int LEAP_CYCLE = 4;
    public static final int CENTURY = 100;
    public static final int LEAP_CENTURY_CYCLE = 400;

    /*=============================CLASS FIELDS============================*/
    private int day;
    private int month;
    private int year;



    /*=============================CONSTRUCTORS============================*/
    /* NAME: Date
       PURPOSE: Creates a Date obj with default values
       IMPORTS: none
       EXPORTS: address of the new Date obj
    */
    public Date(){
        day = DEFAULT_DAY;
        month = DEFAULT_MONTH;
        year = DEFAULT_YEAR;
    }


    /*-------------------With Params-------------------*/
    /*  NAME: Date 
        PURPOSE: Creates a Date with the supplied values
        IMPORTS: inDay (int), inMonth (int), inYear (int)
        EXPORTS: address of the new Date object
        ASSERTION: the object will hold a valid calendar date
        REMARKS: throws IllegalArgumentException if the three values do not form a real date between MIN_YEAR and MAX_YEAR.
    */
    public Date(int inDay, int inMonth, int inYear){
        if (validDate(inDay, inMonth, inYear)) {
            day = inDay;
            month = inMonth;
            year = inYear;
        }
        else {
            throw new IllegalArgumentException("Invalid date: " + inDay + "/" + inMonth + "/" + inYear);
        }
    }

    /*-------------------With Params [COPY]------------------*/
    /*  NAME: Date
        PURPOSE: Creates a new obj with same params.
        IMPORTS: inDate (Date)
        EXPORTS: address of the new Date object
        REMARKS: validation is not needed because inDate is already a valid date.
    */
    public Date(Date inDate){
        day = inDate.getDay();
        month = inDate.getMonth();
        year = inDate.getYear();
    }



    /*=============================ACCESSORS============================*/
    /* NAME: getDay, getMonth AND getYear
       PURPOSE: Return the day, month or year field.
       IMPORTS: none
       EXPORTS: the field value of int type
    */
    public int getDay() {
        return day;
    }

    public int getMonth() {
        return month;
    }

    public int getYear(){
        return year;
    }



    /*=============================MUTATORS============================*/
    /*------------set day----------------------------*/
    /* NAME: setDay (mutator)
       PURPOSE: Stores inDay if it forms a valid date with the current month and year.
       IMPORTS: inDay (int)
       EXPORTS: none
       REMARKS: throws IllegalArgumentException if the date is invalid
    */
    public void setDay(int inDay) {
        if (validDate(inDay, month, year)) {
            day = inDay;
        }
        else {
            throw new IllegalArgumentException("Day " + inDay + " does not exist in " + month + "/" + year);
        }
    }

    /*---------------set month----------------------------*/
    /* NAME: setMonth 
       PURPOSE: Stores inMonth if it forms a valid date with the current day and year.
       IMPORTS: inMonth (int)
       EXPORTS: none
       REMARKS: throws IllegalArgumentException if the date is invalid.
    */
    public void setMonth(int inMonth){
        if (validDate(day, inMonth, year)){
            month = inMonth;
        }
        else {
            throw new IllegalArgumentException("Month " + inMonth  + " is invalid for day " + day + " in " + year);
        }
    }

    /*------------set year----------------------------*/
    /* NAME: setYear 
       PURPOSE: Stores inYear if it forms a valid date with the current day and month.
       IMPORTS: inYear (int)
       EXPORTS: none
       REMARKS: throws IllegalArgumentException if the date is invalid
    */
    public void setYear(int inYear) {
        if (validDate(day, month, inYear)) {
            year = inYear;
        }
        else {
            throw new IllegalArgumentException("Year " + inYear + " is invalid for " + day + "/" + month);
        }
    }



    /*=============================METHODS============================*/
    /*---------------compare Date----------------------------*/
    /* NAME: compareDate
       PURPOSE: Check if given Date is the same as, or after inDate: Compare year -> month -> day
       IMPORTS: inDate (Date)
       EXPORTS: result (int)
       ASSERTION: 
        - Pre: inDate is not null. 
        - Post: neither date changes.
    */
    public int compareDate(Date inDate) {
        int result = SAME;

        if (year < inDate.getYear()){
            result = BEFORE;
        }
        else if (year > inDate.getYear()) {
            result = AFTER; 
        }
        else if (month < inDate.getMonth()) {
            result = BEFORE;
        }
        else if (month > inDate.getMonth()){
            result = AFTER;
        }
        else if (day < inDate.getDay()) {
            result = BEFORE;
        }
        else if (day > inDate.getDay()) {
            result = AFTER;
        }

        return result;
    }

    /*---------------Compare equal to---------------------------*/
    /* NAME: equals
       PURPOSE: check if inObject is a Date with the same day, month and year.
       IMPORTS: inObject (Object)
       EXPORTS: isSame (boolean)
    */
    public boolean equals(Object inObject) {
        boolean isSame = false;
        Date otherDate;

        if (inObject instanceof Date){
            otherDate = (Date)inObject;
            isSame = (compareDate(otherDate) == SAME);
        }

        return isSame;
    }

    /*---------------Convert to date format----------------------------*/
    /* NAME: toString
       PURPOSE: Returns the date as day/month/year text.
       IMPORTS: none
       EXPORTS: dateString (String)
    */
    public String toString() {
        String dateString = day + "/" + month + "/" + year;

        return dateString;
    }

    /*---------------Validate Date----------------------------*/
    /* NAME: validDate
       PURPOSE: check if the date is within the range.
       IMPORTS: inDay, inMonth, inYear (int)
       EXPORTS: isValid (boolean)
    */
    private boolean validDate(int inDay, int inMonth, int inYear) {
        boolean isValid = false; 

        if (inYear >= MIN_YEAR && inYear <= MAX_YEAR && inMonth >= MIN_MONTH && inMonth <= MAX_MONTH) {
            if (inDay >= MIN_DAY && inDay <= daysInMonth(inMonth, inYear)){
                isValid = true;
            }
        }

        return isValid;
    }



    /*===========================HELPER METHODS============================*/
    //-----------------------Find num of days in a month-------------------------------------
    /* NAME: daysInMonth
       PURPOSE: Returns how many days inMonth has in inYear.
       IMPORTS: inMonth, inYear (int)
       EXPORTS: numDays (int) 
    */
    private int daysInMonth(int inMonth, int inYear) {
        int numDays;

        if( inMonth == 1 || inMonth == 3 || inMonth == 5 || inMonth == 7 || inMonth == 8 || inMonth == 10 || inMonth == 12 ) {
            numDays = DAYS_LONGER_MONTH;
        }
        else if( inMonth == 4 || inMonth == 6 || inMonth == 9 || inMonth == 11 ) {
            numDays = DAYS_SHORTER_MONTH;
        }
        else if( inMonth == 2 ) {
            if( isLeapYear(inYear) ) {
                numDays = DAYS_LEAP_FEBRUARY;
            }
            else{
                numDays = DAYS_FEBRUARY;
            }
        }
        else{
            numDays = NO_DAYS;
        }

        return numDays;
    }

    /*-----------------------Check if leap year---------------------*/
    /*  NAME: isLeapYear 
        PURPOSE: Check if inYear is a leap year.
        IMPORTS: inYear (int)
        EXPORTS: isLeap (boolean)
    */
    private boolean isLeapYear(int inYear){
        boolean isLeap = (inYear % LEAP_CYCLE == 0 && inYear % CENTURY != 0) || (inYear % LEAP_CENTURY_CYCLE == 0);
        return isLeap;
    }
}
