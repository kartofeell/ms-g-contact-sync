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

## Getting Started

### Installation

Clone the repository:

```bash
git clone <repository-url>
cd ms-g-contact-sync
```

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
