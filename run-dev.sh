#!/bin/bash

echo "========================================"
echo "  DASH ANALYTICS - DESENVOLVIMENTO LOCAL"
echo "========================================"
echo ""
echo "Iniciando aplicacao em modo desenvolvimento..."
echo "- Usando banco H2 em memoria"
echo "- Porta: 8080"
echo "- H2 Console: http://localhost:8080/h2-console"
echo ""

./mvnw spring-boot:run -Dspring-boot.run.profiles=dev


