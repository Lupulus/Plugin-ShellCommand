#!/bin/bash

# Récupération des arguments
server="$1"
player="$2"
sleep="$3"
customArg="$4"

# Chemin du dossier du script
Directory="/home/Lupulus/ServeurMinecraft/lobby/plugins/ShellCommand/Scripts/"

# Chemin du fichier log d'erreur du script
LOG_FILE="${Directory}log_example.txt"

echo "----- FICHIER LOG DU SCRIPT 'example3.sh' -----" >> "$LOG_FILE"

# Vérification des arguments
echo "Arguments reçus : $@" >> "$LOG_FILE"

if [ "$#" -lt 3 ]; then
    echo "Usage: $0 <server> <player> <custmmsg>" | tee -a "$LOG_FILE"
    exit 1
fi

sleep $3
# Crée une commande à exécuter pour la téléportation
# Crée une commande à exécuter pour la téléportation
command="msg $player $customArg\r"

screen -S lobby -p 0 -X stuff "$command"
echo "Envoie de l'ArgCustom en message privé au joueur $player via la command : $command" >> "$LOG_FILE"
command="send $player $server\r"

screen -S bungeeCord -p 0 -X stuff "$command"

echo "Téléportation du joueur $2 au serveur $1 après $3 seconde via la commande : $command" >> "$LOG_FILE"
echo "===== FIN DU SCRIPT DE TP =====" >> "$LOG_FILE"