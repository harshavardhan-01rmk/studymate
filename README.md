# StudyMate

An AI document Q&A app. Upload a PDF, ask questions, and get answers based on that document.

## How it works (RAG)

1. **Upload:** the PDF is read page by page and split into chunks.
2. **Embed and store:** each chunk is converted to an embedding (768 numbers) and stored in PostgreSQL with pgvector.
3. **Ask:** the question is embedded, the closest chunks are retrieved, and they are sent to the language model.
4. **Answer:** the model writes a reply using only that retrieved context.

## Tech stack

- Java 17, Spring Boot 4.2, Spring AI 2.1
- PostgreSQL with pgvector (Docker)
- Spring Data JPA
- Ollama running `llama3.2` (answers) and `nomic-embed-text` (embeddings) locally
- HTML for the simple front end

## Run it locally

1. Install Java, Docker Desktop and Ollama.
2. Pull the models:
   ```
   ollama pull llama3.2
   ollama pull nomic-embed-text
   ```
3. Start the database:
   ```
   docker run -d --name studymate-db -p 5432:5432 -e POSTGRES_PASSWORD=postgres pgvector/pgvector:pg17
   ```
4. Start the app:
   ```
   ./mvnw spring-boot:run
   ```
5. Open http://localhost:8080, upload a PDF, then ask a question.

The database password in `application.properties` is a local practice value, not a real secret.

## Current limitations

- Text PDFs only (scanned pages are not supported yet).
- Answers can be wrong, so check them against the document.
- No login yet; all uploaded documents are searched together.

## Planned

- Show the source page with each answer
- User login (Spring Security)
- Quiz generator from the uploaded notes
- Tests and Docker Compose setup