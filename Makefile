.PHONY: test clean compile checkstyle pmd spotbugs eslint linting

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

eslint: frontend/node_modules
	cd frontend && npm run lint

linting: checkstyle pmd spotbugs eslint
