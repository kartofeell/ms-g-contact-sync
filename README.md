# MS-G Contact Sync

A Java 25 application designed to synchronize and deduplicate contacts between Hotmail (Microsoft) and GMail (Google) accounts.

## Overview

Managing contacts across different ecosystems can be challenging. This tool aims to provide a reliable way to:
1.  **Fetch** contacts from Hotmail and GMail.
2.  **Deduplicate** entries based on common fields (email, phone, name).
3.  **Synchronize** changes between both platforms to maintain a unified contact list.

## Features

- [x] Fetch contacts from Hotmail account and store them locally (CSV).
- [x] Fetch contacts from GMail account and store them locally (CSV).
- [x] Contactenate contacts from both sources into a single CSV with source tracking.
- [x] Deduplication logic for contactenating overlapping contact information.
- [ ] Two-way or one-way synchronization.
- [ ] Local storage for offline analysis and backup.

## Prerequisites

- **Java 25** or higher.
- **Gradle** (included via wrapper).

## Configuration

To use the application, you need to set up both Azure AD and Google Cloud Application Registrations.

### Azure AD (Hotmail)

1. Sign in to [Azure Portal](https://portal.azure.com/).
2. Search for **"App registrations"** and click **"New registration"**.
3. Name it (e.g., "Hotmail Contact Sync").
4. For **"Supported account types"**, select **"Personal Microsoft accounts only"**.
5. For **"Redirect URI"**, select **"Public client/native (mobile & desktop)"** and use `http://localhost`.
6. Go to **"API permissions"** -> **"Add a permission"** -> **"Microsoft Graph"** -> **"Delegated permissions"**.
7. Search for and add **"Contacts.ReadWrite"**. (If you only want to fetch, `Contacts.Read` is enough, but synchronization requires write access).
8. From the **"Overview"** page, copy the **"Application (client) ID"**.

### Google Cloud (GMail)

1. Sign in to [Google Cloud Console](https://console.cloud.google.com/).
2. Create a new project or select an existing one.
3. Go to **"APIs & Services"** -> **"Library"** and enable **"Google People API"**.
4. Go to **"APIs & Services"** -> **"Credentials"**.
5. Click **"Create Credentials"** -> **"OAuth client ID"**.
6. For **"Application type"**, select **"Desktop app"**.
7. Give it a name and click **"Create"**.
8. Note down the **"Client ID"** and **"Client secret"**.

### Local Setup

1. Copy `config.properties.example` to `config.properties`:
   ```bash
   cp config.properties.example config.properties
   ```
2. Open `config.properties` and fill in:
   - `azure.client.id`
   - `google.client.id`
   - `google.client.secret`
3. (Optional) Adjust the output CSV paths:
   - `storage.csv.path.hotmail` (default: `hotmail_contacts.csv`)
   - `storage.csv.path.gmail` (default: `gmail_contacts.csv`)
   - `storage.csv.path.contactenated` (default: `contactenated_contacts.csv`)
   - `storage.vcard.path` (default: `contactenated_contacts.vcf`)
   - `storage.csv.path.duplicates` (default: `duplicates.csv`)
   - `storage.csv.path.merged_resolutions` (default: `merged_resolutions.csv`)
   - `storage.csv.path.cleanup` (default: `cleanup_contacts.csv`)
   - `storage.csv.path.hotmail.sync.resolutions` (default: `hotmail_sync_resolutions.csv`)
   - `storage.csv.path.gmail.sync.resolutions` (default: `gmail_sync_resolutions.csv`)

## Usage

### Run the Application

The application uses **PicoCLI** for command-line options. You must specify which operation to run:

- **Fetch Hotmail only:**
  ```bash
  ./gradlew run --args="--hotmail"
  ```
- **Fetch GMail only:**
  ```bash
  ./gradlew run --args="--gmail"
  ```
- **Fetch Both:**
  ```bash
  ./gradlew run --args="--both"
  ```
- **Contactenate existing CSV files:**
  ```bash
  ./gradlew run --args="--contactenate"
  ```
- **Convert contactenated CSV to VCard:**
  ```bash
  ./gradlew run --args="--vcard"
  ```
- **Find duplicates:**
  ```bash
  ./gradlew run --args="--find-duplicates"
  ```
- **Merge duplicates:**
  ```bash
  ./gradlew run --args="--merge-duplicates"
  ```
- **Cleanup whitespaces and merge with resolutions:**
  ```bash
  ./gradlew run --args="--cleanup"
  ```
- **Replicate contacts across sources:**
  ```bash
  ./gradlew run --args="--replicate"
  ```
- **Synchronize replication operations with Hotmail:**
  ```bash
  ./gradlew run --args="--sync-hotmail"
  ```
- **Synchronize replication operations with GMail:**
  ```bash
  ./gradlew run --args="--sync-gmail"
  ```


The first time you run the application for each service, it will open a browser window for you to log in and grant consent for reading contacts.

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
