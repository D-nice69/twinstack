package com.twinstack.pantrykeep;

import com.twinstack.pantrykeep.domain.Catalog;
import com.twinstack.pantrykeep.domain.ItemStore;
import com.twinstack.pantrykeep.domain.PantryGroup;
import com.twinstack.pantrykeep.domain.TenantBootstrap;
import com.twinstack.pantrykeep.domain.User;
import com.twinstack.pantrykeep.domain.UserRole;
import com.twinstack.pantrykeep.domain.UserStatus;
import com.twinstack.pantrykeep.domain.UserStore;
import com.twinstack.pantrykeep.i18n.Messages;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Lệnh Super admin: tạo chủ hộ / admin shop, xem nhóm, khóa chủ.
 */
public final class SuperAdminApp {
    private static final Path DEFAULT_DB = Path.of("data", "pantry.db");

    private SuperAdminApp() {
    }

    public static void main(String[] args) {
        try {
            new SuperAdminApp().run(args);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            System.out.println(ex.getMessage());
            System.exit(1);
        }
    }

    private void run(String[] args) {
        Map<String, String> flags = parseFlags(args);
        Path dbFile = Path.of(flags.getOrDefault("db", DEFAULT_DB.toString()));
        PasswordEncoder passwords = new BCryptPasswordEncoder();
        try (UserStore users = UserStore.open(dbFile);
             ItemStore items = ItemStore.open(dbFile)) {
            users.seedOwnerIfMissing(passwords.encode(flags.getOrDefault("seed-password", "Admin@local1")));
            users.seedShopAdminIfMissing(passwords.encode(flags.getOrDefault("shop-seed-password", "Shop@local1")));
            users.seedSuperAdminIfMissing(passwords.encode(flags.getOrDefault("super-seed-password", "Super@local1")));
            TenantBootstrap.ensure(users, items);
            User actor = authenticate(users, passwords, flags);
            String command = commandOf(args);
            if (command == null) {
                interactive(users, passwords, actor);
                return;
            }
            switch (command) {
                case "list" -> list(users);
                case "create-household" -> create(users, actor, Catalog.HOUSEHOLD, flags);
                case "create-shop" -> create(users, actor, Catalog.SHOP, flags);
                case "lock" -> setOwnerStatus(users, actor, flags.get("email"), UserStatus.DISABLED);
                case "unlock" -> setOwnerStatus(users, actor, flags.get("email"), UserStatus.ACTIVE);
                default -> throw new IllegalArgumentException(Messages.get("super.command.invalid"));
            }
        }
    }

    private static User authenticate(UserStore users, PasswordEncoder passwords, Map<String, String> flags) {
        String email = flags.getOrDefault("super-email", User.SEED_SUPER_EMAIL);
        String password = flags.get("super-password");
        if (password == null || password.isBlank()) {
            System.out.print(Messages.get("super.prompt.password"));
            Scanner scanner = new Scanner(System.in);
            password = scanner.nextLine();
        }
        User user = users.findByEmail(email).orElse(null);
        if (user == null
                || user.getRole() != UserRole.SUPER_ADMIN
                || user.getStatus() != UserStatus.ACTIVE
                || user.getPasswordHash() == null
                || !passwords.matches(password, user.getPasswordHash())) {
            throw new IllegalArgumentException(Messages.get("error.auth.failed"));
        }
        return user;
    }

