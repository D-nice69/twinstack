package com.twinstack.pantrykeep;

import com.twinstack.pantrykeep.domain.DemoSeed;
import com.twinstack.pantrykeep.domain.ItemStore;
import com.twinstack.pantrykeep.domain.UserStore;
import com.twinstack.pantrykeep.i18n.Messages;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Lệnh seed dữ liệu demo cho từng menu Chủ hộ và Admin shop.
 */
public final class DemoSeedApp {
    private static final Path DEFAULT_DB = Path.of("data", "pantry.db");
    private static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private DemoSeedApp() {
    }

    public static void main(String[] args) {
        Path dbFile = dbFileOf(args);
        try (UserStore users = UserStore.open(dbFile);
             ItemStore items = ItemStore.open(dbFile)) {
            DemoSeed.seed(users, items, new BCryptPasswordEncoder(), LocalDate.now(ZONE));
            System.out.println(Messages.get("seed.done"));
        } catch (IllegalArgumentException | IllegalStateException ex) {
            System.out.println(ex.getMessage());
            System.exit(1);
        }
    }

    private static Path dbFileOf(String[] args) {
        if (args == null) {
            return DEFAULT_DB;
        }
        for (int i = 0; i < args.length - 1; i++) {
            if ("--db".equals(args[i])) {
                return Path.of(args[i + 1]);
            }
        }
        return DEFAULT_DB;
    }
}
