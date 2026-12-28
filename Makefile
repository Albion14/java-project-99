.PHONY: setup lint test build

ifeq ($(OS),Windows_NT)
export PATH := C:/Program Files/Git/bin;$(PATH)
endif

setup:
	npm i
	npx build-frontend
	./gradlew --no-daemon clean build

lint:
	./gradlew spotlessCheck

test:
	./gradlew test

build:
	./gradlew build
