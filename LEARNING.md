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
- Done: Watchtower deployed the PR #2 image and later ones (see the milestones below).

## Milestone 1 - Chat endpoint with ChatClient and an API key (2026-12-21)

**Built**
- `POST /chat` (one reply) and `POST /chat/stream` (tokens as server-sent events, `Flux<String>`), using a
  `ChatClient` built from `ChatClient.Builder` with a default system prompt.
- `ApiKeyFilter`: `/chat` and `/chat/**` need the header `X-API-Key`; it fails closed (no key configured = everything
  rejected), compares in constant time, and leaves `/actuator/health` open. 5 unit tests.
- Pushed through the CI/CD chain: Watchtower redeployed each merge on the VM within about 2 minutes.

**Concepts**
- `ChatClient` is Spring AI's fluent client over a chat model; the Ollama starter supplies the model.
- Streaming vs one-shot replies: SSE lets a UI show tokens as they arrive.
- Fail closed, constant-time comparison, and why the health endpoint stays open (orchestrators must reach it).
- Secrets hygiene: the key lives in an env var / file on the VM, never in the repo. It leaked into screenshots three
  times, so it was rotated each time. Lesson: never print a secret, and clear the terminal before screenshots.

**Still unclear** (to be filled in by the user)
- Unanswered check question: why does the phone app call our Spring backend and not Ollama directly?

## Milestone 1b - Public HTTPS ingress (2026-12-21 to 2026-12-22)

**Built**
- Compared three ways to expose the backend: a global load balancer (built, then deleted), a Spring gateway on the
  VM (chosen), and Cloudflare Tunnel (not used). Reactive Spring Cloud Gateway in its own repo
  (`springboot-rag-gateway`) with its own image and CI/CD.
- GCP: org-policy override allowing an external IP for `llm-cpu-1` only, a reserved static IP, SSH limited to the IAP
  range, RDP rule deleted, a firewall rule for ports 80/443 on VMs tagged `edge`.
- DNS record `chat.maradek.com` (DNS only), a Let's Encrypt certificate via certbot, TLS in the gateway with live
  reload, a renewal deploy hook, Watchtower watching both containers. Verified from outside: valid HTTPS, 404 for
  unrouted paths, 401 without the key.

**Concepts**
- Gateway vs load balancer vs tunnel: what each owns (TLS, routing, public IP) and what each costs.
- Reactive (WebFlux/Netty) vs servlet gateway: threads per request vs event loop; why streaming favours reactive.
- TLS and Let's Encrypt: the HTTP-01 challenge needs port 80; certificates last 90 days and renew automatically.
- Least privilege on the network: network tags scope a firewall rule to one VM; default rules open SSH/RDP to the
  world and should be tightened before a VM gets a public IP.
- Org policies: a list constraint can be overridden per project, and per instance with an allow-list entry.

**Still unclear** (to be filled in by the user)
- Unanswered check question: the gateway rejects oversized bodies and unknown paths, and the app checks the key too;
  why have both layers (defense in depth)?

**Open**
- Confirm `sudo certbot renew --dry-run` succeeds (its output has not been seen yet).
- Rate limiting and an API-key check at the gateway; an automated TLS test.
- Next: the Flutter mobile app (`mobile/`, package `com.maradek`), then RAG v1 (milestone 2).
- Stop `llm-cpu-1` when a session ends (it and the static IP bill while it runs).
