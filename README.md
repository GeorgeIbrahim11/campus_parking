# Campus Parking Management

A Java 17 console application for Scenario C - Campus Parking. It demonstrates six integrated design patterns:

1. **MVC** - `ParkingController`, `ParkingView`, and the model classes.
2. **Strategy** - interchangeable staff and visitor parking-fee policies.
3. **Observer** - driver notifications and occupancy/audit updates after reservation events.
4. **State** - active, cancelled, and completed reservation states.
5. **Composite** - campus parking lot contains zones, and zones contain parking spaces.
6. **Iterator** - traverses all parking spaces without exposing the internal zone structure.

## Requirements

- JDK 17 or newer (JDK 21 is also fine).
- Visual Studio Code with Microsoft's **Extension Pack for Java** for the Java Run/Debug buttons.
- Code Runner is optional. The workspace is configured to make its Java Run Code button call `run.bat` instead of compiling only the current file.
- Maven is optional. The project can be compiled and run with the included Windows batch files without installing Maven.

## Important: open the correct folder

Open the folder that directly contains `pom.xml`, `.vscode`, `build.bat`, and `src`:

Open the extracted `CampusParkingManagement` folder on your computer.

In VS Code, choose **File > Open Folder** and select that folder. Alternatively, open `CampusParkingManagement.code-workspace` from that folder. Do not open `src`, `src\\main\\java`, or `src\\main\\java\\campusparking` as the workspace.

## Run in VS Code

1. Install Microsoft's **Extension Pack for Java** (`vscjava.vscode-java-pack`) if it is not already installed.
2. Open the project root folder described above.
3. If VS Code asks whether to trust the folder, choose **Trust**.
4. Open `src/main/java/campusparking/Main.java`.
5. To use the Java extension, click **Run** above `public static void main`, or press `F5` and choose **Run Campus Parking Management**. The launch configuration builds all source files first and opens an integrated terminal so `Scanner` input works.
6. If you use the Code Runner **Run Code** button instead, the workspace settings route Java execution through `run.bat`, which compiles the whole project. Do not run a selected statement by itself.

If VS Code does not show the Java **Run** link immediately, wait for the Java project import to finish, then run **Java: Clean Java Language Server Workspace** from the Command Palette and reload the window.

## Run without VS Code

Double-click `run-and-pause.bat`, or open a terminal in the project root and run:

```bat
run.bat
```

`run.bat` calls `build.bat`, which compiles every Java source file into `out`, then starts `campusparking.Main`.

## Run from a terminal manually

From the project root:

```bat
call build.bat
java -cp out campusparking.Main
```

A prebuilt executable JAR is also included:

```bat
java -jar CampusParkingManagement.jar
```

If Maven is installed, these commands are also supported:

```bash
mvn clean compile exec:java
mvn package
```

## Sample data

The application starts with these sample drivers and vehicles:

| Driver ID | Name | Category | Vehicle plate | Fee |
|---|---|---|---|---:|
| D001 | Sara Ahmed | STAFF | ABC-123 | 5 EGP/hour |
| D002 | Omar Ali | VISITOR | XYZ-789 | 15 EGP/hour |

Parking structure:

- Zone A: A1 (STANDARD), A2 (STAFF_ONLY), A3 (VISITOR_ONLY)
- Zone B: B1 (STANDARD), B2 (STAFF_ONLY), B3 (VISITOR_ONLY)

A staff driver can use STANDARD and STAFF_ONLY spaces. A visitor can use STANDARD and VISITOR_ONLY spaces.

## Date and time format

Enter dates as `yyyy-MM-dd HH:mm`, for example:

`2026-12-14 09:00`

The end time must be later than the start time. Reservations that overlap for the same space are rejected. Adjacent time periods are allowed; for example, 09:00-10:00 and 10:00-11:00 do not overlap.

Fees are charged by the hour, rounding any partial hour up to the next hour, with a minimum of one hour.

## Suggested demonstration sequence

1. Select **3 - View available parking spaces** and enter a time period.
2. Select **4 - Reserve a parking space**. Use driver `D002`, vehicle `XYZ-789`, and space `A1`.
3. Try to reserve `A1` for the same or an overlapping period using `D001`. The system rejects the conflict.
4. Try using `A2` with visitor `D002`. The system rejects the category mismatch.
5. Reserve `A2` using staff driver `D001` to demonstrate the other fee/category policy.
6. Select **9 - Show driver notifications** and **10 - Show occupancy/audit log**. Both independent observers react to reservation events.
7. Cancel one active reservation using its displayed ID. The space is released and both observers are notified.
8. Complete another active reservation and verify that it is also released.
9. Try cancelling a cancelled reservation or completing a completed reservation. The State pattern rejects the invalid transition.

## Source packages and team responsibilities

The entry point remains `campusparking.Main`. All supporting Java classes are grouped under `src/main/java/campusparking/`.

| Member | Package | Responsibility |
|---|---|---|
| 1 | `mvc` and `Main.java` | MVC and application setup |
| 2 | `parking` | Composite and Iterator |
| 3 | `driver` | Driver and vehicle management, Strategy |
| 4 | `reservation` | Booking service and State |
| 5 | `observer` | Observer and reservation events |

The supplied build script compiles the source files in every package. Extract this organized version into a fresh folder to avoid leaving old Java files in the original package.

## Main classes by pattern

| Pattern | Classes |
|---|---|
| MVC | `Main`, `ParkingController`, `ParkingView`, model classes |
| Strategy | `FeeStrategy`, `StaffFeeStrategy`, `VisitorFeeStrategy`, `Driver` |
| Observer | `ParkingObserver`, `ParkingEventPublisher`, `DriverNotificationObserver`, `OccupancyAuditObserver`, `ParkingEvent` |
| State | `ReservationState`, `ActiveReservationState`, `CancelledReservationState`, `CompletedReservationState`, `Reservation` |
| Composite | `ParkingComponent`, `ParkingLot`, `ParkingZone`, `ParkingSpace` |
| Iterator | `ParkingSpaceIterator` |
"# campus_parking" 
