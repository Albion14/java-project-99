.PHONY: setup

setup:
	npm i
	npx build-frontend
	gradle --no-daemon clean build
