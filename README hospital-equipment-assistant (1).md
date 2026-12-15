# Hospital Equipment Maintenance Assistant

A Java command-line tool that helps a hospital maintenance team answer one question quickly: **what needs servicing, and what's urgent?**

It loads an equipment register from CSV, checks every item against a date you give it, and tells you what's due, what's high priority and what it will roughly cost. Bad data gets caught and logged instead of crashing the program.

![Java](https://img.shields.io/badge/Java-standard%20library%20only-ED8B00?logo=openjdk&logoColor=white)
![Interface](https://img.shields.io/badge/interface-command%20line-333333)
![Curtin](https://img.shields.io/badge/Curtin%20University-COMP1007-1F3B5A)

<!-- Take a screenshot of a real run (menu + maintenance report), save it as docs/demo.png, then delete these comment markers:
![The maintenance report running in a terminal](docs/demo.png)
-->

## The catch

The brief banned most of the shortcuts a Java developer normally reaches for: no `ArrayList`, no `HashMap`, no `StringBuilder`, no `LocalDate`, and no `Scanner` for file reading or writing. So the date logic, the record loading and the searching are all written by hand on plain arrays.

## What it does

- **Equipment statistics.** Total items, operational vs unavailable, how many are due for maintenance on a given date, the percentage due, and the average cost of the items that are due.
- **Search by ID.** Find any item by its equipment ID (`EQ` followed by four digits). Input is trimmed and upper-cased, so `eq2001` works too.
- **Maintenance report.** Enter a date and get a formatted table of everything due on or before it, plus a count of the high-priority ones.
- **Audit log.** Every load, menu choice, search and report is written with a timestamp to `equipment_log.txt`.

## Quick look

```text
Loaded 50 equipment records.

============================================
 Hospital Equipment Maintenance Assistant
============================================

1. View Equipment Statistics
2. Search Equipment
3. Maintenance Report
4. Exit
Please select an option: 5
Error: enter a whole number from 1 to 4.
Please select an option: 2
Enter the equipment ID to search for: eq2001
Equipment ID: EQ2001
Equipment type: Patient Monitor
Department: Emergency
Status: Operational
Priority: High
Maintenance cost: $111.50

...

Please select an option: 3
Enter the report date (d/m/yyyy): 31/4/2026
Error: Invalid date: 31/4/2026
Enter the report date (d/m/yyyy): 15/10/2026
Maintenance report as at 15/10/2026
ID      Type                Department  Priority  Next due
EQ2016  Wheelchair          Surgery     High      15/10/2026
...

Total items requiring maintenance: 34
High priority items requiring maintenance: 9
```

The log file keeps a record of the session:

```text
15/10/2026 09:12:04 | Program started
15/10/2026 09:12:31 | Search EQ2001: found
15/10/2026 09:13:02 | Maintenance report for 15/10/2026: 34 due, 9 high priority
```

## Under the hood

**Loading an unknown number of records into a fixed-size array.** Without `ArrayList` the array size has to be known up front, and some rows might get rejected anyway. The loader reads the file twice: once to count the lines, then again to fill a temporary array. At the end it copies only the valid records into a new array of exactly the right size.

**Bad rows are skipped, not fatal.** A wrong number of fields, a cost that isn't a number, an impossible date, an unknown department, status or priority, a malformed ID or a duplicate ID. Each one is skipped, and the line number and reason are printed and logged so someone can go and fix the source data.

**A date class that knows the calendar.** `Date` (my own class, not `java.util.Date`) checks the number of days in each month and handles leap years properly, including the century rule: 2000 is a leap year, 1900 isn't. Comparing two dates goes year, then month, then day, and returns before, same or after.

**Encapsulation that actually holds.** Each `Equipment` object is composed of two `Date` objects, one for the last service and one for the next. The getters hand out copies rather than the originals, so outside code can't quietly change an item's maintenance dates.

**Input that gives you another go.** Menu choices, equipment IDs and dates are all validated in loops. A bad entry gets a clear message and another chance instead of an exception.

## Design

I wrote the pseudocode and UML before touching Java. How the program flows:

<img src="docs/flowchart.png" alt="Flowchart of the program: load the CSV, then loop through the menu until Exit" width="450">

The class structure:

```mermaid
classDiagram
    direction LR
    class Main {
        +main(String[] args)
    }
    class HospitalEquipmentAssistant {
        +loadEquipment(String fileName) Equipment[]
        +runStatistics(Equipment[] list)
        +runSearch(Equipment[] list)
        +runMaintenanceReport(Equipment[] list)
        +log(String message)
    }
    class Equipment {
        -String equipmentID
        -String equipmentType
        -String department
        -String status
        -String priority
        -double maintenanceCost
        -Date lastMaintenanceDate
        -Date nextMaintenanceDate
        +needMaintenance(Date reportDate) boolean
        +isOperational() boolean
        +isHighPriority() boolean
        +isValidID(String id) boolean
    }
    class Date {
        -int day
        -int month
        -int year
        +compareDate(Date other) int
        -validDate(int d, int m, int y) boolean
        -isLeapYear(int y) boolean
    }
    Main --> HospitalEquipmentAssistant
    HospitalEquipmentAssistant --> Equipment : loads into an array
    Equipment "1" *-- "2" Date : composition
```

## Testing

Every class was tested with normal, boundary and invalid inputs. A few of the cases:

| Case | Input | Result |
|---|---|---|
| Leap day | 29/2/2024 and 29/2/2025 | First accepted, second rejected |
| Due on the day | Next service 15/10/2026, report dates 15/10/2026 and 14/10/2026 | Due on the 15th, not due on the 14th |
| Impossible date | 31/4/2026 | Rejected, asks again |
| Menu boundary | 0, then 1 | 0 rejected, 1 accepted |
| Unknown ID | EQ9999 | "Not found" message, back to menu |
| Bad department | Cardiology | Rejected with the list of valid departments |
| Missing CSV | File removed | Clear error message, clean exit |

## Run it

```bash
javac *.java
java Main
```

Put `hospital_equipment.csv` in the same folder. No external libraries, just a JDK.

## What I'd add next

Sort the maintenance report so high-priority items come first. Right now you have to read the whole list to find the most urgent ones.
