# MS-G Contact Sync

A Java 25 application designed to synchronize and deduplicate contacts between Hotmail (Microsoft) and GMail (Google) accounts.

## Overview

Managing contacts across different ecosystems can be challenging. This tool aims to provide a reliable way to:
1.  **Fetch** contacts from Hotmail and GMail.
2.  **Deduplicate** entries based on common fields (email, phone, name).
3.  **Synchronize** changes between both platforms to maintain a unified contact list.

## Features

- [x] Fetch contacts from Hotmail account and store them locally (CSV/JSON).
- [ ] Fetch contacts from GMail account.
- [ ] Deduplication logic for merging overlapping contact information.
- [ ] Two-way or one-way synchronization.
- [ ] Local storage for offline analysis and backup.

## Prerequisites

- **Java 25** or higher.
- **Gradle** (included via wrapper).

## Configuration

To use the application, you need to set up an Azure AD Application Registration:

1. Sign in to [Azure Portal](https://portal.azure.com/).
2. Search for **"App registrations"** and click **"New registration"**.
3. Name it (e.g., "Hotmail Contact Sync").
4. For **"Supported account types"**, select **"Personal Microsoft accounts only"**.
5. For **"Redirect URI"**, select **"Public client/native (mobile & desktop)"** and use `http://localhost`.
6. Go to **"API permissions"** -> **"Add a permission"** -> **"Microsoft Graph"** -> **"Delegated permissions"**.
7. Search for and add **"Contacts.Read"**.
8. From the **"Overview"** page, copy the **"Application (client) ID"**.

### Local Setup

1. Copy `config.properties.example` to `config.properties`:
   ```bash
   cp config.properties.example config.properties
   ```
2. Open `config.properties` and paste your `azure.client.id`.
3. (Optional) Adjust `storage.csv.path`.

## Usage

### Run the Application

```bash
./gradlew run
```
The first time you run the application, it will open a browser window for you to log in to your Microsoft account and grant consent for reading contacts.

### Build

Use the Gradle wrapper to build the project:

```bash
./gradlew build
```

### Running Tests

```bash
./gradlew test
```

## Project Structure

- `src/main/java`: Application source code.
- `src/test/java`: Unit and integration tests.
- `spec/`: Detailed user stories and technical specifications.
- `Agents.md`: Guidelines for AI agents working on this project.

## License

[Specify License, e.g., MIT]
