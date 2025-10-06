#!/bin/bash

# Récupération des arguments
server="$1"
player="$2"
world="$3"

# Chemin du dossier du script
Directory="/home/Lupulus/ServeurMinecraft/lobby/plugins/ShellCommand/Scripts/"

# Chemin du fichier log d'erreur du script
LOG_FILE="${Directory}log_example.txt"

echo "----- FICHIER LOG DU SCRIPT 'example2.sh' -----" >> "$LOG_FILE"

# Vérification des arguments
echo "Arguments reçus : $@" >> "$LOG_FILE"

if [ "$#" -lt 3 ]; then
    echo "Usage: $0 <server> <player> <world>" | tee -a "$LOG_FILE"
    exit 1
fi

# Démarrer le serveur
if screen -ls | grep -q "$server"; then
    echo "Le serveur $server est déjà en cours d'exécution." >> "$LOG_FILE"
else
    echo "Démarrage du serveur $server..." >> "$LOG_FILE"
    cd "/home/Lupulus/ServeurMinecraft/$server" || exit 1
    ./start.sh 2>> "$LOG_FILE"
fi

# Vérifier si le serveur est en cours d'exécution
if screen -ls | grep -q "$server"; then
    echo "Le serveur $server s'est bien lancé." >> "$LOG_FILE"
    echo "Exécution du script 'example3.sh'pour la téléportation de $player" >> "$LOG_FILE"
else
    echo "Le serveur $server ne s'est pas lancé correctement, vérifiez les logs!" >> "$LOG_FILE"
    cat "/home/Lupulus/ServeurMinecraft/$server/logs/latest.log" >> "$LOG_FILE" 2>/dev/null
fi
echo "===== FIN DU SCRIPT 'example2.sh'=====" >> "$LOG_FILE"
