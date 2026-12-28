.PHONY: setup start lint test build

ifeq ($(OS),Windows_NT)
export PATH := C:/Program Files/Git/bin;$(PATH)
endif

setup:
	npm i
	npx build-frontend
	./gradlew --no-daemon clean build

start:
	./gradlew --no-daemon bootRun

lint:
	./gradlew spotlessCheck

test:
	./gradlew test

build:
	./gradlew build
