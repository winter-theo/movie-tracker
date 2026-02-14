#!/bin/bash

echo "========================================"
echo "  TRACKER DE FILMS ET SERIES"
echo "  Lancement de l'application..."
echo "========================================"
echo ""

# Vérifier que Maven est installé
if ! command -v mvn &> /dev/null; then
    echo "[ERREUR] Maven n'est pas installé"
    echo ""
    echo "Installation :"
    echo "  macOS : brew install maven"
    echo "  Ubuntu : sudo apt install maven"
    echo "  Ou téléchargez sur : https://maven.apache.org/download.cgi"
    echo ""
    exit 1
fi

# Vérifier que Java est installé
if ! command -v java &> /dev/null; then
    echo "[ERREUR] Java n'est pas installé"
    echo ""
    echo "Installation :"
    echo "  macOS : brew install openjdk@21"
    echo "  Ubuntu : sudo apt install openjdk-21-jdk"
    echo "  Ou téléchargez sur : https://adoptium.net/"
    echo ""
    exit 1
fi

echo "[OK] Java détecté"
java -version
echo ""

echo "[OK] Maven détecté"
mvn -version
echo ""

echo "Lancement de l'application..."
echo ""

mvn javafx:run

if [ $? -ne 0 ]; then
    echo ""
    echo "[ERREUR] L'application n'a pas pu démarrer"
    echo "Vérifiez les messages d'erreur ci-dessus."
    echo ""
    exit 1
fi

echo ""
echo "Application fermée."
