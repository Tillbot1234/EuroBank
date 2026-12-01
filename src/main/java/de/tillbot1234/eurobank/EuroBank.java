package de.tillbot1234.eurobank;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public final class EuroBank extends JavaPlugin implements Listener {
    private BigDecimal accountCost = new BigDecimal("250000.00");
    private final Map<Material, BigDecimal> prices = new LinkedHashMap<>();
    private final Map<UUID, Integer> shopPages = new LinkedHashMap<>();

    private final Map<UUID, BigDecimal> wallets = new LinkedHashMap<>();
    private final Map<UUID, LinkedHashMap<String, BigDecimal>> accounts = new LinkedHashMap<>();
    private File dataFile;
    private YamlConfiguration data;

    @Override
    public void onEnable() {
        if (getCommand("bank") == null || getCommand("deposit") == null ||
                getCommand("withdraw") == null || getCommand("balance") == null ||
                getCommand("shop") == null || getCommand("eurobank") == null) {
            getLogger().severe("Befehle fehlen in plugin.yml; EuroBank wird deaktiviert.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        saveDefaultConfig();
        loadPrices();
        dataFile = new File(getDataFolder(), "data.yml");
        loadData();
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("EuroBank wurde aktiviert.");
    }

    @Override
    public void onDisable() {
        saveData();
    }

    private void loadPrices() {
        accountCost = money(getConfig().getString("account-cost", "250000.00"));
        prices.clear();
        for (Material material : Material.values()) {
            if (!material.isItem() || material.isAir()) continue;
            String key = "shop.items." + material.name();
            BigDecimal defaultPrice = defaultPrice(material);
            prices.put(material, money(getConfig().getString(key, defaultPrice.toPlainString())));
            if (!getConfig().contains(key)) getConfig().set(key, defaultPrice.toPlainString());
        }
        // Bestehende EuroBank-Preise bleiben auch nach dem Update unverändert.
        prices.put(Material.BEACON, money(getConfig().getString("shop.items.BEACON",
                getConfig().getString("shop.beacon", "500000.01"))));
        prices.put(Material.DIAMOND, money(getConfig().getString("shop.items.DIAMOND",
                getConfig().getString("shop.diamond", "10.01"))));
        prices.put(Material.EMERALD, money(getConfig().getString("shop.items.EMERALD",
                getConfig().getString("shop.emerald", "100.00"))));
        saveConfig();
    }

    private BigDecimal defaultPrice(Material material) {
        String name = material.name();
        BigDecimal price = new BigDecimal("5.00");
        if (name.contains("NETHERITE") || name.contains("ELYTRA") || name.contains("DRAGON_EGG")
                || name.contains("BEACON") || name.contains("TOTEM") || name.contains("TRIDENT")
                || name.contains("HEAVY_CORE") || name.contains("NETHER_STAR")) {
            price = new BigDecimal("100000.00");
        } else if (name.contains("DIAMOND") || name.contains("ANCIENT_DEBRIS")
                || name.contains("SHULKER") || name.contains("GOLDEN_APPLE")
                || name.contains("ENCHANTED_GOLDEN_APPLE") || name.contains("CONDUIT")) {
            price = new BigDecimal("2500.00");
        } else if (name.contains("EMERALD") || name.contains("EXPERIENCE_BOTTLE")
                || name.contains("ENDER_PEARL") || name.contains("BLAZE_ROD")
                || name.contains("GHAST_TEAR") || name.contains("PHANTOM_MEMBRANE")) {
            price = new BigDecimal("250.00");
        } else if (name.contains("GOLD") || name.contains("AMETHYST") || name.contains("PRISMARINE")
                || name.contains("QUARTZ") || name.contains("SLIME") || name.contains("HONEY")
                || name.contains("MAGMA") || name.contains("OBSIDIAN")) {
            price = new BigDecimal("50.00");
        } else if (name.contains("IRON") || name.contains("COPPER") || name.contains("LAPIS")
                || name.contains("REDSTONE") || name.contains("COAL") || name.contains("STRING")
                || name.contains("LEATHER") || name.contains("INK_SAC")) {
            price = new BigDecimal("15.00");
        } else if (name.contains("WOOD") || name.contains("LOG") || name.contains("PLANKS")
                || name.contains("STONE") || name.contains("DIRT") || name.contains("SAND")
                || name.contains("GRAVEL") || name.contains("COBBLESTONE")) {
            price = new BigDecimal("2.00");
        }
        if (name.contains("SWORD") || name.contains("PICKAXE") || name.contains("AXE")
                || name.contains("SHOVEL") || name.contains("HOE") || name.contains("HELMET")
                || name.contains("CHESTPLATE") || name.contains("LEGGINGS") || name.contains("BOOTS")
                || name.contains("BOW") || name.contains("CROSSBOW") || name.contains("SHIELD")) {
            price = price.multiply(new BigDecimal("3.00"));
        }
        return price.setScale(2, RoundingMode.HALF_UP);
    }

    private void loadData() {
        if (!getDataFolder().exists()) getDataFolder().mkdirs();
        data = YamlConfiguration.loadConfiguration(dataFile);
        ConfigurationSection players = data.getConfigurationSection("players");
        if (players == null) return;
        for (String id : players.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(id);
                String root = "players." + id;
                wallets.put(uuid, money(data.getString(root + ".cash", "0.00")));
                LinkedHashMap<String, BigDecimal> playerAccounts = new LinkedHashMap<>();
                ConfigurationSection section = data.getConfigurationSection(root + ".accounts");
                if (section != null) {
                    for (String name : section.getKeys(false)) {
                        playerAccounts.put(name, money(data.getString(root + ".accounts." + name, "0.00")));
                    }
                }
                accounts.put(uuid, playerAccounts);
            } catch (IllegalArgumentException ex) {
                getLogger().warning("Ungueltige Spielerdaten uebersprungen: " + id);
            }
        }
    }

    private void saveData() {
        if (data == null) return;
        data.set("players", null);
        for (UUID uuid : wallets.keySet()) {
            String root = "players." + uuid;
            data.set(root + ".cash", wallets.getOrDefault(uuid, BigDecimal.ZERO).toPlainString());
            LinkedHashMap<String, BigDecimal> playerAccounts = accounts.getOrDefault(uuid, new LinkedHashMap<>());
            for (Map.Entry<String, BigDecimal> entry : playerAccounts.entrySet()) {
                data.set(root + ".accounts." + entry.getKey(), entry.getValue().toPlainString());
            }
        }
        try {
            data.save(dataFile);
        } catch (IOException ex) {
            getLogger().severe("Kontodaten konnten nicht gespeichert werden: " + ex.getMessage());
        }
    }

    private BigDecimal cash(UUID uuid) {
        return wallets.getOrDefault(uuid, BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
    }

    private void setCash(UUID uuid, BigDecimal amount) {
        wallets.put(uuid, amount.setScale(2, RoundingMode.HALF_UP));
        saveData();
    }

    private LinkedHashMap<String, BigDecimal> playerAccounts(UUID uuid) {
        return accounts.computeIfAbsent(uuid, ignored -> new LinkedHashMap<>());
    }

    private BigDecimal money(String input) {
        return new BigDecimal(input.replace(",", ".")).setScale(2, RoundingMode.UNNECESSARY);
    }

    private BigDecimal parseAmount(String input) {
        BigDecimal amount = money(input);
        if (amount.signum() <= 0) throw new IllegalArgumentException();
        return amount;
    }

    private String euro(BigDecimal amount) {
        return String.format(Locale.GERMANY, "%,.2f €", amount);
    }

    private String accountKey(Map<String, BigDecimal> map, String requested) {
        for (String name : map.keySet()) if (name.equalsIgnoreCase(requested)) return name;
        return null;
    }

    private ItemStack item(Material material, String name, List<String> lore) {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        meta.setDisplayName(ChatColor.GOLD + name);
        List<String> colored = new ArrayList<>();
        for (String line : lore) colored.add(ChatColor.GRAY + line);
        meta.setLore(colored);
        stack.setItemMeta(meta);
        return stack;
    }

    private void openBank(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, ChatColor.DARK_GREEN + "EuroBank | Konten");
        inv.setItem(4, item(Material.GOLD_INGOT, "Dein Bargeld",
                List.of(euro(cash(player.getUniqueId())), "Nutze /deposit oder /withdraw.")));
        LinkedHashMap<String, BigDecimal> owned = playerAccounts(player.getUniqueId());
        int slot = 10;
        for (Map.Entry<String, BigDecimal> entry : owned.entrySet()) {
            if (slot > 16) break;
            inv.setItem(slot++, item(Material.CHEST, entry.getKey(),
                    List.of("Kontostand: " + euro(entry.getValue()), "Einzahlen: /deposit " + entry.getKey() + " <Betrag>",
                            "Abheben: /withdraw " + entry.getKey() + " <Betrag>")));
        }
        inv.setItem(22, item(Material.EMERALD, "Neues Konto kaufen",
                List.of("Preis: " + euro(accountCost), "Befehl: /bank create <Name>")));
        player.openInventory(inv);
    }

    private void openShop(Player player) {
        openShop(player, 0);
    }

    private void openShop(Player player, int requestedPage) {
        List<Material> available = new ArrayList<>(prices.keySet());
        int pageCount = Math.max(1, (available.size() + 44) / 45);
        int page = Math.max(0, Math.min(requestedPage, pageCount - 1));
        shopPages.put(player.getUniqueId(), page);
        Inventory inv = Bukkit.createInventory(null, 54, ChatColor.DARK_AQUA + "EuroBank | Item-Handel");
        inv.setItem(49, item(Material.GOLD_INGOT, "Dein Bargeld",
                List.of(euro(cash(player.getUniqueId())), "Seite " + (page + 1) + "/" + pageCount)));
        int start = page * 45;
        for (int slot = 0; slot < 45 && start + slot < available.size(); slot++) {
            inv.setItem(slot, tradeItem(available.get(start + slot)));
        }
        if (page > 0) inv.setItem(45, item(Material.ARROW, "Vorherige Seite", List.of("Zurueck blaettern")));
        if (page + 1 < pageCount) inv.setItem(53, item(Material.ARROW, "Naechste Seite", List.of("Weiter blaettern")));
        player.openInventory(inv);
    }

    private ItemStack tradeItem(Material material) {
        BigDecimal price = prices.get(material);
        return item(material, material == Material.BEACON ? "Leuchtfeuer" : material.name(),
                List.of("Kaufen: " + euro(price) + " pro Item", "Verkaufen: " + euro(price) + " pro Item",
                        "Linksklick = 1 kaufen", "Rechtsklick = 1 verkaufen"));
    }

    private void trade(Player player, Material material, boolean buy) {
        UUID uuid = player.getUniqueId();
        BigDecimal price = prices.get(material);
        if (buy) {
            if (cash(uuid).compareTo(price) < 0) {
                player.sendMessage(ChatColor.RED + "Dafuer hast du nicht genug Bargeld.");
                return;
            }
            ItemStack item = new ItemStack(material);
            Map<Integer, ItemStack> overflow = player.getInventory().addItem(item);
            if (!overflow.isEmpty()) {
                player.sendMessage(ChatColor.RED + "Dein Inventar ist voll.");
                return;
            }
            setCash(uuid, cash(uuid).subtract(price));
            player.sendMessage(ChatColor.GREEN + "Gekauft: 1 " + material + " fuer " + euro(price));
        } else {
            if (!player.getInventory().containsAtLeast(new ItemStack(material), 1)) {
                player.sendMessage(ChatColor.RED + "Du hast dieses Item nicht im Inventar.");
                return;
            }
            player.getInventory().removeItem(new ItemStack(material, 1));
            setCash(uuid, cash(uuid).add(price));
            player.sendMessage(ChatColor.GREEN + "Verkauft: 1 " + material + " fuer " + euro(price));
        }
        openShop(player);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String cmd = command.getName().toLowerCase(Locale.ROOT);
        if (cmd.equals("eurobank")) {
            if (!sender.hasPermission("eurobank.admin")) {
                sender.sendMessage(ChatColor.RED + "Dazu hast du keine Berechtigung.");
                return true;
            }
            if (args.length != 3 || !args[0].equalsIgnoreCase("give")) {
                sender.sendMessage(ChatColor.YELLOW + "Nutze: /eurobank give <spieler> <betrag>");
                return true;
            }
            BigDecimal amount;
            try { amount = parseAmount(args[2]); }
            catch (RuntimeException ex) { sender.sendMessage(ChatColor.RED + "Ungueltiger Betrag."); return true; }
            Player target = Bukkit.getPlayerExact(args[1]);
            if (target == null) {
                sender.sendMessage(ChatColor.RED + "Der Spieler muss online sein.");
                return true;
            }
            setCash(target.getUniqueId(), cash(target.getUniqueId()).add(amount));
            sender.sendMessage(ChatColor.GREEN + euro(amount) + " an " + target.getName() + " gegeben.");
            target.sendMessage(ChatColor.GREEN + "Du hast " + euro(amount) + " erhalten.");
            return true;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage("Dieser Befehl ist nur im Spiel verfuegbar.");
            return true;
        }
        UUID uuid = player.getUniqueId();

        switch (cmd) {
            case "bank" -> {
                if (args.length == 0) { openBank(player); return true; }
                if (args.length == 2 && args[0].equalsIgnoreCase("create")) {
                    String name = args[1].trim();
                    if (!name.matches("[A-Za-z0-9_-]{1,16}")) {
                        player.sendMessage(ChatColor.RED + "Kontonamen: 1-16 Zeichen, nur Buchstaben, Zahlen, _ und -.");
                        return true;
                    }
                    LinkedHashMap<String, BigDecimal> owned = playerAccounts(uuid);
                    if (accountKey(owned, name) != null) {
                        player.sendMessage(ChatColor.RED + "Du hast bereits ein Konto mit diesem Namen.");
                        return true;
                    }
                    if (cash(uuid).compareTo(accountCost) < 0) {
                        player.sendMessage(ChatColor.RED + "Ein Konto kostet " + euro(accountCost) + ".");
                        return true;
                    }
                    setCash(uuid, cash(uuid).subtract(accountCost));
                    owned.put(name, BigDecimal.ZERO.setScale(2));
                    saveData();
                    player.sendMessage(ChatColor.GREEN + "Bankkonto '" + name + "' fuer " + euro(accountCost) + " gekauft.");
                    openBank(player);
                    return true;
                }
                player.sendMessage(ChatColor.YELLOW + "Nutze /bank oder /bank create <Name>");
            }
            case "deposit", "withdraw" -> {
                if (args.length != 2) {
                    player.sendMessage(ChatColor.YELLOW + "Nutze: /" + cmd + " <kontoname> <betrag>");
                    return true;
                }
                LinkedHashMap<String, BigDecimal> owned = playerAccounts(uuid);
                String key = accountKey(owned, args[0]);
                if (key == null) { player.sendMessage(ChatColor.RED + "Dieses Konto wurde nicht gefunden. Nutze /bank."); return true; }
                BigDecimal amount;
                try { amount = parseAmount(args[1]); }
                catch (RuntimeException ex) { player.sendMessage(ChatColor.RED + "Ungueltiger Betrag. Beispiel: 125.50"); return true; }
                BigDecimal accountBalance = owned.get(key);
                if (cmd.equals("deposit")) {
                    if (cash(uuid).compareTo(amount) < 0) { player.sendMessage(ChatColor.RED + "Du hast nicht genug Bargeld."); return true; }
                    setCash(uuid, cash(uuid).subtract(amount));
                    owned.put(key, accountBalance.add(amount));
                } else {
                    if (accountBalance.compareTo(amount) < 0) { player.sendMessage(ChatColor.RED + "Dein Kontostand reicht nicht aus."); return true; }
                    owned.put(key, accountBalance.subtract(amount));
                    setCash(uuid, cash(uuid).add(amount));
                }
                saveData();
                player.sendMessage(ChatColor.GREEN + (cmd.equals("deposit") ? "Eingezahlt: " : "Abgehoben: ") + euro(amount) + " " + (cmd.equals("deposit") ? "auf " : "von ") + key + ".");
            }
            case "balance" -> {
                player.sendMessage(ChatColor.GOLD + "EuroBank | Bargeld: " + ChatColor.WHITE + euro(cash(uuid)));
                for (Map.Entry<String, BigDecimal> entry : playerAccounts(uuid).entrySet()) {
                    player.sendMessage(ChatColor.YELLOW + entry.getKey() + ": " + ChatColor.WHITE + euro(entry.getValue()));
                }
                if (playerAccounts(uuid).isEmpty()) player.sendMessage(ChatColor.GRAY + "Du hast noch kein Bankkonto. /bank");
            }
            case "shop" -> openShop(player);
            default -> { return false; }
        }
        return true;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        String title = event.getView().getTitle();
        if (title.equals(ChatColor.DARK_GREEN + "EuroBank | Konten")) {
            event.setCancelled(true);
            if (event.getRawSlot() == 22) {
                player.closeInventory();
                player.sendMessage(ChatColor.YELLOW + "Kaufe ein Konto mit /bank create <Name>.");
            }
        } else if (title.equals(ChatColor.DARK_AQUA + "EuroBank | Item-Handel")) {
            event.setCancelled(true);
            int slot = event.getRawSlot();
            if (slot < 0 || slot >= 54) return;
            int page = shopPages.getOrDefault(player.getUniqueId(), 0);
            if (slot == 45) { openShop(player, page - 1); return; }
            if (slot == 53) { openShop(player, page + 1); return; }
            if (slot >= 45) return;
            List<Material> available = new ArrayList<>(prices.keySet());
            int index = page * 45 + slot;
            if (index >= available.size()) return;
            trade(player, available.get(index), !event.isRightClick());
        }
    }
}
