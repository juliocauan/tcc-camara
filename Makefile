.PHONY: build iniciar instalador instalador-windows limpar

build:
	cd backend && mvn -q package
	cd frontend && npm install && npx ng build
	cd desktop && npm install

iniciar: build
	cd desktop && npm start

instalador: build
	./scripts/gerar-jre.sh
	cd desktop && npm run instalador:linux

instalador-windows: build
	./scripts/gerar-jre.sh windows-amd64
	cd desktop && npm run instalador:windows

limpar:
	cd backend && mvn -q clean
	rm -rf frontend/dist desktop/dist
