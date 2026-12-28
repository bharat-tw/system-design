# Topmate product plan — Java Backend Engineering Toolkit

> Planning copy, not a live offer. The URL Shortener is deployed and its API user journey passed CLI smoke tests; visual browser review and screenshots remain. Only this project has been started; the remaining nine projects and bundles are roadmap items.

## URL Shortener — individual listing draft

**Title:** Java URL Shortener System Design Project — Spring Boot + React Live Demo

**Short description:** Learn how a Java backend turns long URLs into short links. Explore the REST API, PostgreSQL persistence, Redis cache-aside redirects, click analytics, Docker setup and the React demo. Includes source code, tests, architecture notes and interview prompts.

**What the buyer receives:** Backend source ZIP; React source ZIP; local setup and deployment instructions; API/Postman collection; architecture and scalability notes; interview guide; Docker configuration; purchaser educational-use license. The code is educational and not advertised as production-hardened.

**Suggested introductory price:** ₹799–₹1,499 (validate with audience and support scope). Suggested base test price: ₹999. Pricing is a commercial recommendation, not a guarantee of demand.

**Demo URL:** https://topmate-url-shortener.vercel.app (deployed and API smoke-tested; complete visual browser review and capture screenshots before publishing the offer).

**Preview screenshots:** Capture the deployed desktop playground, responsive mobile view, architecture diagram and Swagger API after deployment. Do not use mock request-success screenshots as evidence of a live backend.

## Bundle strategy (roadmap only)

- **Individual project:** each verified project sold separately; proposed range ₹799–₹1,499 depending on depth and support.
- **Professional bundle:** curate 3–4 projects after those projects are completed, tested and independently deployable; proposed range ₹2,999–₹4,999.
- **Complete 10-project bundle:** publish only after all ten source packages, frontends, tests, docs, licenses and live-demo verification checklists exist; proposed range ₹6,999–₹9,999, with updates clearly scoped.

Bundle contents must not imply that roadmap projects are already included. The initial version does not claim that a public Vercel deployment exists.

## Customer FAQ draft

**Do I need to install anything to explore the demo?** No, once the public Vercel demo and backend are deployed. The downloadable source has a documented local setup and requires Java 21, Node, Maven and Docker.

**Does the demo call a real backend?** Yes. The Vercel app calls the Spring Boot REST API deployed on Railway. Health, CORS, create, redirect, analytics and history passed remote CLI smoke tests. Complete visual browser review before launch.

**What backend technologies are included?** Java 21, Spring Boot 3, Spring Security/CORS, PostgreSQL, Redis, Maven, JUnit 5, Mockito, Testcontainers, Flyway, OpenAPI/Swagger and Docker.

**Can I use the code commercially?** The included purchaser license allows personal learning and private portfolio use, not redistribution, resale or using the source as a competing template product. Obtain legal review and tailor terms before selling.

**Is this production-ready?** No. It is an educational reference. Public abuse prevention, authentication, rate limiting, link reputation checks, observability and scaling hardening are documented follow-up work.

**Are updates and support included?** Define a specific update window, support channel and response scope on the actual listing; no unlimited support should be implied.

## Launch checklist

1. Verify all real API journeys in `docs/DEPLOYMENT.md` from the public URL and save test evidence.
3. Capture real screenshots and record exact deployment URLs.
4. Generate clean backend/frontend source archives with `scripts/package-url-shortener.sh`.
5. Review the license, product claims, privacy disclosure and support limits.
6. Upload the individual listing to Topmate; add bundle listings only as projects are completed.

