package com.twinstack.pantrykeep.auth;

import com.twinstack.pantrykeep.domain.ItemStore;
import com.twinstack.pantrykeep.domain.TenantBootstrap;
import com.twinstack.pantrykeep.domain.UserStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class SeedAdmin implements ApplicationRunner {
    private final UserStore users;
    private final ItemStore items;
    private final PasswordEncoder passwords;
    private final String seedPassword;
    private final String shopSeedPassword;
    private final String superSeedPassword;

    public SeedAdmin(
            UserStore users,
            ItemStore items,
            PasswordEncoder passwords,
            @Value("${pantrykeep.seed.password}") String seedPassword,
            @Value("${pantrykeep.shop.seed.password}") String shopSeedPassword,
            @Value("${pantrykeep.super.seed.password}") String superSeedPassword) {
        this.users = users;
        this.items = items;
        this.passwords = passwords;
        this.seedPassword = seedPassword;
        this.shopSeedPassword = shopSeedPassword;
        this.superSeedPassword = superSeedPassword;
    }

    @Override
    public void run(ApplicationArguments args) {
        users.seedOwnerIfMissing(passwords.encode(seedPassword));
        users.seedShopAdminIfMissing(passwords.encode(shopSeedPassword));
        users.seedSuperAdminIfMissing(passwords.encode(superSeedPassword));
        TenantBootstrap.ensure(users, items);
    }
}
