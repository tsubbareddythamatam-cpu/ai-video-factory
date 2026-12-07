.PHONY: up down run test

up:
	docker compose -f infra/compose.yaml up -d --build

down:
	docker compose -f infra/compose.yaml down

run:
	mvn -pl app -am spring-boot:run

test:
	mvn verify
