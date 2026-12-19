FROM maven:3.9.9-eclipse-temurin-21-alpine AS builder
WORKDIR /workspace
COPY pom.xml .
COPY depguard-sync/pom.xml depguard-sync/pom.xml
COPY benchmark-harness/pom.xml benchmark-harness/pom.xml
COPY sla-canary-engine/pom.xml sla-canary-engine/pom.xml
COPY govguard-policy/pom.xml govguard-policy/pom.xml
RUN mvn -q dependency:go-offline || true
COPY . .
RUN mvn -q test-compile

CMD ["bash", "/workspace/run-60s-demo.sh"]
