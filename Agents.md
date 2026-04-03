# Agents.md

This document provides context and guidelines for AI agents (like Gemini CLI, GitHub Copilot, etc.) interacting with this repository.

## Project Context

- **Goal:** Synchronize and deduplicate contacts between Microsoft (Hotmail/Outlook) and Google (GMail).
- **Primary Language:** Java 25.
- **Build System:** Gradle.
- **Architectural Style:** Modular, test-driven development (TDD) preferred.

## Agent Guidelines

### 1. Code Style and Standards
- Follow standard Java naming conventions (CamelCase for classes, camelCase for methods/variables).
- Use modern Java features where applicable (Records, Pattern Matching, Sealed Classes, etc.).
- Ensure all new features are accompanied by JUnit 5 tests.

### 2. Specification-First Development
- Refer to the `spec/` directory for detailed requirements before implementing features.
- Update specifications if implementation details change significantly.

### 3. API Integrations
- When working with Microsoft Graph API or Google People API, prefer well-established client libraries.
- Mock external API calls in unit tests to ensure stability and cost-efficiency.

### 4. Data Privacy
- Never hardcode credentials, tokens, or PII (Personally Identifiable Information).
- Use environment variables or secure configuration management for secrets.

### 5. Commit messages
- Do not use conventional commits, use plain language, i.e. do not prefix commit titles with `feat`.

## Common Tasks for Agents
- Implementing fetchers for specific APIs.
- Refining deduplication algorithms.
- Writing unit tests for contact contactenating logic.
- Updating documentation.
