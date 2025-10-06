#!/bin/bash

# Récupération des arguments
server="$1"
player="$2"
world="$3"

# Chemin du dossier du script
Directory="/home/Lupulus/ServeurMinecraft/lobby/plugins/ShellCommand/Scripts/"

# Chemin du fichier log d'erreur du script
LOG_FILE="${Directory}log_example.txt"

# Supprimer le fichier de log s'il existe
[ -e "$LOG_FILE" ] && rm "$LOG_FILE"
# Créer le fichier de log
touch "$LOG_FILE"
echo "===== FICHIER LOG DES SCRIPTS 'example.sh' =====" >> "$LOG_FILE"
echo "Lancement du script d'ouverture le $(date)\n" >> "$LOG_FILE"

# Vérification des arguments
echo "Arguments reçus : $@" >> "$LOG_FILE"

if [ "$#" -lt 3 ]; then
    echo "Usage: $0 <server> <player> <world>" | tee -a "$LOG_FILE"
    exit 1
fi

# Vérifier si le serveur est en cours d'exécution
if screen -ls | grep -q "$server"; then
    echo "Le serveur $server est déjà lancé." >> "$LOG_FILE"
    sleep 1
    # Crée une commande à exécuter pour la téléportation
    command="send $player $server\r"

    screen -S bungeeCord -p 0 -X stuff "$command"
    echo "Téléportation du joueur $2 au serveur $1 via la commande : $command" >> "$LOG_FILE"
else
    echo "Le serveur $server n'est pas lancé, procédure de lancement en cours!" >> "$LOG_FILE"
    command="sc script example2 -spw $server $player $world\r"
    
    screen -S lobby -p 0 -X stuff "$command"
    echo "Exécution du script 'example2.sh' pour démarage du serveur $1 et téléportation du joueur $2 via la commande : $command" >> "$LOG_FILE"
fi
echo "===== FIN DU SCRIPT 'example1.sh'=====" >> "$LOG_FILE"
