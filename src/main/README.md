# 📅 CLI-Agenda

> **Complete management of notes, tasks and events from the terminal.**
> Console application written in Java that centralises the management of relevant information for the user.

---

## 📋 Description

**CLI-Agenda** is a console application written in Java that centralises the management of relevant information for the user. It allows you to create, edit, list and delete tasks and notes, and to register and receive notifications for important events.

The tool offers **filtering and sorting** by priority, status and date, and supports **event repetition** yearly or customised.

The project is developed following **agile methodologies**, guided by user stories and a collaborative workflow based on branches, Pull Requests and daily meetings.

---

## 🎯 Project goals

- Manage **tasks, notes and events** completely from the terminal.
- Offer **filtering and sorting** by priority, status and date.
- Support **event repetition** (yearly or customised).
- Send **notifications** for upcoming events.
- Keep an **intuitive and fast** experience in the terminal.

---

## 🧩 System domains

| Domain | Description |
|--------|-------------|
| **Tasks** | Create, update, list and delete tasks. Mark as completed and filter by priority, status or date proximity. |
| **Notes** | Create, edit, list and delete notes. Each note must be related to a task, and tasks can have several notes. |
| **Events** | Register important events (birthdays, reminders, appointments). Yearly or customised repetition. Notifications for upcoming events. Tasks can be added to events. |

---

## 🧩 Implementation levels

| Level | % Project | Scope |
|-------|-----------|-------|
| **Level 1** | 50% | Complete management of **one domain** (Tasks) from the console with database persistence. |
| **Level 2** | 80% | Adding a **second domain** (Notes), manageable from the console with full persistence. |
| **Level 3** | 100% | Adding a **third domain** (Events), complete and coherent management with persistence. |

---

## 🛠️ Minimum technical requirements

- ✅ **Repository** pattern for persistence management.
- ✅ At least **three different design patterns** in the business logic (Singleton, Factory, Strategy, Observer, Builder...).
- ✅ **Clear project structure separated by feature** (features or modules).
- ✅ **SOLID** principles in class design and implementation.
- ✅ Database deployed in a **Docker container**.
- ✅ At least **two main features tested**.
- ✅ Use of **DTOs** for communication between layers (without exposing domain entities).
- ✅ Use of **Java records** for DTOs (immutability and less boilerplate code).
- ✅ Use of **Optional** in methods that can return null values.

---

## 🌿 Git workflow

### Main branches

| Branch | Purpose |
|--------|---------|
| `main` | Stable branch — version ready for production. |
| `dev` | Development branch — integration of new features before moving to `main`. |

### Initial technical branches

| Technical task | Branch name |
|----------------|-------------|
| Create Docker Container | `chore/docker-setup` |
| Create Project Structure by Feature | `chore/project-structure` |
| Create / Update README | `docs/readme-update` |

### Branch convention

Branches follow the **Conventional Branch** convention.

### Work cycle

1. Clone the repository (`git clone`).
2. Create a branch from `dev` for the assigned task.
3. Develop the feature with **small and descriptive commits**.
4. When the story meets all **acceptance criteria**, open a **Pull Request** to `dev`.
5. Merge the changes into `main` once validated.
6. Update the local repository and start a new cycle.

---

## 📝 User stories

User stories are managed as **issues** in the GitHub project board, following this format:

> **As a** [user profile],
> **I want** [an action],
> **so that** [a benefit/value].

### Epic User Story — CLI-Agenda

> **As a** CLI-Agenda user,
> **I want** to manage all my tasks, notes and important events from the terminal,
> **so that** I can organise my personal and professional life efficiently without depending on graphical applications.

### Acceptance Criteria (Epic)

- [ ] The user can create, update, list and delete tasks.
- [ ] Tasks can be marked as completed and filtered by priority, status or date proximity.
- [ ] The user can create, edit, list and delete notes.
- [ ] Each note must be related to a task, and tasks can have several notes.
- [ ] The user can register important events, such as birthdays, reminders or appointments.
- [ ] Events can repeat yearly or in a customised way.
- [ ] The application sends notifications for upcoming events.
- [ ] Tasks can be added to events.
- [ ] All features can be done completely from the terminal with clear commands.

---

## 🎯 Domain 1: Tasks (Level 1)

### US-01 — View task list

**As a** CLI-Agenda user,
**I want** to see a list of all my tasks,
**so that** I can have a general view and easily access the management options.

