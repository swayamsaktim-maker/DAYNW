# Core Productivity Design Notes

**Status:** Preliminary. This document describes product intent, not a verified description of the current implementation.

## Experience areas

1. **Today view:** A clear overview of the user's day.
2. **Schedule:** A chronological view of planned commitments.
3. **Tasks:** A place to capture and organise work.
4. **Reminders:** A way to review upcoming alerts.
5. **Planning assistant:** A conversational or guided workflow for proposing a daily plan.

## Interaction principles

- Make the next useful action easy to find.
- Show dates and times unambiguously.
- Distinguish saved commitments from proposed changes.
- Let users inspect and edit AI-generated plans before applying them.
- Confirm destructive or consequential operations.

## Conceptual information

Potential concepts include users, schedule entries, tasks, reminders, and planning suggestions. These are product concepts only; they are not a confirmed database schema.

## Reliability and safety

- Use a consistent time-zone strategy across storage, display, and notifications.
- Prevent accidental duplicate actions where practical.
- Handle unavailable notification or AI services gracefully.
- Keep private planning data accessible only to its authorised user.

## Architecture

Architecture, persistence, provider integrations, and UI structure must be documented after inspecting the existing application source. Do not infer them from this preliminary specification.