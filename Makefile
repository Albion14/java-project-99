.PHONY: setup

ifeq ($(OS),Windows_NT)
export PATH := C:/Program Files/Git/bin;$(PATH)
endif

setup:
	npm i
	npx build-frontend
	gradle --no-daemon clean build
