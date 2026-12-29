package com.twinstack.pantrykeep.auth;

import com.twinstack.pantrykeep.i18n.Messages;

public class AccountDisabledException extends RuntimeException {
    public AccountDisabledException() {
        super(Messages.get("error.user.disabled"));
    }
}
