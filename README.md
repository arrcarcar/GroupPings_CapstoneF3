# DonatEAT

*Don't waste it. DonatEAT.*

CSIT 227 (Object-Oriented Programming) Capstone by GroupPings.

## 1. An Overview

DonatEAT is a Java Swing desktop app that connects food **suppliers** (restaurants, bakeries, supermarkets) with **recipient** institutions (orphanages, nursing homes, homeless shelters). Suppliers list surplus food, the app checks that it is safe to give away, and recipients claim the quantity they need.  Recipients then assign a volunteer to pick up the batch, suppliers confirm when the volunteer has picked it up, and recipients confirm final delivery.

## 2. The Features

- Sign up and log in as a Supplier or a Recipient (accounts saved to a file, passwords stored as hashes).
- Establishment selection, remembered per account.
- Supplier dashboard with three tabs: Donor Portal, Pantry Dispatch Feed, Active Deliveries.
- Perishable and non-perishable food with their own safety rules.
- Dispatch feed ordered by urgency (shortest expiry) or volume (highest quantity).
- Recipient window with two tabs: **Available For Pick up** (with a quantity spinner to take part of a batch) and **Delivery Status** (to track claimed items, assign volunteers, and confirm delivery).
- Two-sided pickup and delivery handoff (`AVAILABLE` → `REQUEST` → `ON ROUTE` → `PICKED UP` → `DELIVERED`): recipients claim food and assign a volunteer, suppliers confirm pickup of their own products, and recipients confirm final delivery. Picked-up deliveries leave the supplier's active list, while recipients can continue tracking them until delivery is confirmed.
- Validation and error dialogs (`JOptionPane`) for every user action.
- Inventory and accounts saved to text files, with safe saving and automatic backups.
- Supplier product visibility and ownership: suppliers can view products from other suppliers, but can only perform supplier actions on their own products.
- Supplier-specific active deliveries: each supplier sees only their own active deliveries, with their products prioritized in the dispatch feed.
- Multi-Row Actions: Supports selecting multiple deliveries for volunteer assignment, pickup confirmation, and delivery confirmation. Valid rows are processed while invalid rows are skipped. The system reports how many selected rows were skipped and refreshes the table after processing.
- Establishment persistence: the selected establishment is saved per account and automatically restored on subsequent logins.


## 3. What Design Patterns are Used?

We implemented 1 Creational Design Pattern and 2 Structural Design Pattern.

| Pattern | Type | Where | Role |
| --- | --- | --- | --- |
| **Factory Method** | Creational | `Foods/FoodFactory` (`create`, `fromCsv`) | The only place that chooses `PerishableFood` or `NonPerishableFood`. |
| **Factory Method** | Creational | `Accounts/AccountFactory` (`create`, `fromCsv`, `build`) | The only place that chooses `Supplier` or `Recipient`. |
| **Facade** | Structural | `Dispatch/DispatchManager` | One simple API for inventory; hides the store, factory, validation and strategies. |
| **Facade** | Structural | `Accounts/AccountManager` | One simple API for accounts; hides the store, hashing and validation. |
| **Adapter** | Structural | `FoodTableModel` | Adapts `List<FoodItem>` to the `TableModel` interface that `JTable` expects. |
| **Adapter** | Structural | `SpinnerEditor` | Adapts a `JSpinner` to `TableCellEditor` and `TableCellRenderer`. |
| Strategy | Behavioral | `Dispatch/DispatchStrategy` + two strategies | Interchangeable feed ordering. |
| Repository | Supporting | `FileHandling/RecordStore` | Reusable load and save of any `CsvRecord` list. |

Other OOP concepts: abstraction (`FoodItem`, `Account`), inheritance (`PerishableFood`, `NonPerishableFood`, `Supplier`, `Recipient`), polymorphism (safety rules and roles differ per subclass), encapsulation (private fields, hash-only passwords), interfaces and generics (`CsvRecord`, `RecordStore<T>`), custom exceptions, file handling.

## 4. The Architecture

The GUI talks only to the managers. Managers talk to the model and to the storage layer.

