# DAYNW Engineering Steering

## Working with the codebase

- Inspect the existing repository before proposing architecture or changing frameworks.
- Preserve working behaviour and follow established project conventions.
- Do not invent package scripts, dependencies, API routes, environment variables, or database schemas.
- Keep changes focused and explain important trade-offs.

## Reliability

- Treat date, time, locale, and time-zone handling as core correctness requirements.
- Validate user input and handle errors with useful feedback.
- Make reminder and schedule operations predictable; avoid duplicate or silent destructive actions.
- Add tests for important behaviour where the existing stack supports them.

## Privacy and security

- Never commit secrets or real user data.
- Use environment variables for credentials and document required variables only after verifying their use.
- Minimise personal data collection and avoid exposing it in logs.
- Treat external and AI-provided content as untrusted input.

## Kiro workflow

- Use feature specifications to clarify requirements, design, and implementation tasks.
- Keep steering documents aligned with actual project decisions.
- Record implementation and validation truthfully; do not claim a task or test is complete unless it has been completed.
- Revisit specifications when implementation reveals a genuine change in scope or constraints.