# Social Reading Tracker Requirements and Implementation Plan

This project is a social reading app. Users keep a personal record of books they want to read, are currently reading, and have finished; connect with friends; and share ratings and reviews. The project uses Java, Spring Boot, Maven, and PostgreSQL, with a small browser client served by the API.

The phases are ordered so each can be implemented and exercised before building on it. Complete tasks within a phase in order, and defer optional features until the core workflow works.

## Phase 0: Project Foundation

- [x] 0.1 Create a Spring Boot project with Java and Maven
- [x] 0.2 Add Spring Web, Spring Data JPA, Validation, PostgreSQL, and Lombok dependencies
- [x] 0.3 Configure one application environment with test-only database overrides
- [x] 0.4 Add a `.gitignore` for Java, Maven, IDE, and environment files
- [x] 0.5 Add a basic health endpoint
- [x] 0.6 Create the initial package structure
- [x] 0.7 Write a README with project goals and local setup instructions

## Phase 1: Agree on the API and Data Foundations

- [x] 1.1 Define controller, service, repository, entity, DTO, mapper, and exception responsibilities
- [x] 1.2 Keep API request/response models separate from persistence entities
- [x] 1.3 Define a consistent success and error response format
- [x] 1.4 Add global exception handling with `@RestControllerAdvice`
- [x] 1.5 Add request validation with clear validation messages
- [x] 1.6 Choose and document database migration tooling (Flyway or Liquibase)
- [x] 1.7 Replace the legacy issue-tracking schema with an initial migration for users, books, personal shelves, friendships, and reviews
- [x] 1.8 Define relationships and uniqueness rules, including one shelf entry per user and book, and one review per shelf entry
- [x] 1.9 Define privacy and authorization rules for profiles, shelves, and reviews
- [x] 1.10 Define shared conventions for timestamps, identifiers, and API versioning

## Phase 2: Register and Authenticate Readers

**User flow:** A person creates an account, logs in, and manages their reader profile.

- [x] 2.1 Create the user model with name, unique email, password hash, and timestamps
- [x] 2.2 Hash passwords; never store or return plaintext passwords
- [x] 2.3 Add registration, login, and current-user endpoints
- [x] 2.4 Protect private endpoints and define authorization rules
- [x] 2.5 Return safe user DTOs that exclude password hashes and other security data
- [x] 2.6 Allow users to view and update their profile
- [x] Test registration, login, invalid credentials, token handling, and authorization
- [x] Test profile updates

## Phase 3: Find Books and Build a Personal Shelf

**User flow:** A reader finds a book, saves it to their shelf, and tracks its reading status.

- [x] 3.1 Create a shared book model with title, author or authors, description, publication details, and an optional cover image URL
- [x] 3.2 Add endpoints to create, retrieve, search, and browse books
- [x] 3.3 Define how duplicate books are detected and handled
- [x] 3.4 Create a personal shelf entry linking a reader to a book
- [x] 3.5 Support statuses: `WANT_TO_READ`, `READING`, `READ`, and `DID_NOT_FINISH`
- [x] 3.6 Add endpoints to add a book to a shelf, change its status, retrieve shelf entries, and remove an entry
- [x] 3.7 Support filtering shelves by status, sorting, and pagination
- [ ] 3.8 Test book search, duplicate handling, shelf changes, and invalid status values

## Phase 4: Connect with Friends

**User flow:** A reader sends a friend request, the recipient accepts or declines it, and friends can discover each other's permitted reading activity.

- [x] 4.1 Create a friendship model with requester, recipient, status, and timestamps
- [x] 4.2 Support sending, accepting, declining, and cancelling requests, and removing friends
- [x] 4.3 Prevent duplicate, self-directed, and conflicting friend requests
- [x] 4.4 Add endpoints to find readers and view pending requests and a user's friends
- [x] 4.5 Enforce friendship and profile privacy rules on every relevant endpoint
- [ ] Test friendship lifecycle, duplicate requests, and access by non-friends

## Phase 5: Share Reading Activity and Discuss Books

**User flow:** A reader adds a rating and review to a book on their shelf, and friends can read reviews they are allowed to see.

- [x] 5.1 Allow a reader to create, edit, retrieve, and delete their review for a shelf entry
- [x] 5.2 Support an optional rating and written review
- [x] 5.3 Keep the review editor directly on the shelf entry
- [x] 5.4 Remove comments from the data model and API
- [x] 5.5 Support public, friends-only, and private visibility for shelf activity
- [x] 5.6 Enforce visibility consistently for reviews
- [x] 5.7 Add pagination to review lists
- [ ] Test review ownership, privacy boundaries, and list pagination

## Phase 6: Make the API Reliable and Ready to Use

- [x] 6.1 Define service-layer transaction boundaries
- [x] 6.2 Ensure `updated_at` is refreshed consistently on updates
- [x] 6.3 Add indexes for common lookups, including book titles, user shelves, and friendship relationships
- [x] 6.4 Use UTC consistently for date/time values
- [x] 6.5 Add request correlation IDs and useful application logging
- [ ] 6.6 Add unit, controller, repository, and PostgreSQL-compatible integration tests for core behavior
- [x] 6.7 Review API responses and authorization rules for accidental data exposure
- [x] 6.8 Add OpenAPI documentation and example requests/responses
- [x] 6.9 Add a Postman or Bruno collection
- [x] 6.10 Complete Docker Compose setup for the API and PostgreSQL, with configuration for secrets supplied through the environment
- [x] Document architecture, tradeoffs, and local setup in the README

## Phase 7: Build a Minimal Frontend

Start this phase after the API workflows are stable and documented.

- [x] 7.1 Choose a minimal client approach
- [x] 7.2 Add registration, login, and profile editing
- [x] 7.3 Add book search and book details
- [x] 7.4 Add a personal shelf with reading-status filters
- [x] 7.5 Add friend search, requests, and friend lists
- [x] 7.6 Add ratings and reviews directly to shelf entries
- [x] 7.7 Use the frontend to exercise the same privacy and authorization rules as the API

## Optional Features

Consider these after the core reading and friendship workflows are complete.

- [ ] Add notifications for friend requests and reviews
- [ ] Add reading goals, progress tracking, and reading statistics
- [ ] Add book lists or recommendations shared with friends
- [ ] Add external book-catalog integration
- [ ] Add content reporting and moderation tools

## End-to-End Definition of Done

- [x] The application can be started locally using documented commands
- [x] A reader can register, log in, and manage their profile
- [x] A reader can find a book and add it to their shelf as wanted, reading, read, or did not finish
- [x] A reader can connect with another reader through friend requests
- [x] A reader can add a rating and review to a book on their shelf
- [x] Private and friends-only reading activity is not exposed to unauthorized users
- [x] Book, shelf, and review lists support the documented filters and pagination
- [ ] Core behavior is covered by automated tests and documented through OpenAPI
- [x] The repository contains no secrets, and the README explains architecture, tradeoffs, and local setup