```
 GUI        App + App.form, AuthScreen, SupplierScreen, RecipientScreen,
            NavigationManager, PanelManager, DialogManager, FoodTableModel, SpinnerEditor
                 |
 Managers   AccountManager (+ PasswordManager)      DispatchManager
            both use ValidationManager
                 |                                       |
 Model      Account > Supplier, Recipient          FoodItem > PerishableFood, NonPerishableFood
            Role, AccountFactory                   FoodFactory, DispatchStrategy
                 |                                       |
 Storage    RecordStore > FileManager > data/accounts.txt, data/inventory.txt
```

`App.form` is a single GUI Designer form, so its components are fields of `App`; the three screen classes read them through the `App` reference and own the behaviour of their windows.

### Packages and classes

| Package | Class | Responsibility |
| --- | --- | --- |
| `Swing` | `App` | The `JFrame`. Holds form components, creates the managers and screens, wires Back buttons, warns about skipped data lines. `main` shows a "Storage Error" and exits if data cannot be read. |
| | `NavigationManager` | Screen flow: `go`, `back`, `home`, and the `menuBar` with the Navigate menu. Keeps history, sets title and frame size, logs out on public screens. |
| | `PanelManager` | Registers panels and shows exactly one. |
| | `DialogManager` | `info`, `warn`, `error`, and `guard(action)` which turns exceptions into dialogs. |
| | `AuthScreen` | Role choice, log in, sign up. |
| | `SupplierScreen` | Establishment confirmation and restoration, Donor Portal, Pantry Dispatch Feed, and Active Deliveries. Displays products from other suppliers as view-only, prioritizes its own products, and allows suppliers to confirm pickup only for their own deliveries. |
| | `RecipientScreen` | Establishment confirmation and restoration, Available For Pick Up and Delivery Status tabs. Handles food claiming, multi-row volunteer assignment, and confirmation of delivery after supplier pickup. |
| | `FoodTableModel` | Adapter for `JTable`: `feed()`, `active()`, `receive()`, and `pickup()` presets; `bindTo`, `setItems`, `selected`, `selectedItems`, and `picks`. Supports single-row and multi-row selection, with editable quantity controls only where needed. |
| | `SpinnerEditor` | Quantity spinner cell; warns when the typed number is above what is available. |
| `Swing.Accounts` | `Role` | Enum `SUPPLIER`, `RECIPIENT` with a display label. |
| | `Account`, `Supplier`, `Recipient` | Username, password hash, establishment; each subclass returns its role. |
| | `AccountFactory` | Builds the right subclass from a role or a CSV row. |
| | `PasswordManager` | SHA-256 `hash` and constant-time `matches`. |
| | `AccountManager` | `register`, `logIn`, `logOut`, `current`, `setEstablishment`, `skippedRecords`. |
| `Swing.Foods` | `FoodItem` | Abstract batch: id, name, donor, quantity, status, claimed by, volunteer. |
| | `PerishableFood` | Safe while more than 2 hours remain. |
| | `NonPerishableFood` | Safe while best-before is in the future and packaging is intact. |
| | `FoodFactory` | Builds the right subclass from form values or a CSV row. |
| `Swing.Dispatch` | `DispatchManager` | Handles food registration, availability, supplier-specific delivery filtering, claiming, volunteer assignment, pickup confirmation, delivery confirmation, ownership validation, and dispatch strategies. |
| | `DispatchStrategy`, `UrgencyFirstStrategy`, `VolumeFirstStrategy` | Feed ordering. |
| `Swing.FileHandling` | `FileManager` | Reads, safely writes and backs up one file in `data/`. |
| | `RecordStore<T>` | Loads and validates records, counts skipped lines, saves the list. |
| | `CsvRecord`, `StorageException` | Record contract and the unchecked file error. |
| `Swing.Validation` | `ValidationManager` | `required`, `text`, `positiveInt`. |
| | `InvalidInputException` | Checked exception for bad user input. |

## 5. GUI Navigation Flow

One window (`App`, a `JFrame`). Every screen is a `JPanel` inside `pnlMain`, so there are never duplicate windows.

