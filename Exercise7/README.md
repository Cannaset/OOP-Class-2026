# Java CRUD Application: Threading & MySQL Database (JDBC)

A desktop Java Swing application demonstrating **CRUD (Create, Read, Update, Delete)** operations connected to a **MySQL** database using **JDBC** and the **DAO (Data Access Object)** pattern. To keep the Graphical User Interface (GUI) responsive, all database operations are executed on background threads, updating the UI safely via `SwingUtilities.invokeLater()`.

---

## Project Structure

```text
├── lib/
│   └── mysql-connector-j-x.x.x.jar   # MySQL JDBC Driver
└── src/
    ├── Mahasiswa.java                # Model class representing student data
    ├── DatabaseConnection.java       # Manages JDBC connection & table initialization
    ├── MahasiswaDAO.java             # Handles CRUD SQL queries & transactions
    └── MainFrame.java                # Java Swing GUI & background thread handlers
```

---

## How the JDBC Mechanism Works

**JDBC (Java Database Connectivity)** is a standard Java API that allows Java applications to interact with relational databases. In this project, the JDBC workflow operates through five core components:

1. **JDBC Driver (`mysql-connector-j.jar`)**  
   Acts as a translator between Java's JDBC API and the MySQL database protocol. Adding this `.jar` to **Referenced Libraries** allows Java to automatically locate and load the MySQL driver at runtime.
2. **Establishing a Connection (`DriverManager` & `Connection`)**  
   `DatabaseConnection.getConnection()` calls `DriverManager.getConnection(URL, USER, PASSWORD)` using the connection string `jdbc:mysql://localhost:3306/db_mahasiswa`. This creates an active session (`Connection` object) with the MySQL server.
3. **Executing Queries (`PreparedStatement`)**  
   Instead of concatenating raw strings, `MahasiswaDAO` uses `PreparedStatement` with `?` placeholders. The query is precompiled by the database, which improves performance and prevents **SQL Injection**.
4. **Transaction Management (`setAutoCommit`, `commit`, `rollback`)**  
   For write operations (`INSERT`, `UPDATE`, `DELETE`), auto-commit is disabled (`conn.setAutoCommit(false)`). Changes are only saved permanently when `conn.commit()` is called. If an exception occurs mid-operation, `conn.rollback()` reverts the database to its previous consistent state.
5. **Processing Results (`ResultSet`)**  
   When executing a `SELECT` query (`getAll()`), MySQL returns a `ResultSet` object—a cursor pointing to the rows of data. The DAO iterates through `rs.next()`, extracts each column value, and maps it into a `List<Mahasiswa>` object. All resources are automatically closed using `try-with-resources` to prevent memory leaks.

---

## Code Implementation Details

### 1. JDBC Implementation (`DatabaseConnection.java` & `MahasiswaDAO.java`)

* **Connection & Auto-Table Creation (`DatabaseConnection.java`):**  
  `getConnection()` returns a live `Connection` to MySQL. On startup, `initDatabase()` executes a `CREATE TABLE IF NOT EXISTS mahasiswa (...)` statement so the required table is guaranteed to exist before any CRUD operation runs.
* **Reading Data (`MahasiswaDAO.getAll()`):**  
  Uses `try-with-resources` to open `Connection`, `PreparedStatement`, and `ResultSet` together, ensuring they close automatically after execution:
  ```java
  try (Connection conn = DatabaseConnection.getConnection();
       PreparedStatement pstmt = conn.prepareStatement("SELECT * FROM mahasiswa ORDER BY id DESC");
       ResultSet rs = pstmt.executeQuery()) {
      while (rs.next()) {
          list.add(new Mahasiswa(rs.getInt("id"), rs.getString("nim"), rs.getString("nama"), rs.getString("jurusan")));
      }
  }
  ```
* **Writing Data with Transactions (`insert()`, `update()`, `delete()`):**  
  Each write method disables auto-commit, binds user inputs safely via `pstmt.setString(...)` / `pstmt.setInt(...)`, and commits only if `executeUpdate()` succeeds. If a `SQLException` occurs, the `catch` block calls `conn.rollback()`, and the `finally` block restores `autoCommit(true)` and closes the connection:
  ```java
  conn = DatabaseConnection.getConnection();
  conn.setAutoCommit(false); // Start transaction
  try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
      pstmt.setString(1, mhs.getNim());
      pstmt.setString(2, mhs.getNama());
      pstmt.setString(3, mhs.getJurusan());
      pstmt.executeUpdate();
  }
  conn.commit(); // Commit changes
  ```

### 2. Threading & GUI Implementation (`MainFrame.java`)

Java Swing components run on a single thread called the **Event Dispatch Thread (EDT)**. Running database queries directly on the EDT freezes the UI until the query finishes.

`MainFrame.java` implements the **`DB on a thread > invokeLater > UI/GUI`** pattern across all operations (`loadData()`, `simpanData()`, `updateData()`, and `hapusData()`):

1. **Before Starting the Thread (EDT):**  
   Inside the button's `ActionListener`, `setButtonsEnabled(false)` immediately disables the action buttons to prevent duplicate clicks, and `lblStatus.setText("Saving...")` gives instant visual feedback.
2. **Database Execution (Background Thread):**  
   A `new Thread(() -> { ... }).start()` runs the DAO method off the EDT so the window remains responsive. A short `Thread.sleep(...)` is included to simulate network/database latency so the `"Saving..."` status is clearly visible.
3. **Updating the UI (`SwingUtilities.invokeLater`):**  
   Because Swing components are not thread-safe, all UI updates (clearing the form, refreshing `tableModel`, updating `lblStatus`, and re-enabling buttons) are wrapped inside `SwingUtilities.invokeLater(() -> { ... })` to execute safely back on the EDT:
   ```java
   setButtonsEnabled(false);
   lblStatus.setText("Saving...");

   new Thread(() -> {
       try {
           Thread.sleep(1000);
           dao.insert(new Mahasiswa(nim, nama, jurusan));

           SwingUtilities.invokeLater(() -> {
               clearForm();
               lblStatus.setText("Saved successfully!");
               loadData();
           });
       } catch (Exception ex) {
           SwingUtilities.invokeLater(() -> {
               JOptionPane.showMessageDialog(this, "Gagal menyimpan: " + ex.getMessage());
               lblStatus.setText("Failed to save.");
               setButtonsEnabled(true);
           });
       }
   }).start();
   ```

---

## How to Run

1. **Start MySQL Server** (via XAMPP, Laragon, or standalone MySQL).
2. **Create the Database** in phpMyAdmin or MySQL CLI:
   ```sql
   CREATE DATABASE db_mahasiswa;
   ```
   *(The `mahasiswa` table is created automatically when the application starts.)*
3. **Add the JDBC Driver in VS Code:**
   * Place `mysql-connector-j-x.x.x.jar` inside the `lib/` folder.
   * Open the **JAVA PROJECTS** panel in VS Code, click **`+`** next to **Referenced Libraries**, and select the `.jar` file.
4. **Configure Credentials:** Check `USER` and `PASSWORD` in `DatabaseConnection.java` to match your local MySQL setup.
5. **Run:** Execute `MainFrame.java`.

---

## Screenshots

### 1. Saving State (Background Thread Active)
Buttons are disabled and the status bar displays `"Saving..."` while the database transaction runs on a separate thread.

![Saving State](../Picture/saving.png)

### 2. Data Loaded in Table
Once the transaction commits, `SwingUtilities.invokeLater()` refreshes the `JTable` and re-enables the buttons.

![Application Result](../Picture/result.png)
