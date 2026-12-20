# LEARNING.md - learning log

One entry per milestone: date, what we built, concepts learned, and what is still unclear.
Claude Code reads this file at the start of each session.

## Milestone 0 - Scaffold and CI/CD (2026-12-20)

**Built**
- Spring Boot 4.2.1 / Spring AI 2.1.1 / Java 25 app (Web, Ollama, Actuator) with a multi-stage Dockerfile.
- GitHub Actions: on push to `main` run `./mvnw verify`, build the image, push
  `bngferoz/springboot-rag:latest` and `:<commit-sha>` to Docker Hub. Pull requests only build.
- GCP VM `llm-cpu-1`: Docker, the app container (`--network host`, `--restart unless-stopped`) and Watchtower
  (polls Docker Hub every 120 s and restarts the app on a new image).
- Push-to-deploy test: PR #2 exposed `/actuator/info` with a build label.

**Concepts**
- CI vs CD, and why the deploy is pull-based: the VM has no public IP, so GitHub cannot reach it; the VM only
  needs outbound access (Cloud NAT) to pull from Docker Hub.
- Multi-stage Docker build: JDK image compiles, a smaller JRE image runs, as a non-root user.
- `--network host`: the container shares the VM's network, so the app reaches Ollama on `127.0.0.1:11434`
  without exposing that port.
- Secrets: the Docker Hub token lives only as a GitHub Actions secret, never in the repo.

**Still unclear** (to be filled in by the user)
- (none recorded yet)

**Open**
- Confirm Watchtower deployed the PR #2 image (`/actuator/info` shows `deploy-test-1`).
- Next: milestone 1 - `ChatClient` chat endpoint (see CLAUDE.md section 5).