**Acceptance criteria:**

- [ ] The list shows title, priority, status and due date.
- [ ] It allows filtering by priority, status or date proximity.
- [ ] It allows sorting by priority, status or date.
- [ ] From the list I can access edit, complete or delete options.

---

### US-02 — Create a task

**As a** CLI-Agenda user,
**I want** to create a new task,
**so that** I can keep track of things I need to do.

**Acceptance criteria:**

- [ ] The form asks for title, description, priority and due date.
- [ ] The system validates that the title is not empty.
- [ ] The task is saved in the database.
- [ ] A confirmation message is shown after creation.

---

### US-03 — Edit a task

**As a** CLI-Agenda user,
**I want** to edit an existing task,
**so that** I can keep its information up to date.

**Acceptance criteria:**

- [ ] The system allows modifying title, description, priority and due date.
- [ ] The changes are saved in the database.
- [ ] A confirmation message is shown after saving.

---

### US-04 — Delete a task

**As a** CLI-Agenda user,
**I want** to delete a task,
**so that** tasks that are no longer relevant are not shown.

**Acceptance criteria:**

- [ ] The system asks for confirmation before deleting.
- [ ] The task is removed from the database.
- [ ] A confirmation message is shown after deletion.

---

### US-05 — Mark a task as completed

**As a** CLI-Agenda user,
**I want** to mark a task as completed,
**so that** I can see what I have already done.

**Acceptance criteria:**

- [ ] The status of a task can be changed to completed.
- [ ] The change is saved in the database.
- [ ] The list shows the updated status.

---

## 🎯 Domain 2: Notes (Level 2)

### US-06 — View note list

**As a** CLI-Agenda user,
**I want** to see a list of all my notes,
**so that** I can have a general view and easily access the management options.

**Acceptance criteria:**

- [ ] The list shows title, content and the related task.
- [ ] It allows filtering by related task.
- [ ] From the list I can access edit or delete options.

---

### US-07 — Create a note

**As a** CLI-Agenda user,
**I want** to create a new note,
**so that** I can write down extra information related to a task.

**Acceptance criteria:**

- [ ] The form asks for title, content and the related task.
- [ ] The system validates that the title is not empty.
- [ ] The note must be related to an existing task.
- [ ] The note is saved in the database.
- [ ] A confirmation message is shown after creation.

---

### US-08 — Edit a note

**As a** CLI-Agenda user,
**I want** to edit an existing note,
**so that** I can keep its information up to date.

**Acceptance criteria:**

- [ ] The system allows modifying title, content and the related task.
- [ ] The changes are saved in the database.
- [ ] A confirmation message is shown after saving.

---

### US-09 — Delete a note

**As a** CLI-Agenda user,
**I want** to delete a note,
**so that** notes that are no longer relevant are not shown.

**Acceptance criteria:**

- [ ] The system asks for confirmation before deleting.
- [ ] The note is removed from the database.
- [ ] A confirmation message is shown after deletion.

---

## 🎯 Domain 3: Events (Level 3)

### US-10 — View event list

**As a** CLI-Agenda user,
**I want** to see a list of all my events,
**so that** I can have a general view and easily access the management options.

**Acceptance criteria:**

- [ ] The list shows title, date, repetition type and related tasks.
- [ ] It allows filtering by date or repetition type.
- [ ] From the list I can access edit or delete options.

---

### US-11 — Register an event

**As a** CLI-Agenda user,
**I want** to register a new event,
**so that** I can remember important dates like birthdays, reminders or appointments.

**Acceptance criteria:**

- [ ] The form asks for title, date and repetition type (none, yearly, customised).
- [ ] The system validates that the title is not empty and the date is valid.
- [ ] The event is saved in the database.
- [ ] A confirmation message is shown after registration.

---

### US-12 — Edit an event

**As a** CLI-Agenda user,
**I want** to edit an existing event,
**so that** I can keep its information up to date.

**Acceptance criteria:**

- [ ] The system allows modifying title, date and repetition type.
- [ ] The changes are saved in the database.
- [ ] A confirmation message is shown after saving.

---

### US-13 — Delete an event

**As a** CLI-Agenda user,
**I want** to delete an event,
**so that** events that are no longer relevant are not shown.

**Acceptance criteria:**

- [ ] The system asks for confirmation before deleting.
- [ ] The event is removed from the database.
- [ ] A confirmation message is shown after deletion.

---

