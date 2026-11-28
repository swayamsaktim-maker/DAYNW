# Core Productivity Requirements

**Status:** Initial product requirements; implementation status not yet assessed.

## 1. Schedule management

As a user, I want to create, view, edit, and remove schedule entries so that I can organise my day.

Acceptance criteria:
- A schedule entry has a clear title and date/time information.
- Users can review details before saving changes.
- Existing commitments are not silently overwritten.
- Date and time behaviour is explicit and consistent.

## 2. Task management

As a user, I want to capture tasks and track their status so that I can understand what needs attention.

Acceptance criteria:
- Users can add and edit a task.
- Users can mark a task complete or reopen it.
- Task information is presented clearly.

## 3. Reminders

As a user, I want reminders for relevant tasks or events so that I can remember planned activities.

Acceptance criteria:
- Reminder timing is visible before it is saved.
- The user can change or cancel a reminder.
- Permission failures or unavailable notification capabilities are communicated clearly.

## 4. Daily planning assistance

As a user, I want help turning tasks and commitments into a practical daily plan.

Acceptance criteria:
- Suggestions are presented for review.
- Users can edit or reject suggestions.
- Existing commitments are preserved unless the user explicitly approves a change.
- Uncertain information is not presented as fact.

## 5. Trust and privacy

As a user, I want control over my personal planning information.

Acceptance criteria:
- Sensitive information is not exposed in logs or committed to source control.
- Any external integration or data sharing is clearly disclosed.
- Destructive or consequential changes require clear user intent.

## Open questions for codebase review

- What framework and runtime does the current application use?
- Where and how is data persisted?
- Which notification mechanisms are already implemented?
- Is an AI provider already integrated?
- What authentication and data-retention behaviour exists?