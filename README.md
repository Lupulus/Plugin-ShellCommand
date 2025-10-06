# ShellCommand Plugin

![Version](https://img.shields.io/badge/version-1.5.2-blue.svg)
![Minecraft](https://img.shields.io/badge/minecraft-1.21.1-green.svg)
![Java](https://img.shields.io/badge/java-17-orange.svg)

## Description

ShellCommand est un plugin Minecraft Spigot qui permet d'exécuter des scripts shell depuis le serveur Minecraft. Il offre un système de gestion de scripts avec des arguments dynamiques, des comptes à rebours configurables, et un système de scripts parents/enfants.

## Fonctionnalités

- ✅ Exécution de scripts shell depuis Minecraft
- ✅ Arguments dynamiques avec placeholders (`%player%`, `%server%`, `%world%`)
- ✅ Système de compte à rebours configurable
- ✅ Scripts parents/enfants (Father-of)
- ✅ Système de permissions
- ✅ Support multilingue (Français/Anglais)
- ✅ Logs configurables
- ✅ Commandes d'information et d'aide

## Prérequis

- **Java** : Version 17 ou supérieure
- **Minecraft** : Version 1.21.1
- **Serveur** : Spigot/Paper
- **OS** : Linux (pour l'exécution des scripts bash)

## Installation

1. Téléchargez le fichier `ShellCommand-1.5.2.jar`
2. Placez-le dans le dossier `plugins/` de votre serveur
3. Redémarrez le serveur
4. Le plugin créera automatiquement les dossiers et fichiers nécessaires

## Structure des fichiers

```
plugins/ShellCommand/
├── config.yml              # Configuration principale
├── Scripts/                 # Dossier des scripts shell
│   ├── example1.sh         # Script d'exemple 1
│   ├── example2.sh         # Script d'exemple 2
│   └── example3.sh         # Script d'exemple 3
└── languages/              # Fichiers de traduction
    ├── fr.yml              # Traduction française
    └── en.yml              # Traduction anglaise
```

## Configuration

### config.yml

Le fichier de configuration principal contient :

```yaml
# Langue par défaut
default-language: "fr"  # "fr" ou "en"

# Configuration des logs
log-info: false     # Logs d'information
log-warning: true   # Logs d'avertissement  
log-severe: true    # Logs d'erreur

# Liste des scripts
scripts-list:
  example1:
    scriptname: "example1"
    description: "Description du script"
    arguments:
      Argument-1: "%server%"
      Argument-2: "%player%"
      Argument-3: "%world%"
    permission: "ShellCommand.example1"
    countdown:
      enabled: false
      countdown-time: 20
      countdown-message-mode: 1
      countdown-interval-time: 5
      countdown-send-mode: 0
      countdown-msg: "&4Lancement du script %script% dans %time% secondes"
    Father-of:
      - "script-enfant"
```

### Placeholders disponibles

- `%player%` : Nom du joueur
- `%server%` : Nom du serveur
- `%world%` : Nom du monde
- `%script%` : Nom du script
- `%time%` : Temps restant (pour les comptes à rebours)

### Modes de compte à rebours

**countdown-message-mode :**
- `0` : Pas de message
- `1` : Message continu
- `2` : Message discontinu (selon l'intervalle)

**countdown-send-mode :**
- `0` : Envoyé au joueur
- `1` : Envoyé au serveur (broadcast)
- `2` : Envoyé à la console

## Commandes

| Commande | Description | Permission |
|----------|-------------|------------|
| `/sc script <nom> -spw <serveur> <joueur> <monde>` | Exécute un script | `shellcommand.use` |
| `/sc list` | Liste tous les scripts disponibles | `shellcommand.use` |
| `/sc info <nom>` | Affiche les informations d'un script | `shellcommand.use` |
| `/sc reload` | Recharge la configuration | `shellcommand.use` |
| `/sc help` | Affiche l'aide | `shellcommand.use` |

### Options des commandes

- `-p <joueur>` : Spécifie le joueur
- `-s <serveur>` : Spécifie le serveur
- `-w <monde>` : Spécifie le monde

## Permissions

- `shellcommand.use` : Permission de base pour utiliser le plugin
- `ShellCommand.example1` : Permission pour le script example1
- `ShellCommand.example2` : Permission pour le script example2
- `ShellCommand.example3` : Permission pour le script example3

## Scripts d'exemple

Le plugin inclut trois scripts d'exemple :

### example1.sh
Script de vérification et téléportation de joueur. Vérifie si le serveur cible est allumé et téléporte le joueur, sinon lance le script example2.

### example2.sh
Script de démarrage de serveur. Démarre le serveur cible si nécessaire.

### example3.sh
Script de téléportation finale avec compte à rebours configurable.

## Développement

### Structure du projet

```
src/
├── main/
│   ├── java/
│   │   └── fr/lupulus/shellcommand/ShellCommand/
│   │       └── App.java           # Classe principale
│   └── resources/
│       ├── plugin.yml             # Métadonnées du plugin
│       ├── config.yml             # Configuration par défaut
│       ├── Scripts/               # Scripts d'exemple
│       └── languages/             # Fichiers de traduction
└── test/                          # Tests unitaires
```

### Compilation

Le projet utilise Maven pour la compilation :

```bash
mvn clean compile
mvn package
```

### Dépendances

- **Spigot API** : 1.21.1-R0.1-SNAPSHOT
- **Java** : 17
- **SnakeYAML** : Inclus dans Spigot

## Logs

Le plugin génère des logs dans différents niveaux :

- **INFO** : Informations générales (désactivé par défaut)
- **WARNING** : Avertissements
- **SEVERE** : Erreurs critiques

Les logs sont configurables dans `config.yml`.

## Support

Pour toute question ou problème :

1. Vérifiez que Java 17+ est installé
2. Vérifiez les permissions des scripts shell
3. Consultez les logs du serveur
4. Vérifiez la configuration dans `config.yml`

## Changelog

### Version 1.5.2
- Support Minecraft 1.21.1
- Amélioration du système de logs
- Correction de bugs mineurs

## Licence

Ce projet est développé par Lupulus.

---

**Note** : Ce plugin nécessite un environnement Linux pour l'exécution des scripts bash. Les scripts utilisent des commandes spécifiques comme `screen` pour la gestion des serveurs Minecraft.