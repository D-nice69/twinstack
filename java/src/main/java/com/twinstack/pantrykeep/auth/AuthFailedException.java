package com.twinstack.pantrykeep.auth;

import com.twinstack.pantrykeep.i18n.Messages;

public class AuthFailedException extends RuntimeException {
    public AuthFailedException() {
        super(Messages.get("error.auth.failed"));
    }
}
