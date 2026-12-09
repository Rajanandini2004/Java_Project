# Smart Employee Payroll & Leave Management System (Java + MySQL JDBC)

## Folder Structure
- `src/PayrollSystemJDBC.java` -> Main Java JDBC application code
- `database/schema.sql` -> MySQL database and table setup script
- `lib/` -> Paste `mysql-connector-j-8.x.x.jar` inside this folder
- `.vscode/settings.json` -> Pre-configured VS Code Java settings (auto-loads JARs from `lib/`)

## How to Run in VS Code
1. **Setup MySQL:** Open MySQL Workbench / CLI and run the queries in `database/schema.sql`.
2. **Add JDBC Driver:** Download `mysql-connector-j` (Platform Independent ZIP) from the official MySQL site, extract the `.jar` file, and drop it into the `lib/` folder.
3. **Update Credentials:** Open `src/PayrollSystemJDBC.java` and change `PASSWORD = "your_password"` to your local MySQL password.
4. **Run:** Open `src/PayrollSystemJDBC.java` in VS Code and click **Run** (above `public static void main`).
