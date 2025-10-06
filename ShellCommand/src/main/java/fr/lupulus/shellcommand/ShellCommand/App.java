package fr.lupulus.shellcommand.ShellCommand;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.configuration.file.FileConfiguration;
import org.yaml.snakeyaml.Yaml;
import org.bukkit.configuration.ConfigurationSection;

import java.io.*;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class App extends JavaPlugin {

	private FileConfiguration config;
    private File scriptsDir;
    private String defaultLanguage;
    private Map<String, String> messages = new HashMap<>();
    private boolean logInfoEnabled;
    private boolean logWarningEnabled;
    private boolean logSevereEnabled;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        config = getConfig();
        createLanguageFiles(); // Création automatique des fichiers de langue
        createScriptFiles();
        loadMessages(); 
        scriptsDir = new File(getDataFolder(), "Scripts");
        if (!scriptsDir.exists()) scriptsDir.mkdirs();
        getLogger().info(getMessage("plugin.enabled") + " : " + scriptsDir.getPath());
    }

    @Override
    public void onDisable() {
        getLogger().warning(getMessage("plugin.disabled"));
    }

    private void loadMessages() {
        defaultLanguage = getConfig().getString("default-language", "fr");
        File languageDir = new File(getDataFolder(), "languages");
        File langFile = new File(languageDir, defaultLanguage + ".yml");
        // Chargement des niveaux de log depuis config.yml
        logInfoEnabled = getConfig().getBoolean("log-info");
        logWarningEnabled = getConfig().getBoolean("log-warning");
        logSevereEnabled = getConfig().getBoolean("log-severe");

        if (!langFile.exists()) {
            getLogger().warning("Le fichier de langue " + langFile.getName() + " n'existe pas, la langue par défaut sera utilisée.");
            return;
        }

        try (InputStreamReader reader = new InputStreamReader(new FileInputStream(langFile), "UTF-8")) {
            Yaml yaml = new Yaml();
            Map<String, Object> data = yaml.load(reader);

            for (Map.Entry<String, Object> entry : data.entrySet()) {
                messages.put(entry.getKey(), entry.getValue().toString());
            }
        } catch (IOException e) {
            e.printStackTrace();
            logSevere("Impossible de charger les messages du fichier de langue : " + langFile.getName());
        }
    }
    
    private void logInfo(String message) {
        if (logInfoEnabled) {
            getLogger().info(message);
        }
    }

    private void logWarning(String message) {
        if (logWarningEnabled) {
            getLogger().warning(message);
        }
    }

    private void logSevere(String message) {
        if (logSevereEnabled) {
            getLogger().severe(message);
        }
    }
    
 // Méthode pour copier les fichiers de script et convertir les fins de ligne en LF
    private void copyScriptResource(String resourcePath, File dest) {
        if (!dest.exists()) {
            try (InputStream in = getResource(resourcePath);
                 BufferedReader reader = new BufferedReader(new InputStreamReader(in));
                 OutputStream out = new FileOutputStream(dest);
                 BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(out))) {
                
                if (in == null) {
                    logWarning("Le fichier de ressource " + resourcePath + " est introuvable.");
                    return;
                }

                // Lire et écrire les lignes en convertissant les fins de ligne en LF
                String line;
                while ((line = reader.readLine()) != null) {
                    writer.write(line);
                    writer.write("\n");  // Utiliser '\n' pour LF (Unix)
                }

            } catch (IOException e) {
                logSevere("Erreur lors de la copie du fichier de script : " + resourcePath);
                e.printStackTrace();
            }
        }
    }

    // Méthode pour copier les fichiers sans changer les fins de ligne (pour les fichiers de langue)
    private void copyResource(String resourcePath, File dest) {
        if (!dest.exists()) {
            try (InputStream in = getResource(resourcePath);
                 OutputStream out = new FileOutputStream(dest)) {
                if (in == null) {
                    logWarning("Le fichier de ressource " + resourcePath + " est introuvable.");
                    return;
                }
                byte[] buffer = new byte[1024];
                int length;
                while ((length = in.read(buffer)) > 0) {
                    out.write(buffer, 0, length);
                }
            } catch (IOException e) {
                logSevere("Erreur lors de la copie du fichier de ressource : " + resourcePath);
                e.printStackTrace();
            }
        }
    }

    // Méthode pour créer les fichiers de scripts
    private void createScriptFiles() {
        File scriptsDir = new File(getDataFolder(), "Scripts");
        if (!scriptsDir.exists()) {
            scriptsDir.mkdirs(); // Création du dossier 'Scripts' s'il n'existe pas
        }

        File script1 = new File(scriptsDir, "example1.sh");
        copyScriptResource("Scripts/example1.sh", script1);
        script1.setExecutable(true); // Rendre le script exécutable

        File script2 = new File(scriptsDir, "example2.sh");
        copyScriptResource("Scripts/example2.sh", script2);
        script2.setExecutable(true); // Rendre le script exécutable

        File script3 = new File(scriptsDir, "example3.sh");
        copyScriptResource("Scripts/example3.sh", script3);
        script3.setExecutable(true); // Rendre le script exécutable
    }

    // Méthode pour créer les fichiers de langue
    private void createLanguageFiles() {
        File languageDir = new File(getDataFolder(), "languages");
        if (!languageDir.exists()) {
            languageDir.mkdirs(); // Création du dossier 'languages' s'il n'existe pas
        }

        copyResource("languages/fr.yml", new File(languageDir, "fr.yml"));
        copyResource("languages/en.yml", new File(languageDir, "en.yml"));
    }

    private String getMessage(String key) {
        return ChatColor.translateAlternateColorCodes('&', messages.getOrDefault(key, "Message non trouvé : " + key));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // Vérifiez si l'expéditeur a la permission
        if (!sender.hasPermission("shellcommand.use")) {
            sender.sendMessage(ChatColor.RED + getMessage("command.no_permission"));
            return false;
        }

        // Vérifiez si des arguments ont été fournis
        if (args.length < 1) {
            sender.sendMessage(ChatColor.RED + getMessage("command.usage"));
            return false;
        }

        String subCommand = args[0];

        switch (subCommand.toLowerCase()) {
            case "script":
                return handleScriptCommand(sender, args);
            case "list":
                return handleListCommand(sender);
            case "reload":
                return handleReloadCommand(sender);
            case "info":
                return handleInfoCommand(sender, args); // Ajout de la commande info
            case "help":
                return handleHelpCommand(sender);
            default:
                sender.sendMessage(ChatColor.RED + getMessage("command.usage"));
                return false;
        }
    }

    private boolean handleScriptCommand(CommandSender sender, String[] args) {
        // Vérification initiale pour le nombre d'arguments
        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + getMessage("commandscript.usage"));
            sender.sendMessage(ChatColor.RED + getMessage("commandscript.option"));
            logInfo("Usage error: Insufficient arguments provided for script command.");
            return false;
        }

        String scriptName = args[1]; // nom du script
        File scriptFile = new File(scriptsDir, scriptName + ".sh");
        if (!scriptFile.exists()) {
            sender.sendMessage(ChatColor.RED + getMessage("script.not_found").replace("{scriptName}", scriptName));
            logInfo("Script not found: " + scriptName);
            return false;
        }

        String permission = getConfig().getString("scripts-list." + scriptName + ".permission", "shellcommand.use");
        if (!sender.hasPermission(permission)) {
            sender.sendMessage(ChatColor.RED + getMessage("command.no_permission"));
            logInfo("Permission denied for command by: " + sender.getName());
            return false;
        }

        String option = args.length > 2 ? args[2] : null; // Option fournie (ex: -wps)
        
        // Vérification de l'option
        if (option == null || option.isEmpty()) {
            sender.sendMessage(ChatColor.RED + getMessage("commandscript.usage"));
            sender.sendMessage(ChatColor.RED + getMessage("commandscript.option"));
            return false;
        }
        
        // Vérification de l'option
        if (!option.startsWith("-")) {
            sender.sendMessage(ChatColor.RED + getMessage("commandscript.option"));
            return false;
        }

        // Initialisation des variables d'arguments
        String playerName = null;
        String serverName = null;
        String worldName = null;

        // Traitement des options
        int argIndex = 3; // Index de départ pour les arguments après l'option
        for (char opt : option.substring(1).toCharArray()) {
            switch (opt) {
                case 'p':
                    if (argIndex < args.length) {
                        playerName = args[argIndex++];
                    } else {
                        sender.sendMessage(ChatColor.RED + getMessage("commandscript.missing_argument").replace("{option}", "-p"));
                        return false;
                    }
                    break;
                case 's':
                    if (argIndex < args.length) {
                        serverName = args[argIndex++];
                    } else {
                        sender.sendMessage(ChatColor.RED + getMessage("commandscript.missing_argument").replace("{option}", "-s"));
                        return false;
                    }
                    break;
                case 'w':
                    if (argIndex < args.length) {
                        worldName = args[argIndex++];
                    } else {
                        sender.sendMessage(ChatColor.RED + getMessage("commandscript.missing_argument").replace("{option}", "-w"));
                        return false;
                    }
                    break;
                default:
                    sender.sendMessage(ChatColor.RED + getMessage("commandscript.option"));
                    return false;
            }
        }

        // Vérification des arguments requis
        if (playerName == null && serverName == null && worldName == null) {
            sender.sendMessage(ChatColor.RED + getMessage("commandscript.usage"));
            sender.sendMessage(ChatColor.RED + getMessage("commandscript.option"));
            logInfo("Usage error: Missing required arguments - playerName, serverName, or worldName.");
            return false;
        }

        logInfo("Executing script: " + scriptName + " with player: " + playerName + ", server: " + serverName + ", world: " + worldName);
        
        // Récupération des arguments personnalisés depuis la config
        List<String> customArguments = getCustomArguments("scripts-list." + scriptName, playerName, serverName, worldName);

        boolean countdownEnabled = getConfig().getBoolean("scripts-list." + scriptName + ".countdown.enabled");

        if (countdownEnabled) {
            int countdownTime = getConfig().getInt("scripts-list." + scriptName + ".countdown.countdown-time");
            String countdownMessage = getConfig().getString("scripts-list." + scriptName + ".countdown.countdown-msg");
            boolean countdownMessageEnabled = getConfig().getBoolean("scripts-list." + scriptName + ".countdown.enabled");
            int countdownIntervalTime = getConfig().getInt("scripts-list." + scriptName + ".countdown.countdown-interval-time");
            int countdownMessageMode = getConfig().getInt("scripts-list." + scriptName + ".countdown.countdown-message-mode");
            int countdownSendMode = getConfig().getInt("scripts-list." + scriptName + ".countdown.countdown-send-mode");

            startCountdown(sender, countdownTime, countdownMessage, countdownMessageEnabled, countdownIntervalTime, countdownMessageMode, countdownSendMode, scriptFile, scriptName, customArguments, playerName, serverName, worldName);
        } else {
            executeScript(sender, scriptFile, customArguments);
            // Vérifie si le script est le "Père" d'autres scripts
            List<String> childScripts = getConfig().getStringList("scripts-list." + scriptName + ".Father-of");
            if (childScripts != null && !childScripts.isEmpty()) {
                for (String childScript : childScripts) {
                    logInfo("Executing child script: " + childScript);
                    executeSecondScript(sender, childScript, customArguments, playerName, serverName, worldName);
                }
            }
        }
        return true;
    }
    private void executeSecondScript(CommandSender sender, String scriptKey, List<String> arguments, String playerName, String serverName, String worldName) {
    	logInfo("Executing child scriptKey: " + scriptKey);
        File scriptFile = new File(scriptsDir, scriptKey + ".sh");
        if (!scriptFile.exists()) {
            sender.sendMessage(ChatColor.RED + getMessage("script.not_found").replace("{scriptName}", scriptKey));
            logInfo("Child script not found: " + scriptKey);
            return;
        }
        
        // Vérification de la configuration
        if (config == null) {
            logInfo("La configuration est nulle.");
            return;
        }

        // Vérifier les permissions pour le script enfant
        String childPermission = config.getString("scripts-list." + scriptKey + ".permission", "shellcommand.use");
        if (!sender.hasPermission(childPermission)) {
            sender.sendMessage(ChatColor.RED + "Vous n'avez pas la permission d'exécuter le script enfant : " + scriptKey);
            return;
        }

        logInfo("Arguments for script " + scriptFile + ": " + arguments);
        
        // Récupère les arguments personnalisés en remplaçant les variables par leurs valeurs
        List<String> customArguments = getCustomArguments("scripts-list." + scriptKey, playerName, serverName, worldName);

        // Vérifie si le compte à rebours est activé pour le script enfant
        boolean countdownEnabled = getConfig().getBoolean("scripts-list." + scriptKey + ".countdown.enabled");
        if (countdownEnabled) {
            int countdownTime = getConfig().getInt("scripts-list." + scriptKey + ".countdown.countdown-time");
            String countdownMessage = getConfig().getString("scripts-list." + scriptKey + ".countdown.countdown-msg");
            boolean countdownMessageEnabled = getConfig().getBoolean("scripts-list." + scriptKey + ".countdown.enabled");
            int countdownIntervalTime = getConfig().getInt("scripts-list." + scriptKey + ".countdown.countdown-interval-time");
            int countdownMessageMode = getConfig().getInt("scripts-list." + scriptKey + ".countdown.countdown-message-mode");
            int countdownSendMode = getConfig().getInt("scripts-list." + scriptKey + ".countdown.countdown-send-mode");

            // Démarre le compte à rebours
            String scriptName = scriptKey;
            logInfo("Transmission : " + countdownMessage + "; OTHER  " + scriptKey);
            startCountdown(sender, countdownTime, countdownMessage, countdownMessageEnabled, countdownIntervalTime, countdownMessageMode, countdownSendMode, scriptFile, scriptName, customArguments, playerName, serverName, worldName);
        } else {
            // Exécute le script enfant directement s'il n'y a pas de compte à rebours
            executeScript(sender, scriptFile, customArguments);
            // Si le script enfant a aussi des enfants, exécute-les
            List<String> grandchildScripts = getConfig().getStringList("scripts-list." + scriptKey + ".Father-of");
            if (grandchildScripts != null && !grandchildScripts.isEmpty()) {
                for (String grandchildScript : grandchildScripts) {
                    logInfo("Executing grandchild script: " + grandchildScript);
                    executeSecondScript(sender, grandchildScript, customArguments, playerName, serverName, worldName); // Vous pouvez choisir d'envoyer `arguments` ou un autre ensemble d'arguments si nécessaire
                }
            }
        }
        
    }


	private boolean handleListCommand(CommandSender sender) {
        StringBuilder scriptList = new StringBuilder();
        File[] scripts = scriptsDir.listFiles((dir, name) -> name.endsWith(".sh"));
        if (scripts != null && scripts.length > 0) {
            scriptList.append("ShellScripts : ");
            for (File script : scripts) {
                scriptList.append(ChatColor.DARK_GREEN + script.getName()).append(", ");
            }
            sender.sendMessage(ChatColor.DARK_PURPLE + scriptList.toString());
        } else {
            sender.sendMessage(ChatColor.RED + getMessage("script.no_scripts_found"));
        }
        return true;
    }

	private boolean handleReloadCommand(CommandSender sender) {
	    reloadConfig();
	    loadMessages();
	    reformatScripts();  // Appel de la méthode pour reformater les scripts
	    sender.sendMessage(ChatColor.GREEN + getMessage("config.reloaded"));
	    return true;
	}

	// Méthode pour reformater tous les fichiers .sh dans le répertoire Scripts
	private void reformatScripts() {
	    File scriptsDir = new File(getDataFolder(), "Scripts");
	    if (scriptsDir.exists() && scriptsDir.isDirectory()) {
	        File[] scripts = scriptsDir.listFiles((dir, name) -> name.endsWith(".sh"));  // Filtrer uniquement les fichiers .sh
	        if (scripts != null) {
	            for (File script : scripts) {
	                reformatScriptFile(script); // Reformatage du script pour éviter les problèmes de format
	                script.setExecutable(true); // Attribuer les permissions d'exécution
	            }
	        }
	    }
	}

	// Méthode pour reformater un fichier script (changer les fins de ligne en LF)
	private void reformatScriptFile(File script) {
	    File tmpFile = new File(script + ".tmp"); // Utiliser un fichier temporaire pour la réécriture

	    try (BufferedReader reader = new BufferedReader(new FileReader(script));
	         BufferedWriter writer = new BufferedWriter(new FileWriter(tmpFile))) {

	        String line;
	        while ((line = reader.readLine()) != null) {
	            writer.write(line.replace("\r", "")); // Suppression des caractères '\r' si présents
	            writer.write("\n");  // Utiliser '\n' pour les fins de ligne LF (Unix)
	        }
	    } catch (IOException e) {
	        logSevere("Erreur lors du reformatage du fichier : " + script.getName());
	        e.printStackTrace();
	        return;
	    }
	    // Supprimer l'ancien fichier
	    if (!script.delete()) {
	        logSevere("Erreur lors de la suppression du fichier original : " + script.getName());
	        return;
	    }
	    // Renommer le fichier temporaire pour remplacer l'ancien
	    if (!tmpFile.renameTo(script)) {
	        logSevere("Erreur lors du remplacement du fichier script reformatté : " + script.getName());
	        return;
	    }
	    // Réattribuer les permissions d'exécution après le remplacement
	    if (!script.setExecutable(true)) {
	        logSevere("Erreur lors de la définition des permissions d'exécution pour : " + script.getName());
	    }
	}
    private boolean handleInfoCommand(CommandSender sender, String[] args) {
        // Vérifiez si un nom de script a été fourni
        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + getMessage("command.info.usage"));
            return false;
        }

        String scriptName = args[1];
        
        // Vérifiez si le script existe dans la configuration
        if (!getConfig().contains("scripts-list." + scriptName)) {
            String notFoundMessage = getMessage("command.info.not_found").replace("%scriptName%", scriptName);
            sender.sendMessage(ChatColor.RED + notFoundMessage);
            return true;
        }

        // Récupération des détails du script
        String scriptPath = "scripts-list." + scriptName;
        String description = getConfig().getString(scriptPath + ".description");
        String permission = getConfig().getString(scriptPath + ".permission");
        boolean countdownEnabled = getConfig().getBoolean(scriptPath + ".countdown.enabled");
        List<String> childScripts = getConfig().getStringList(scriptPath + ".Father-of");

        // Affichage des informations
        String headerMessage = getMessage("command.info.script_info.header").replace("%scriptName%", scriptName);
        sender.sendMessage(ChatColor.GOLD + headerMessage);
        
        String descriptionMessage = getMessage("command.info.script_info.description")
                                    .replace("%description%", description != null ? description : "Aucune description fournie.");
        sender.sendMessage(ChatColor.YELLOW + descriptionMessage);
        
        String permissionMessage = getMessage("command.info.script_info.permission")
                                   .replace("%permission%", permission != null ? permission : "Aucune permission spécifiée.");
        sender.sendMessage(ChatColor.YELLOW + permissionMessage);
        
        String countdownMessage = getMessage("command.info.script_info.countdown_enabled")
                                  .replace("%countdown%", countdownEnabled ? "Oui" : "Non");
        sender.sendMessage(ChatColor.YELLOW + countdownMessage);
        
        if (!childScripts.isEmpty()) {
            String childScriptsMessage = getMessage("command.info.script_info.child_scripts")
                                         .replace("%childScripts%", String.join(", ", childScripts));
            sender.sendMessage(ChatColor.YELLOW + childScriptsMessage);
        } else {
            sender.sendMessage(ChatColor.YELLOW + getMessage("command.info.script_info.no_child_scripts"));
        }

        return true;
    }

    private boolean handleHelpCommand(CommandSender sender) {
        sender.sendMessage(ChatColor.GOLD + getMessage("command.help.header"));
        sender.sendMessage(ChatColor.YELLOW + getMessage("command.help.script_execute"));
        sender.sendMessage(ChatColor.YELLOW + getMessage("command.help.info_script"));
        sender.sendMessage(ChatColor.YELLOW + getMessage("command.help.list_scripts"));
        sender.sendMessage(ChatColor.YELLOW + getMessage("command.help.reload_config"));
        sender.sendMessage(ChatColor.YELLOW + getMessage("command.help.help_plugin"));
        return true;
    }

    private void startCountdown(CommandSender sender, int countdownTime, String countdownMessage,
			boolean countdownMessageEnabled, int countdownIntervalTime, int countdownMessageMode, int countdownSendMode,
			File scriptFile, String scriptName, List<String> customArguments, String playerName, String serverName, String worldName) {
        
        logInfo("Starting countdown for script: " + scriptFile.getName() + " with time: " + countdownTime + " seconds");
        logInfo("Select Values for : " + scriptFile.getName() + " with MSG-Mode: " + countdownMessageMode + " and SendMode: "+ countdownSendMode);

        new BukkitRunnable() {
            private int countdown = countdownTime;

            @Override
            public void run() {
                if (countdown <= 0) {
                    cancel();
                    logInfo("Countdown finished, executing script: " + scriptFile);
                    logInfo("Countdown finished, executing testchild script: " + scriptName);
                    executeScript(sender, scriptFile, customArguments);
                    //logInfo("Executing child script0: test");
                    // Vérifie si le script est le "Père" d'autres scripts
                    List<String> childScripts = getConfig().getStringList("scripts-list." + scriptName + ".Father-of");
                    logInfo("Executing child script1: " + childScripts);
                    if (childScripts != null && !childScripts.isEmpty()) {
                    	logInfo("Executing child script2: " + childScripts);
                        for (String childScript : childScripts) {
                            logInfo("Executing child script3: " + childScript);
                            executeSecondScript(sender, childScript, customArguments, playerName, serverName, worldName);
                        }
                    } 
                    return;
                }

                String message = ChatColor.translateAlternateColorCodes('&', 
                	    countdownMessage
                	        .replace("%time%", String.valueOf(countdown))
                	        .replace("%player%", playerName != null ? playerName : "Unknown Player")
                	        .replace("%script%", scriptFile.getName())
                	        .replace("%world%", worldName != null ? worldName : "Unknown World")
                	        .replace("%server%", serverName != null ? serverName : "Unknown Server")
                	);

                // Gestion de l'envoi du message
                if (countdownMessageEnabled) {
                    //logInfo("Sending countdown message: " + message);
                    switch (countdownSendMode) {
                        case 0: // Envoyé au joueur
                            if (countdownMessageMode == 1) { // Message continu
                                sender.sendMessage(message);
                            } else if (countdownMessageMode == 2 && countdown % countdownIntervalTime == 0) { // Message discontinue
                                sender.sendMessage(message);
                            }
                            break;
                        case 1: // Envoyé au serveur
                            if (countdownMessageMode == 1) { // Message continu
                                getServer().broadcastMessage(message);
                            } else if (countdownMessageMode == 2 && countdown % countdownIntervalTime == 0) { // Message discontinue
                                getServer().broadcastMessage(message);
                            }
                            break;
                        case 2: // Envoyé à la console
                            getLogger().info(message);
                            break;
                        default:
                            logWarning("Invalid countdown send mode: " + countdownSendMode);
                    }
                }
                countdown--;
            }
        }.runTaskTimer(this, 0, 20);
    }

    private void executeScript(CommandSender sender, File scriptFile, List<String> arguments) {
    	logInfo("Starting execution of script: " + scriptFile.getName() + " with arguments: " + String.join(", ", arguments));
        try {
            ProcessBuilder processBuilder = new ProcessBuilder("./" + scriptFile.getName());
            processBuilder.command().addAll(arguments); // Ajoute les arguments dynamiques
            processBuilder.directory(scriptsDir);
            Process process = processBuilder.start();

            new BukkitRunnable() {
                @Override
                public void run() {
                    try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            sender.sendMessage(ChatColor.GRAY + line);
                            getLogger().info("Script output: " + line);
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }.runTaskAsynchronously(this);

        } catch (IOException e) {
            sender.sendMessage(ChatColor.RED + getMessage("script.execution_failed").replace("{scriptName}", scriptFile.getName()));
            logSevere("Failed to execute script: " + scriptFile.getName());
            e.printStackTrace();
        }
    }

 // Méthode pour récupérer les arguments dynamiques
    private List<String> getCustomArguments(String path, String playerName, String serverName, String worldName) {
        List<String> args = new ArrayList<>(); // Liste pour stocker les arguments
        // Récupérer la configuration des arguments
        ConfigurationSection section = getConfig().getConfigurationSection(path + ".arguments");

        if (section != null) {
            logInfo("Configuration section found at path: " + path + ".arguments");
            // Parcourir toutes les clés dans la section des arguments
            for (String key : section.getKeys(false)) {
                String arg = section.getString(key, ""); // Récupérer l'argument
                logInfo("Found argument key: " + key + " with value: " + arg);
                
                // Remplacer les placeholders par les valeurs correspondantes
                arg = arg.replace("%player%", playerName == null ? "" : playerName)
                         .replace("%server%", serverName == null ? "" : serverName)
                         .replace("%world%", worldName == null ? "" : worldName);
                args.add(arg); // Ajouter l'argument traité à la liste

                // Log de l'argument après remplacement
                logInfo("Processed argument: " + arg);
            }
        } else {
            logWarning("No configuration section found at path: " + path + ".arguments");
        }
        
        return args;
    }


}