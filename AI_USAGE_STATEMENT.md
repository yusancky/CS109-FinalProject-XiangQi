# AI Usage Statement

## Coding Agents

This project uses AI agents as development assistants. Specifically, we have used [GitHub Copilot](https://github.com/features/copilot) and [Codex](https://chatgpt.com/codex/) to:

- Draft Markdown files;
- Review changes;
- Resolve Git conflicts;
- Perform relatively mechanical edits (e.g. replacing class names across the codebase, adjusting the position and size of elements when resizing GUI windows, etc.);
- Draft Java I/O code for process interaction (e.g. reading/writing an engine's stdin/stdout/stderr streams, draining stderr to prevent pipe-buffer blocking, and coordinating the reader/writer threads).

During PR review, the agents raised logic-related issues and suggestions. Apart from those, all logic-related changes were made by human contributors.

AI-generated output is reviewed by humans, and human maintainers remain responsible for the final code.

## LLMs

We also use LLMs as learning references for Java, JavaFX and jfmt. This usage was for reference purposes only; it did not involve generating code and did not replace human implementation.