### US-14 — Add a task to an event

**As a** CLI-Agenda user,
**I want** to add a task to an event,
**so that** I can link actions I need to do to a specific event.

**Acceptance criteria:**

- [ ] From an event, I can select an existing task to add to it.
- [ ] The relationship is saved in the database.
- [ ] The event list shows the related tasks.

---

### US-15 — Receive notifications for upcoming events

**As a** CLI-Agenda user,
**I want** to receive notifications for upcoming events,
**so that** I do not forget important dates.

**Acceptance criteria:**

- [ ] The application shows a notification when an event is close.
- [ ] The notification includes the event title and date.
- [ ] Notifications consider yearly and customised repetition.

---

## 🧩 Epic User Stories

### Epic 1 — Tasks management

> **As a** CLI-Agenda user,
> **I want** to manage my tasks from the terminal,
> **so that** I can organise my day quickly and without graphical applications.

**Includes:** US-01, US-02, US-03, US-04, US-05.

---

### Epic 2 — Notes management

> **As a** CLI-Agenda user,
> **I want** to manage my notes from the terminal,
> **so that** I can keep extra information related to my tasks.

**Includes:** US-06, US-07, US-08, US-09.

---

### Epic 3 — Events management

> **As a** CLI-Agenda user,
> **I want** to manage my events from the terminal,
> **so that** I can remember important dates and receive notifications.

**Includes:** US-10, US-11, US-12, US-13, US-14, US-15.

---

## 📊 Summary

| ID | Story | Domain | Level |
|----|-------|--------|-------|
| US-01 | View task list | Tasks | 1 |
| US-02 | Create task | Tasks | 1 |
| US-03 | Edit task | Tasks | 1 |
| US-04 | Delete task | Tasks | 1 |
| US-05 | Mark task as completed | Tasks | 1 |
| US-06 | View note list | Notes | 2 |
| US-07 | Create note | Notes | 2 |
| US-08 | Edit note | Notes | 2 |
| US-09 | Delete note | Notes | 2 |
| US-10 | View event list | Events | 3 |
| US-11 | Register event | Events | 3 |
| US-12 | Edit event | Events | 3 |
| US-13 | Delete event | Events | 3 |
| US-14 | Add task to event | Events | 3 |
| US-15 | Receive notifications | Events | 3 |

---

## 🗓️ Agile ceremonies

### Daily Meetings

Short daily meetings where each team member shares:

- 🕒 **What did I do yesterday?**
- 🎯 **What will I do today?**
- 🚧 **Do I have any blockers or impediments?**

These ceremonies help to keep **transparency**, **find problems early** and **encourage continuous collaboration**.

---

## 📚 Reference documentation

- 🔗 **Guide: Code Management**
- 🔗 **Conventional Branch**

---

## 🚀 Getting started

    # 1. Clone the repository
    git clone <repository-url>

    # 2. Switch to the development branch
    git checkout dev

    # 3. Create a branch for the assigned task
    git checkout -b chore/docker-setup

    # 4. Develop and commit
    git add .
    git commit -m "chore: add Docker container setup"

    # 5. Push the branch and open a Pull Request to dev
    git push origin chore/docker-setup

---

## 📁 Project structure

    src/
    ├── main/
    │   ├── java/
    │   │   └── .../features/
    │   │       ├── tasks/
    │   │       │   ├── domain/
    │   │       │   ├── application/
    │   │       │   ├── infrastructure/
    │   │       │   └── presentation/
    │   │       ├── notes/
    │   │       └── events/
    │   └── resources/
    └── test/

---

## 🧪 Testing

At least **two main features** of the system are tested, covering the critical use cases defined in the user stories.

---

## 🐳 Docker

The database is deployed with **Docker**, so the environment is reproducible and isolated.

---

## 🎨 User experience

**CLI-Agenda** must be **intuitive and fast**, prioritising efficiency in the terminal. Commands must be clear and consistent, and the output must be readable and easy to understand.

---

## 📄 Notes

- User stories are **flexible**: the team can adjust acceptance criteria and add extra tasks as long as the functional goal is kept.
- If a story is too big or complex, it can be **split into smaller stories** (epic user stories).
- Every story must have **at least one acceptance criterion** to know when it is complete.

---

## 👥 Team

| Member    | Role |
|-----------|------|
| Ali       | — |
| Aristides | — |
| Angelica  | — |

---

## 📄 License

Academic project — educational use.