    private void interactive(UserStore users, PasswordEncoder passwords, User actor) {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println(Messages.get("super.brand"));
            System.out.println(Messages.get("super.menu.list"));
            System.out.println(Messages.get("super.menu.household"));
            System.out.println(Messages.get("super.menu.shop"));
            System.out.println(Messages.get("super.menu.lock"));
            System.out.println(Messages.get("super.menu.unlock"));
            System.out.println(Messages.get("super.menu.exit"));
            System.out.print(Messages.get("console.prompt.choice"));
            String line = scanner.nextLine();
            if (line == null) {
                return;
            }
            try {
                switch (line.trim()) {
                    case "1" -> list(users);
                    case "2" -> createInteractive(users, actor, Catalog.HOUSEHOLD, scanner);
                    case "3" -> createInteractive(users, actor, Catalog.SHOP, scanner);
                    case "4" -> setOwnerStatus(users, actor, prompt(scanner, "super.prompt.email"), UserStatus.DISABLED);
                    case "5" -> setOwnerStatus(users, actor, prompt(scanner, "super.prompt.email"), UserStatus.ACTIVE);
                    case "0" -> {
                        System.out.println(Messages.get("console.bye"));
                        return;
                    }
                    default -> System.out.println(Messages.get("super.command.invalid"));
                }
            } catch (IllegalArgumentException ex) {
                System.out.println(ex.getMessage());
            }
            System.out.println();
        }
    }

    private static void createInteractive(UserStore users, User actor, Catalog kind, Scanner scanner) {
        Map<String, String> flags = new HashMap<>();
        flags.put("group-name", prompt(scanner, "super.prompt.groupName"));
        flags.put("owner-name", prompt(scanner, "super.prompt.ownerName"));
        flags.put("email", prompt(scanner, "super.prompt.email"));
        flags.put("password", prompt(scanner, "super.prompt.ownerPassword"));
        create(users, actor, kind, flags);
    }

    private static void create(UserStore users, User actor, Catalog kind, Map<String, String> flags) {
        String groupName = required(flags, "group-name");
        String ownerName = required(flags, "owner-name");
        String email = required(flags, "email");
        String password = required(flags, "password");
        User.requirePassword(password);
        PasswordEncoder passwords = new BCryptPasswordEncoder();
        PantryGroup group = users.createOwnedGroup(
                kind, groupName, ownerName, email, passwords.encode(password), actor.getEmail());
        System.out.println(Messages.get("super.created", group.getName(), email));
    }

    private static void list(UserStore users) {
        List<PantryGroup> groups = users.allGroups();
        if (groups.isEmpty()) {
            System.out.println(Messages.get("super.list.empty"));
            return;
        }
        for (PantryGroup group : groups) {
            User owner = users.findById(group.getOwnerUserId()).orElse(null);
            long members = users.all().stream().filter(user -> group.getId().equals(user.getGroupId())).count();
            System.out.println(Messages.get(
                    "super.list.line",
                    group.getKind().name(),
                    group.getName(),
                    owner == null ? "—" : owner.getEmail(),
                    owner == null ? "—" : owner.getStatus().name(),
                    members));
        }
    }

    private static void setOwnerStatus(UserStore users, User actor, String email, UserStatus status) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(Messages.get("error.user.email.blank"));
        }
        User owner = users.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException(Messages.get("error.user.notFound")));
        if (owner.getRole() != UserRole.HOUSEHOLD_OWNER && owner.getRole() != UserRole.SHOP_ADMIN) {
            throw new IllegalArgumentException(Messages.get("error.user.notFound"));
        }
        users.setStatus(owner.getId(), status, actor.getId());
        System.out.println(Messages.get(
                status == UserStatus.DISABLED ? "super.locked" : "super.unlocked",
                owner.getEmail()));
    }

    private static String prompt(Scanner scanner, String key) {
        System.out.print(Messages.get(key));
        return scanner.nextLine();
    }

    private static String required(Map<String, String> flags, String key) {
        String value = flags.get(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(Messages.get("error.input.blank", key));
        }
        return value;
    }

    private static String commandOf(String[] args) {
        if (args == null) {
            return null;
        }
        for (String arg : args) {
            if (arg != null && !arg.startsWith("--")) {
                return arg.trim();
            }
        }
        return null;
    }

    private static Map<String, String> parseFlags(String[] args) {
        Map<String, String> flags = new HashMap<>();
        if (args == null) {
            return flags;
        }
        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            if (arg != null && arg.startsWith("--") && i + 1 < args.length) {
                flags.put(arg.substring(2), args[++i]);
            }
        }
        return flags;
    }
}
