# Contributing to SyncFit

Thank you for helping build SyncFit. The repository is public so anyone can
view the project, but contributions are limited to **approved GitHub
collaborators** with write access. Do not share database credentials or
collaborator access outside the team.

## Before you start

Make sure you have:

- Been added as a collaborator to the GitHub repository.
- JDK 23 or later and Apache Maven 3.9 or later installed.
- Node.js, npm, and Git installed.
- Access to a local MongoDB instance or a MongoDB Atlas database if you need to
  run the backend.
- Windows 10 or 11, with `jpackage` available on `PATH`, if you need to build
  the Windows installer.
- WiX Toolset 3.x (`candle.exe` and `light.exe` available on `PATH`) to package
  the Windows installer.

Never commit passwords, API keys, MongoDB connection strings, or other secrets.
Use local environment variables or the ignored `backend/.env.local` file
instead.

## Set up and run the application

### Configure and run the backend

In PowerShell from the repository root:

```powershell
Set-Location backend
npm install
Copy-Item .env.example .env.local
```

Set `MONGODB_URI` to your development MongoDB connection string and set
`JWT_SECRET` to a long, random secret in `backend/.env.local`. Do not use
production credentials or commit this file.

Start the backend:

```powershell
npm run dev
```

Keep it running at `http://localhost:3000`.

### Run the desktop application

In a second PowerShell window, from the repository root:

```powershell
Set-Location frontend
mvn clean javafx:run
```

Create an account from the sign-in screen. The same account can apply for jobs
and post jobs. The client currently uses
`https://syncfitbd.vercel.app/api/v1/` by default. To connect it to the local
backend, configure the API base URL before launching:

```powershell
$env:SYNCFIT_API_URL = "http://localhost:3000/api/v1"
mvn javafx:run
```

Alternatively, set the Java system property
`syncfit.api.baseUrl` to the full API base URL.

## Test and build

Run the JavaFX unit tests from `frontend/`:

```powershell
mvn test
```

Build the application JAR from `frontend/`:

```powershell
mvn clean package
```

## Create a Windows EXE installer

Build the Windows installer on Windows 10 or 11. From `frontend/`, build the
application and copy its runtime dependencies:

```powershell
mvn clean package dependency:copy-dependencies -DincludeScope=runtime -DoutputDirectory=target\app-modules
```

Create the `jpackage` application image. This is separate from the
`target\syncfit` runtime image created by `javafx:jlink`:

```powershell
jpackage --type app-image --name SyncFit --app-version 1.0.0 --icon src\main\resources\assets\favion.ico --module-path "target\classes;target\app-modules" --module com.syncfit/com.syncfit.Main --dest target\jpackage-out
```

The icon-enabled launcher is
`target\jpackage-out\SyncFit\SyncFit.exe`. Package the generated image as an
installer:

```powershell
jpackage --type exe --name SyncFit --app-version 1.0.0 --icon src\main\resources\assets\favion.ico --app-image target\jpackage-out\SyncFit --dest dist --win-shortcut --win-menu
```

Find `SyncFit-1.0.0.exe` under `dist\`. If `jpackage` reports that WiX is
missing, install WiX Toolset 3.x and add its `bin` folder to `PATH` (for
example, `C:\Program Files (x86)\WiX Toolset v3.11\bin`), then rerun the
installer command. The EXE installer is platform-specific and must be built on
Windows.

## Step-by-step workflow

### 1. Clone the repository

```bash
git clone https://github.com/NOSIBBiswas22/SyncFit.git
cd SyncFit
```

### 2. Create a branch

Start from the latest default branch and use a focused branch name:

```bash
git checkout main
git pull origin main
git checkout -b feature/short-description
```

Use the following branch naming convention:

```text
<type>/<short-kebab-case-description>
```

Supported branch types:

| Type | Use for | Example |
| --- | --- | --- |
| `feature` | New functionality | `feature/timetable-matching` |
| `fix` | Bug fixes | `fix/invalid-job-hours` |
| `docs` | Documentation changes | `docs/update-contributing-guide` |
| `refactor` | Internal code improvements without behavior changes | `refactor/repository-layer` |
| `test` | Adding or updating tests | `test/matching-service` |
| `chore` | Maintenance and tooling | `chore/update-maven-config` |

Keep names short and specific. Do not work directly on `main`, use spaces or
uppercase letters in branch names, or combine unrelated tasks in one branch.

### 3. Understand the task

Review the relevant issue or task before coding. Confirm the expected behavior
with the team if the requirement is unclear. Keep each branch focused on one
change.

### 4. Implement the change

Follow the existing JavaFX, Maven, Next.js, MongoDB, and project naming
conventions. Validate user input and avoid committing generated files or local
IDE settings.

### 5. Verify your work

Before committing:

- Build the project with Maven when the Maven structure is available.
- Run `mvn test` for frontend changes and the relevant backend checks for
  backend changes.
- Open the JavaFX screens affected by the change and check the main user flow.
- Verify database changes against a development MongoDB database.
- Review the changed files with `git diff`.

Do not use production data for testing.

### 6. Commit clearly

SyncFit follows a Conventional Commits-style format:

```text
<type>(<optional-scope>): <short imperative description>
```

Use one of these commit types:

| Type | Use for | Example |
| --- | --- | --- |
| `feat` | A new feature | `feat(matching): add timetable conflict detection` |
| `fix` | A bug fix | `fix(profile): validate weekly availability` |
| `docs` | Documentation only | `docs: update collaborator workflow` |
| `refactor` | Code restructuring without behavior changes | `refactor(data): separate repository interfaces` |
| `test` | Tests | `test(matching): cover overlapping work hours` |
| `chore` | Maintenance or configuration | `chore: configure Maven compiler` |
| `build` | Build system or dependency changes | `build: add PostgreSQL driver` |
| `ci` | Continuous integration changes | `ci: add Maven verification workflow` |

Commit standards:

- Use the imperative mood: `Add`, `Fix`, or `Update`, not `Added`, `Fixed`,
  or `Updating`.
- Keep the subject concise, specific, and under 72 characters when possible.
- Keep each commit focused on one logical change.
- Do not end the subject with a period.
- Add a body when context or a breaking change needs explanation.

Write a short, imperative commit message:

```bash
git add .
git commit -m "feat(matching): add timetable conflict validation"
```

Do not include secrets, unrelated formatting changes, or generated build
output in a commit.

### 7. Push your branch

```bash
git push -u origin feature/short-description
```

### 8. Open a pull request

Open a pull request from your branch into `main`. The pull request should
include:

- A brief summary of the change.
- The related issue or task.
- Testing performed and its result.
- Screenshots for visible Swing UI changes.
- Any database schema or migration considerations.

Request review from at least one teammate. Do not merge your own pull request
unless the team lead has approved that workflow.

### 9. Respond to review

Address review comments on the same branch, rerun the relevant checks, and
push the updates. Keep the pull request description current.

### 10. Clean up after merge

Once the pull request is merged, remove the local branch:

```bash
git checkout main
git pull origin main
git branch -d feature/short-description
```

## Database and secret handling

- Use a separate development MongoDB database for local work.
- Never commit `.env` files, credentials, private keys, or connection strings.
- Share database access only through the team's approved private channel.
- Document any MongoDB schema or data changes relevant to the contribution.
- Avoid changing shared database data unless the task requires it.

## Questions and support

For access problems, task clarification, database setup, or merge conflicts,
contact the team lead through the project's private collaborator channel.
