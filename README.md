[![CI/CD](https://github.com/bngferoz/springboot-rag/actions/workflows/ci-cd.yml/badge.svg)](https://github.com/bngferoz/springboot-rag/actions/workflows/ci-cd.yml)

# springboot-rag

Java / Spring Boot 4.2 / Spring AI 2.1 learning project: chat and RAG against an Ollama LLM served from a GCP VM.
See `CLAUDE.md` for the full project handoff and roadmap.

## Run locally (JDK 25)

1. Start the VM and open the IAP tunnel (see CLAUDE.md section 4) so `http://localhost:11434` reaches Ollama.
2. Run:

```
./mvnw spring-boot:run
```

Windows PowerShell: `.\mvnw.cmd spring-boot:run`. Health check: `http://localhost:8080/actuator/health`.

## Docker

```
docker build -t springboot-rag .
```

## CI/CD (planned)

GitHub Actions builds the image and pushes it to a public Docker Hub repo; the VM pulls the new image automatically.

## Related repositories
- [springboot-rag-gateway](https://github.com/bngferozahmed/springboot-rag-gateway): the public edge (reactive Spring Cloud Gateway, TLS and routing) in front of this app.
