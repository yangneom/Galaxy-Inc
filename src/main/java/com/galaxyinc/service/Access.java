package com.galaxyinc.service;

import com.galaxyinc.model.Role;
import com.galaxyinc.model.User;

/** Role checks used by the services, so hiding a tab is not the only protection. */
final class Access {
    private Access() {
    }

    static void require(User user, Role... allowed) {
        for (Role role : allowed) {
            if (user != null && user.role() == role) {
                return;
            }
        }
        throw new ValidationException("You do not have permission to do that.");
    }
}
