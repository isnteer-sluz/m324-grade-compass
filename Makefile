.PHONY: test clean compile checkstyle pmd spotbugs eslint linting native-deps native image registry-login push frontend-build

# --- Backend Image (Werte koennen per Umgebungsvariable ueberschrieben werden) ---
REGISTRY ?= ghcr.io
IMAGE    ?= $(REGISTRY)/isnteer-sluz/m324-grade-compass/backend
TAG      ?= $(shell git rev-parse --short HEAD)
DB_URL   ?= jdbc:postgresql://localhost:5432/gcdb
DB_USER  ?= gcdbUser
BASE_HREF ?= /m324-grade-compass/

# --- Software Tests (Backend, JaCoCo-Report in backend/target/site/jacoco) ---
test:
	mvn -f backend/pom.xml test

clean:
	mvn -f backend/pom.xml clean

# --- Linting ---
compile:
	mvn -B -f backend/pom.xml compile

checkstyle:
	mvn -B -f backend/pom.xml checkstyle:check

pmd: compile
	mvn -B -f backend/pom.xml pmd:check

spotbugs: compile
	mvn -B -f backend/pom.xml spotbugs:check

frontend/node_modules: frontend/package-lock.json
	cd frontend && npm ci

frontend-build: frontend/node_modules
	cd frontend && npm run build -- --configuration production --base-href "$(BASE_HREF)"

eslint: frontend/node_modules
	cd frontend && npm run lint

linting: checkstyle pmd spotbugs eslint

# --- Backend Image ---
# Bibliothek fuer den statischen Native Build (nur Linux / GitHub Runner)
native-deps:
	sudo apt-get update
	sudo apt-get install -y zlib1g-dev

# Native Binary backend/target/grade-compass (Tests laufen im eigenen Workflow)
native:
	mvn -B -f backend/pom.xml -Pnative native:compile -DskipTests

# Docker Image mit Commit-Tag und latest
image: native
	docker build backend \
		--build-arg DB_URL=$(DB_URL) \
		--build-arg DB_USER=$(DB_USER) \
		-t $(IMAGE):$(TAG) \
		-t $(IMAGE):latest

# Token kommt ueber stdin, nie als Argument (sonst sichtbar in Logs/Prozessliste)
registry-login:
	@test -n "$$REGISTRY_USER" || (echo "REGISTRY_USER is not set" && exit 1)
	@test -n "$$REGISTRY_TOKEN" || (echo "REGISTRY_TOKEN is not set" && exit 1)
	@echo "$$REGISTRY_TOKEN" | docker login $(REGISTRY) -u "$$REGISTRY_USER" --password-stdin

push: registry-login
	docker push $(IMAGE):$(TAG)
	docker push $(IMAGE):latest