```
Welcome  >  Log in  <>  Sign up
              |
              +-- Supplier  >  Establishment  >  Dashboard (Donor Portal | Pantry Dispatch Feed | Active Deliveries)
              +-- Recipient >  Establishment  >  Pick Up (Available For Pick up | Delivery Status)
```
- On the first login, the user selects an establishment. The selection is saved to their account and restored automatically on subsequent logins, allowing them to proceed directly to their dashboard.
- `NavigationManager` keeps a history: **Back** returns to the previous screen, **Back to Menu** clears the history and returns to Welcome.
- The log in and sign up screens have no Back button in the form, and the pick-up screen has a Log Out button. The **Navigate** menu in the window's menu bar works on every screen: *Back* (Alt+Left) and *Back to Welcome (log out)* (Ctrl+H, Cmd+H on Mac).
- Welcome, Log in and Sign up are *public* screens: showing any of them logs the user out, so nobody stays logged in on them.
- Fields are cleared when a screen is entered, and the tables are reloaded from the managers.
- The window is resized only when the next screen needs a different size (normal 600x400, wide 780x520 for the dashboard and pick-up screens).

## 6. File Handling and Account Management

Both files are created in a `data/` folder in the folder the app runs from (the project root in IntelliJ). They are ignored by Git.

`data/accounts.txt` (one account per line):

```
role,username,passwordHash,establishment
SUPPLIER,sunrise,23d47445adfb8991...,Bakery
```

`data/inventory.txt` (one batch per line):

```
type,batchId,name,quantity,donor,expiry,flag,status,claimedBy,volunteer
Perishable,B001,Pan de sal,27,sunrise (Bakery),5,false,AVAILABLE,-,-
```

`expiry` is hours (perishable) or days (non-perishable); `flag` is "requires refrigeration" or "packaging intact"; `-` means "not set yet".

**Accounts**
- Usernames are unique (not case sensitive), cannot be blank, and cannot contain commas.
- Passwords are never stored: only their SHA-256 hash is saved and compared.
- A recipient account cannot log in through the supplier flow, and the other way round.
- The chosen establishment is saved on the account and pre-selected at the next login.

**Safe file handling**
- `FileManager` reads and writes through `java.nio.file.Files`, which closes its streams.
- Saving writes to a `.tmp` file and then moves it over the real file, so a crash cannot leave a half-written file.
- `RecordStore` checks the number of fields on every line. Unreadable lines are skipped and counted; the original file is kept as `.bak` and the user sees a "Data Warning" once at startup.
- If a file cannot be read or written, a `StorageException` is shown in a "Storage Error" dialog; at startup the app exits instead of risking an overwrite.
- Delete the `data/` folder to reset the app.

**Validation and error handling** (all button actions run through `DialogManager.guard`)

| Situation | Dialog | Message |
| --- | --- | --- |
| Blank username or food name | Invalid Input | `<Field> cannot be left blank!` |
| Blank volunteer name | Invalid Input | Enter a volunteer name first. |
| Comma in username, food name or volunteer | Invalid Input | `<Field> cannot contain commas!` |
| Blank password | Invalid Input | Password cannot be left blank! |
| Username taken | Invalid Input | That username is already taken. |
| Wrong credentials or wrong role | Invalid Input | Wrong username or password. / That is a Supplier (or Recipient) account... |
| Quantity or expiry not a whole number, or 0 or less | Invalid Input | `<Field> must be a whole number!` / `must be greater than zero!` |
| No row selected | Invalid Input | Select a row in the table first. / Select at least one delivery. |
| Row in the wrong status (single action) | Invalid Input | Select a CLAIMED batch first. / Select an ON ROUTE delivery. / Wait for the supplier to mark this as PICKED UP first. |
| Some selected rows have the wrong status (multi-row action) | Invalid Input | N selected row(s) were skipped. Only ON ROUTE deliveries can be marked as picked up. (similar messages for REQUEST and PICKED UP) |
| Another user's batch | Invalid Input | You cannot modify another supplier's product. / You cannot assign a volunteer to another recipient's delivery. / You cannot mark another recipient's delivery as delivered. |
| Perishable food with 2 hours or less | Invalid Input | Perishable food must have more than 2 hours before expiration. |
| Batch already taken, or amount too large | Invalid Input | That batch is no longer available. / You can only take 1 to N of `<food>`. |
| Nothing set in the Take column | Invalid Input | Set a quantity above 0 for at least one item in the Take column. |
| Spinner number above what is available | Invalid Quantity | You cannot take more than what is available. |
| Unreadable data lines | Data Warning | N line(s) skipped; a `.bak` backup was saved. |
| File cannot be read or saved | Storage Error | Names the file and the problem. |

## 7. How to compile and run

Requirements: **JDK 17 or newer** and **IntelliJ IDEA** (the GUI form is compiled by IntelliJ).

