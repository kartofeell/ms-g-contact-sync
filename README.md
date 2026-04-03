# MS-G Contact Sync

A Java 25 application designed to synchronize and deduplicate contacts between Hotmail (Microsoft) and GMail (Google) accounts.

## Overview

Managing contacts across different ecosystems can be challenging. This tool provides a systematic workflow to consolidate, clean, and synchronize contacts between Hotmail (Microsoft Graph) and GMail (Google People API):

1.  **Fetch**: Securely download contacts from both platforms into local CSV storage.
2.  **Consolidate**: Concatenate contacts from multiple sources into a single unified list.
3.  **Deduplicate**: Identify potential duplicates using flexible matching criteria (Name, Email, Phone) and resolve them through an interactive merging process that preserves maximum information (e.g., building email supersets).
4.  **Clean**: Automatically sanitize data by trimming whitespaces and normalizing non-breaking spaces.
5.  **Replicate**: Plan cross-platform replication to ensure both accounts have the same set of contacts.
6.  **Synchronize**: Safely push changes back to the servers with **optimistic locking** and **interactive conflict resolution**, ensuring no accidental data loss.
7.  **Export**: Generate standardized VCard files for backup or use in other applications.

## Detailed Workflow & Features

The application follows a structured pipeline defined by the project's [specifications](./spec/):

### 1. Data Acquisition ([US1](./spec/01-fetching-contacts-from-hotmail.md), [US3](./spec/03-fetching-contacts-from-gmail.md))
- **Hotmail (Microsoft Graph)**: Fetches all retrieveable attributes and stores them in a local CSV.
- **GMail (Google People API)**: Fetches contacts with configurable output paths and source tracking.

### 2. Processing & Deduplication ([US4](./spec/04-contactenating-contacts.md), [US6](./spec/06-find-duplicates.md), [US7](./spec/07-merge-duplicates.md))
- **Concatenation**: Merges Hotmail and GMail CSVs into a single list with source labels.
- **Duplicate Detection**: Finds duplicates within the *same* source using matching rules for Name, Email, or the last 6 digits of Phone numbers.
- **Interactive Merging**: Users resolve conflicts manually. The tool builds a unique `EmailAddresses` superset to ensure no data is lost during merging.

### 3. Sanitization & Replication ([US8](./spec/08-cleanup.md), [US9](./spec/09-replication.md))
- **Cleanup**: Strips leading/trailing whitespaces and replaces non-breaking spaces (`\u00A0`) with regular spaces.
- **Cross-Source Replication**: Matches contacts across different platforms to identify missing entries (`Create`), outdated information (`Update`), or redundant contacts (`Delete`).

### 4. Safe Synchronization ([US10](./spec/10-synchronize-with-hotmail.md), [US11](./spec/11-synchronize-with-gmail.md))
- **Confirmation**: Always requires explicit user consent before modifying server-side data.
- **Automated Backup**: Generates a fresh local backup immediately before any sync operation.
- **Optimistic Locking**: Uses `LastModifiedDateTime` (Hotmail) and `ETag` (GMail) to detect if a contact was changed remotely while processing locally.
- **Conflict Resolution**: If a remote change is detected, the `InteractiveDuplicateMerger` is triggered to handle the discrepancy safely.

### 5. Export ([US5](./spec/05-convert-into-vcard.md))
- Generates a standard VCard file from the consolidated CSV, optimized for easy import into Google Contacts or other services.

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

### Run with Gradle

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

### Run Standalone (Distribution)

For production use or portability, you can run the application without Gradle using the generated distribution package:

1. **Build the distribution:**
   ```bash
   ./gradlew assembleDist
   ```
2. **Unzip the package:**
   ```bash
   unzip build/distributions/ms-g-contact-sync-1.0-SNAPSHOT.zip -d ./app
   ```
3. **Run using the startup script:**
   ```bash
   ./app/ms-g-contact-sync-1.0-SNAPSHOT/bin/ms-g-contact-sync --both
   ```
   (On Windows, use `bin\ms-g-contact-sync.bat`)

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

This project is licensed under the MIT License.
