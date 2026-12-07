```mermaid
classDiagram
    direction TB

%% ===== FileHandling =====
    class CsvRecord {
        <<interface>>
        +toCsv() String
    }

    class FileManager {
        -Path path
        +FileManager(String fileName)
        +readLines() List~String~
        +writeLines(List~String~ lines) void
        +backup() void
        -replace(Path temp) void
        -failedSave(Path temp, IOException cause) StorageException
    }

    class RecordStore~T~ {
        -FileManager file
        -List~T~ records
        -int skipped
        +RecordStore(String fileName, int fieldCount, Function parser)
        -load(String line, int fieldCount, Function parser) void
        +all() List~T~
        +skipped() int
        +save() void
    }

    class StorageException {
        +StorageException(String message, Throwable cause)
    }

%% ===== Validation =====
    class InvalidInputException {
        +InvalidInputException(String message)
    }

    class ValidationManager {
        +required(String label, String value) String
        +text(String label, String value) String
        +positiveInt(String label, String value) int
    }

%% ===== Accounts =====
    class Role {
        <<enumeration>>
        SUPPLIER
        RECIPIENT
        -String label
        +label() String
    }

    class Account {
        <<abstract>>
        -String username
        -String passwordHash
        -String establishment
        #Account(String username, String passwordHash, String establishment)
        +getRole()* Role
        +getDisplayName() String
        +toCsv() String
        +getUsername() String
        +getPasswordHash() String
        +getEstablishment() String
        +setEstablishment(String establishment) void
    }

    class Supplier {
        +getRole() Role
    }

    class Recipient {
        +getRole() Role
    }

    class AccountFactory {
        <<Factory>>
        +int FIELDS$
        -AccountFactory()
        +create(Role role, String username, String passwordHash)$ Account
        +fromCsv(String[] f)$ Account
        -build(Role role, String username, String passwordHash, String establishment)$ Account
    }

    class PasswordManager {
        +hash(String password) String
        +matches(String password, String storedHash) boolean
    }

    class AccountManager {
        <<Facade>>
        -ValidationManager validation
        -PasswordManager passwords
        -RecordStore~Account~ store
        -Account current
        +register(Role role, String username, String password) void
        +logIn(Role role, String username, String password) Account
        +logOut() void
        +current() Account
        +setEstablishment(String establishment) void
        +skippedRecords() int
        -find(String username) Account
    }

%% ===== Foods =====
    class FoodItem {
        <<abstract>>
        +String AVAILABLE$
        +String CLAIMED$
        +String ON_ROUTE$
        +String PICKED_UP$
        +String DELIVERED$
        -String batchId
        -String name
        -String donorName
        -int quantity
        -String status
        -String claimedBy
        -String volunteer
        #FoodItem(String batchId, String name, int quantity, String donorName)
        +isSafeForDistribution()* boolean
        +getHoursLeft()* int
        +getTypeName()* String
        +copyWith(String newId, int newQuantity)* FoodItem
        #extraCsv()* String
        +toCsv() String
        +getBatchId() String
        +getName() String
        +getDonorName() String
        +getQuantity() int
        +getStatus() String
        +getClaimedBy() String
        +getVolunteer() String
        +setQuantity(int quantity) void
        +setStatus(String status) void
        +setClaimedBy(String claimedBy) void
        +setVolunteer(String volunteer) void
    }

    class PerishableFood {
        +String TYPE$
        -int hoursUntilExpiration
        -boolean requiresRefrigeration
        +isSafeForDistribution() boolean
        +getHoursLeft() int
        +getTypeName() String
        +copyWith(String newId, int newQuantity) FoodItem
        #extraCsv() String
    }

    class NonPerishableFood {
        +String TYPE$
        -int daysUntilBestBefore
        -boolean packagingIntact
        +isSafeForDistribution() boolean
        +getHoursLeft() int
        +getTypeName() String
        +copyWith(String newId, int newQuantity) FoodItem
        #extraCsv() String
    }

    class FoodFactory {
        <<Factory>>
        +int FIELDS$
        -FoodFactory()
        +create(String id, boolean perishable, String name, int qty, String donor, int expiry, boolean flag)$ FoodItem
        +fromCsv(String[] f)$ FoodItem
    }

%% ===== Dispatch =====
    class DispatchStrategy {
        <<interface>>
        +String[] NAMES$
        +sortAndMatch(List~FoodItem~ items) List~FoodItem~
        +of(int index)$ DispatchStrategy
    }

    class UrgencyFirstStrategy {
        +sortAndMatch(List~FoodItem~ items) List~FoodItem~
    }

    class VolumeFirstStrategy {
        +sortAndMatch(List~FoodItem~ items) List~FoodItem~
    }

    class DispatchManager {
        <<Facade>>
        -ValidationManager validation
        -RecordStore~FoodItem~ store
        -List~FoodItem~ inventory
        -DispatchStrategy strategy
        +addFoodItem(boolean perishable, String name, String quantity, String expiry, boolean flag, String donor) void
        +setStrategy(DispatchStrategy strategy) void
        +available() List~FoodItem~
        +available(DispatchStrategy order) List~FoodItem~
        +supplierDeliveries() List~FoodItem~
        +activeDeliveries() List~FoodItem~
        +claim(String id, String recipient, int amount) void
        +assignVolunteer(String id, String volunteer, String recipient) void
        +markPickedUp(String id, String supplierUsername) void
        +markDelivered(String id, String recipient) void
        +recipientDeliveries(String recipient) List~FoodItem~
        +skippedRecords() int
        -withStatus(String... statuses) List~FoodItem~
        -checkAmount(FoodItem item, int amount) void
        -splitOff(FoodItem item, int amount) FoodItem
        -require(String id, String status, String message) FoodItem
        -partId(FoodItem item) String
        -rootId(FoodItem item) String
        -newId() String
        +availableForSupplier(String username) List~FoodItem~
        +activeDeliveriesForSupplier(String username) List~FoodItem~
        -sortForSupplier(List~FoodItem~ items, String username) List~FoodItem~
        -isOwnedBy(FoodItem item, String username) boolean
        
    }

%% ===== GUI (package Swing) =====
    class PanelManager {
        -List~JPanel~ panels
        +add(JPanel... newPanels) void
        +show(JPanel target) void
    }

    class NavigationManager {
        -Dimension NORMAL$
        -Dimension WIDE$
        -JFrame frame
        -JPanel root
        -String appTitle
        -JPanel homeWindow
        -Runnable onPublicScreen
        -PanelManager panels
        -Deque~Screen~ history
        -Set~JPanel~ publicWindows
        -Set~JPanel~ wideWindows
        -Screen current
        +NavigationManager(JFrame frame, JPanel root, String appTitle, JPanel homeWindow, Runnable onPublicScreen)
        +register(JPanel... windows) void
        +markPublic(JPanel... windows) void
        +markWide(JPanel... windows) void
        +menuBar() JMenuBar
        +go(JPanel window, String subtitle) void
        +back() void
        +home() void
        -display(Screen screen) void
        -resize(Dimension size) void
    }


    class Screen {
        <<record>>
        ~JPanel window
        ~String subtitle
    }

    class DialogManager {
        -Component parent
        +DialogManager(Component parent)
        +info(String title, String message) void
        +warn(String title, String message) void
        +error(String title, String message) void
        +guard(Action action) void
    }

    class Action {
        <<interface>>
        +run() void
    }

    class FoodTableModel {
        <<Adapter>>
        -List~Column~ columns
        -boolean withTake
        -List~FoodItem~ items
        -int[] take
        -FoodTableModel(boolean withTake, Column... columns)
        +feed()$ FoodTableModel
        +active()$ FoodTableModel
        +receive()$ FoodTableModel
        +pickup()$ FoodTableModel
        +bindTo(JTable table, int... widths) void
        +setItems(List~FoodItem~ newItems) void
        +selected(JTable table) FoodItem
        +picks() Map~String,Integer~
        +getRowCount() int
        +getColumnCount() int
        +getColumnName(int col) String
        +getColumnClass(int col) Class
        +isCellEditable(int row, int col) boolean
        +getValueAt(int row, int col) Object
        +setValueAt(Object value, int row, int col) void
        +selectedItems(JTable table) List~FoodItem~
    }

    class Column {
        <<record>>
        ~String name
        ~Function value
    }

    class SpinnerEditor {
        <<Adapter>>
        -JSpinner renderSpinner
        -JSpinner editSpinner
        -int qtyColumn
        -JTable editingTable
        -int editingMax
        +SpinnerEditor(int qtyColumn)
        +getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) Component
        +getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) Component
        +getCellEditorValue() Object
        +stopCellEditing() boolean
        -prepare(JSpinner spinner, JTable table, Object value, int row) int
        -watchTyping() void
        -checkTyped(JFormattedTextField field) void
        -showError(String message) void
    }

    class AuthScreen {
        -App app
        -Role role
        -JTextField loginUser
        -JPasswordField loginPass
        -JTextField signUpUser
        -JPasswordField signUpPass
        AuthScreen(App app)
        -chooseRole(Role chosen) void
        -showLogin() void
        -showSignUp() void
        -clearLogin() void
        -clearSignUp() void
        -logIn() void
        -signUp() void
        -openEstablishment(Account account) void
    }

    class SupplierScreen {
        -App app
        -FoodTableModel feed
        -FoodTableModel active
        -FoodTableModel receive
        SupplierScreen(App app)
        -bindTables() void
        -bindDropdowns() void
        -bindButtons() void
        -open() void
        ~openSavedEstablishment() void
        -showDashboard() void
        -addSurplus() void
        -pickUp() void
        -refresh() void
        -isPerishable() boolean
        -updateLabels() void
        -clearForm() void
    }

    class RecipientScreen {
        -App app
        -FoodTableModel urgency
        -FoodTableModel volume
        -FoodTableModel receive
        -PanelManager tables
        RecipientScreen(App app)
        -bindListeners() void
        -setUpTable(JTable table, FoodTableModel model) void
        -open() void
        ~openSavedEstablishment() void
        -showRecipientScreen() void
        -showTable() void
        -refresh() void
        -claim() void
        -stopEditing(JTable table) void
        -claimAll(Map picks) void
        -assign() void
        -deliver() void
    }

    class App {
        <<Root>>
        +String APP_TITLE$
        AccountManager accounts
        DispatchManager dispatch
        DialogManager dialogs
        NavigationManager nav
        SupplierScreen supplierScreen
        RecipientScreen recipientScreen
        App()
        -wireBackButtons() void
        -reportSkippedRecords() void
        +main(String[] args)$ void
    }

    class JFrame {
        <<Swing>>
    }
    class AbstractTableModel {
        <<Swing>>
    }
    class AbstractCellEditor {
        <<Swing>>
    }
    class TableCellEditor {
        <<interface>>
    }
    class TableCellRenderer {
        <<interface>>
    }
    class RuntimeException {
        <<Java>>
    }
    class Exception {
        <<Java>>
    }

%% ===== Inheritance and realization =====
    CsvRecord <|.. Account
    CsvRecord <|.. FoodItem
    Account <|-- Supplier
    Account <|-- Recipient
    FoodItem <|-- PerishableFood
    FoodItem <|-- NonPerishableFood
    DispatchStrategy <|.. UrgencyFirstStrategy
    DispatchStrategy <|.. VolumeFirstStrategy
    RuntimeException <|-- StorageException
    Exception <|-- InvalidInputException
    JFrame <|-- App
    AbstractTableModel <|-- FoodTableModel
    AbstractCellEditor <|-- SpinnerEditor
    TableCellEditor <|.. SpinnerEditor
    TableCellRenderer <|.. SpinnerEditor

%% ===== File handling =====
    RecordStore *-- FileManager
    RecordStore ..> CsvRecord
    FileManager ..> StorageException

%% ===== Accounts =====
    Account --> Role
    AccountFactory ..> Account : creates
    AccountFactory ..> Supplier
    AccountFactory ..> Recipient
    AccountManager *-- ValidationManager
    AccountManager *-- PasswordManager
    AccountManager *-- RecordStore
    AccountManager o-- Account : current
    AccountManager ..> AccountFactory
    AccountManager ..> InvalidInputException

%% ===== Foods and Dispatch =====
    FoodFactory ..> FoodItem : creates
    FoodFactory ..> PerishableFood
    FoodFactory ..> NonPerishableFood
    DispatchStrategy ..> UrgencyFirstStrategy : of
    DispatchStrategy ..> VolumeFirstStrategy : of
    DispatchManager *-- ValidationManager
    DispatchManager *-- RecordStore
    DispatchManager o-- FoodItem : inventory
    DispatchManager --> DispatchStrategy : strategy
    DispatchManager ..> FoodFactory
    DispatchManager ..> InvalidInputException

%% ===== GUI =====
    App *-- AccountManager
    App *-- DispatchManager
    App *-- DialogManager
    App *-- NavigationManager
    App ..> AuthScreen : creates
    App ..> SupplierScreen : creates
    App ..> RecipientScreen : creates
    AuthScreen --> App
    SupplierScreen --> App
    RecipientScreen --> App
    NavigationManager *-- PanelManager
    RecipientScreen *-- PanelManager
    SupplierScreen *-- FoodTableModel
    RecipientScreen *-- FoodTableModel
    RecipientScreen ..> SpinnerEditor
    FoodTableModel o-- FoodItem
    NavigationManager *-- Screen
    FoodTableModel *-- Column
    DialogManager *-- Action : nested
    DialogManager ..> StorageException
    DialogManager ..> InvalidInputException
    AuthScreen ..> Role
    SupplierScreen ..> DispatchStrategy
    RecipientScreen ..> DispatchStrategy
```