**IntelliJ (recommended)**
1. Clone the repository: **File > New > Project from Version Control**.
2. **File > Project Structure > Project**: set the SDK to 17 or newer.
3. **Settings > Build, Execution, Deployment > Compiler > User Interface Designer**: keep the designer enabled.
4. **Build > Rebuild Project**.
5. Open `src/Swing/App.java` and click the green run arrow next to `main`.

**Command line (advanced)**
IntelliJ's UI Designer must add the form code first: in the same settings page choose *Generate GUI into: Java source code* and rebuild once. Then compile with the `forms_rt` library (IntelliJ ships it, and it is on Maven Central as `com.intellij:forms_rt`) on the classpath, from the project root:

```
# Linux / macOS
mkdir -p out
javac -cp forms_rt.jar -d out $(find src -name "*.java")
java -cp out:forms_rt.jar Swing.App

# Windows
dir /s /b src\*.java > sources.txt
javac -cp forms_rt.jar -d out @sources.txt
java -cp "out;forms_rt.jar" Swing.App
```

**First run:** the app starts empty. Create a Supplier account, add some food, then create a Recipient account and claim it.

## 8. Manual Test Checklist

1. Welcome > Supplier > Create an account (try a blank username, a comma, a blank password), then log in with a wrong and a right password.
2. Pick an establishment and Confirm. The title reads `DonatEAT - Dashboard - username (Establishment)`. Press Back on the establishment screen: you land on Log in, logged out.
3. Add Surplus with bad input (blank name, `abc`, `0`, `-1`) and with valid input. Perishable food with 2 hours or less left is rejected with an error.
4. Switch the dispatch strategy; the order changes.
5. Back to Menu > Recipient > sign up > log in > Confirm. Claim with nothing set (error), with too much (error), then with a smaller amount; the remaining quantity drops.
6. In the Recipient window, open the **Delivery Status** tab: the claimed batch appears as `REQUEST`. Select it, try **Assign Volunteer** with a blank name (error), then enter a volunteer name and click **Assign Volunteer** (status changes to `ON ROUTE`). Trying **Mark Delivered** now shows an error telling you to wait for pickup.
7. Log in as the Supplier and open **Active Deliveries**: the `ON ROUTE` batch appears. Select it and click **Picked Up**; the row disappears from the supplier's table.
8. Create another Supplier account and add a separate food batch. Log in using both Supplier accounts and verify that both can view products in the dispatch feed, but each supplier can only perform actions on their own products. Verify that Active Deliveries displays only the logged-in supplier's deliveries.
9. Select an ON ROUTE delivery and click **Picked Up**. Verify that its status changes to `PICKED UP` and it disappears from the supplier's Active Deliveries table, while remaining visible to the recipient.
10. Close and reopen the application. Log in using both Supplier and Recipient accounts and verify that their previously selected establishments are restored.
11. Select multiple deliveries and test volunteer assignment, pickup confirmation, and delivery confirmation. Include both valid and invalid rows. Verify that valid rows are processed, invalid rows are skipped, the number of skipped rows is reported, and the table refreshes afterward.

## 9. Project Structure
```
DonatEAT/
|-- README.md, Class_Diagram.md, .gitignore
`-- src/Swing/
    |-- App.java, App.form
    |-- NavigationManager.java, PanelManager.java, DialogManager.java
    |-- AuthScreen.java, SupplierScreen.java, RecipientScreen.java
    |-- FoodTableModel.java, SpinnerEditor.java
    |-- Accounts/      Role, Account, Supplier, Recipient, AccountFactory, PasswordManager, AccountManager
    |-- Foods/         FoodItem, PerishableFood, NonPerishableFood, FoodFactory
    |-- Dispatch/      DispatchManager, DispatchStrategy, UrgencyFirstStrategy, VolumeFirstStrategy
    |-- FileHandling/  CsvRecord, FileManager, RecordStore, StorageException
    `-- Validation/    ValidationManager, InvalidInputException
```

## 10. Our Known Limitations

- "Hours left" is a stored number; it does not count down in real time.
- Data is local to one computer; there is no network or multi-user support.
- There is no delivery history screen; delivered batches stay in `inventory.txt` but are no longer shown in the tables.
- Suppliers cannot edit or delete surplus food listings after adding them.

